<template>
	<view class="pay-result-page">
		<view class="result-card">
			<u-icon :name="statusMeta.icon" :color="statusMeta.color" size="72" />
			<text class="result-title">{{ statusMeta.title }}</text>
			<text class="result-desc">{{ result.message || statusMeta.desc }}</text>
			<view v-if="result.amount" class="amount-row">
				<text class="amount-label">支付金额</text>
				<text class="amount-value">¥{{ result.amount }}</text>
			</view>
			<view v-if="result.payChannelText" class="meta-row">
				<text class="meta-label">支付方式</text>
				<text class="meta-value">{{ result.payChannelText }}</text>
			</view>
			<view v-if="result.orderNo" class="meta-row">
				<text class="meta-label">单号</text>
				<text class="meta-value">{{ result.orderNo }}</text>
			</view>
		</view>

		<view v-if="polling" class="polling-tip">
			<u-loading-icon mode="circle" color="#d3ab72" size="18" />
			<text class="polling-text">正在查询支付结果...</text>
		</view>

		<view class="action-wrap">
			<u-button v-if="result.status === 'pending'" text="刷新结果" shape="circle" color="#d3ab72"
				:loading="loading" @click="refreshStatus" />
			<template v-if="result.status === 'paid'">
				<u-button :text="nextStepText" shape="circle" color="#d3ab72" @click="goNextStep" />
				<u-button text="返回" shape="circle" plain color="#d3ab72" customStyle="margin-top: 20rpx;"
					@click="goBackTarget" />
			</template>
			<u-button v-if="result.status === 'failed' || result.status === 'canceled'" text="返回重试" shape="circle"
				color="#d3ab72" @click="goBackTarget" />
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onLoad,
		onUnload
	} from '@dcloudio/uni-app'
	import {
		clearPendingPaySession,
		getPendingPaySession,
		mapPayStatusMeta,
		queryPayStatus
	} from '@/common/payResult.js'

	const {
		proxy
	} = getCurrentInstance()

	const bizType = ref('order')
	const orderNo = ref('')
	const orderId = ref('')
	const returnPath = ref('')
	const result = ref({})
	const loading = ref(false)
	const polling = ref(false)
	let pollTimer = null
	let pollCount = 0
	const MAX_POLL_COUNT = 30

	const statusMeta = computed(() => mapPayStatusMeta(result.value.status || 'pending'))

	const nextStepText = computed(() => {
		if (returnPath.value) {
			return '继续刚才的操作'
		}
		if (bizType.value === 'recharge') {
			return '查看资金明细'
		}
		if (orderId.value) {
			return '查看订单详情'
		}
		return '查看我的订单'
	})

	const resolveContext = (options = {}) => {
		const session = getPendingPaySession() || {}
		bizType.value = options.bizType || session.bizType || 'order'
		orderNo.value = options.orderNo || session.orderNo || ''
		orderId.value = options.orderId || session.orderId || ''
		returnPath.value = decodeURIComponent(options.returnPath || session.returnPath || '')
	}

	const fetchStatus = async () => {
		loading.value = true
		try {
			const data = await queryPayStatus(proxy.$http, {
				bizType: bizType.value,
				orderNo: orderNo.value || undefined,
				orderId: orderId.value ? Number(orderId.value) : undefined
			})
			result.value = data
			if (data.orderNo) {
				orderNo.value = data.orderNo
			}
			if (data.status === 'paid') {
				stopPolling()
				clearPendingPaySession()
			}
			if (data.status === 'failed' || data.status === 'canceled' || data.status === 'refunded') {
				stopPolling()
			}
			return data
		} catch (error) {
			uni.showToast({
				title: error?.message || '查询失败',
				icon: 'none'
			})
			return null
		} finally {
			loading.value = false
		}
	}

	const refreshStatus = async () => {
		await fetchStatus()
	}

	const startPolling = async () => {
		polling.value = true
		pollCount = 0
		const poll = async () => {
			pollCount += 1
			const data = await fetchStatus()
			if (!data || data.status !== 'pending' || pollCount >= MAX_POLL_COUNT) {
				stopPolling()
				return
			}
			pollTimer = setTimeout(poll, 2000)
		}
		await poll()
	}

	const stopPolling = () => {
		polling.value = false
		if (pollTimer) {
			clearTimeout(pollTimer)
			pollTimer = null
		}
	}

	const goBackTarget = () => {
		if (returnPath.value) {
			uni.redirectTo({
				url: returnPath.value,
				fail: () => uni.navigateBack()
			})
			return
		}
		if (bizType.value === 'recharge') {
			uni.redirectTo({
				url: '/package/user/payment-records',
				fail: () => uni.navigateBack()
			})
			return
		}
		if (orderId.value) {
			uni.redirectTo({
				url: `/package/user/order-detail?id=${orderId.value}`,
				fail: () => uni.navigateBack()
			})
			return
		}
		uni.redirectTo({
			url: '/package/user/order',
			fail: () => uni.navigateBack()
		})
	}

	const goNextStep = () => {
		if (returnPath.value) {
			uni.redirectTo({
				url: returnPath.value,
				fail: () => goBackTarget()
			})
			return
		}
		if (bizType.value === 'recharge') {
			uni.redirectTo({
				url: '/package/user/wallet',
				fail: () => goBackTarget()
			})
			return
		}
		if (orderId.value) {
			uni.redirectTo({
				url: `/package/user/order-detail?id=${orderId.value}`,
				fail: () => goBackTarget()
			})
			return
		}
		goBackTarget()
	}

	onLoad(async (options) => {
		resolveContext(options)
		const data = await fetchStatus()
		if (!data || data.status === 'pending') {
			startPolling()
		}
	})

	onUnload(() => {
		stopPolling()
	})
</script>

<style lang="scss" scoped>
	.pay-result-page {
		min-height: 100vh;
		padding: 48rpx 32rpx;
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.result-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 56rpx 40rpx;
		border-radius: 24rpx;
		background: #ffffff;
	}

	.result-title {
		margin-top: 28rpx;
		font-size: 36rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.result-desc {
		margin-top: 16rpx;
		font-size: 26rpx;
		color: #8f8070;
		text-align: center;
		line-height: 1.6;
	}

	.amount-row,
	.meta-row {
		width: 100%;
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 28rpx;
		padding-top: 24rpx;
		border-top: 1rpx solid #f5f0e8;
	}

	.amount-label,
	.meta-label {
		font-size: 26rpx;
		color: #8f8070;
	}

	.amount-value {
		font-size: 34rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.meta-value {
		font-size: 26rpx;
		color: #5b4739;
	}

	.polling-tip {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		margin-top: 32rpx;
	}

	.polling-text {
		font-size: 24rpx;
		color: #8f8070;
	}

	.action-wrap {
		margin-top: 48rpx;
	}
</style>
