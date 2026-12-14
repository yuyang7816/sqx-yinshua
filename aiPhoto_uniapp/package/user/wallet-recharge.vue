<template>
	<view class="recharge-page">
		<view class="amount-card">
			<text class="card-label">充值金额（元）</text>
			<view class="amount-input-wrap">
				<text class="amount-prefix">¥</text>
				<input v-model="amountInput" class="amount-input" type="digit" placeholder="请输入充值金额"
					placeholder-class="amount-placeholder" />
			</view>
			<view class="quick-amounts">
				<view v-for="item in quickAmounts" :key="item" class="quick-amount-chip"
					:class="{ active: Number(amountInput) === item }" @click="amountInput = String(item)">
					<text class="quick-amount-text">{{ item }}元</text>
				</view>
			</view>
		</view>

		<view class="section-card">
			<text class="section-title">支付方式</text>
			<view v-for="item in payChannels" :key="item.value" class="pay-item"
				:class="{ active: payChannel === item.value }" @click="payChannel = item.value">
				<view class="pay-item-left">
					<u-icon :name="item.icon" :color="item.color" size="22" />
					<text class="pay-item-text">{{ item.label }}</text>
				</view>
				<u-icon :name="payChannel === item.value ? 'checkmark-circle-fill' : 'checkmark-circle'"
					:color="payChannel === item.value ? '#d3ab72' : '#ddd5c8'" size="20" />
			</view>
		</view>

		<view class="submit-wrap">
			<u-button text="确认充值" shape="circle" color="#d3ab72" :loading="submitting"
				customStyle="width: 100%; height: 88rpx; font-size: 30rpx;" @click="submitRecharge" />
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
		onShow
	} from '@dcloudio/uni-app'
	import {
		syncWalletConfig
	} from '@/common/wallet.js'
	import {
		isUserWalletEnabled,
		getSupportedPayChannels,
		getRuntimePlatform
	} from '@/common/platform.js'
	import {
		launchThirdPartyPay,
		getPayLabelMap
	} from '@/common/pay.js'
	import {
		resolvePayRedirectUri,
		savePendingPaySession,
		clearPendingPaySession
	} from '@/common/payResult.js'

	const {
		proxy
	} = getCurrentInstance()

	const amountInput = ref('')
	const payChannel = ref('wechat')
	const submitting = ref(false)
	const quickAmounts = [50, 100, 200, 500]

	const channelMeta = {
		wechat: {
			label: '微信支付',
			icon: 'weixin-fill',
			color: '#07c160'
		},
		alipay: {
			label: '支付宝支付',
			icon: 'zhifubao-circle-fill',
			color: '#1677ff'
		}
	}

	const payChannels = computed(() => getSupportedPayChannels()
		.filter(item => item !== 'balance')
		.map(item => ({
			value: item,
			...channelMeta[item]
		})))

	const ensureWalletEnabled = async () => {
		await syncWalletConfig(proxy.$http)
		if (!isUserWalletEnabled()) {
			uni.showToast({
				title: '钱包功能未开启',
				icon: 'none'
			})
			setTimeout(() => uni.navigateBack(), 800)
			return false
		}
		return true
	}

	const submitRecharge = async () => {
		if (submitting.value) {
			return
		}
		const amount = Number(amountInput.value)
		if (!amount || amount <= 0) {
			uni.showToast({
				title: '请输入有效充值金额',
				icon: 'none'
			})
			return
		}
		submitting.value = true
		try {
			const platform = getRuntimePlatform()
			const redirectUri = resolvePayRedirectUri({
				bizType: 'recharge',
				returnPath: '/package/user/wallet-recharge',
				platform
			})
			const res = await proxy.$http.postJson('/app/userWallet/recharge', {
				amount,
				payChannel: payChannel.value,
				platform,
				redirectUri
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '充值失败')
			}
			const data = res.data || {}
			if (data.needLaunchPay && data.payPayload) {
				savePendingPaySession({
					bizType: 'recharge',
					orderNo: data.orderNo,
					payChannel: payChannel.value,
					returnPath: '/package/user/wallet-recharge'
				})
				const launchResult = await launchThirdPartyPay(payChannel.value, data.payPayload, platform)
				if (launchResult?.redirected) {
					return
				}
				clearPendingPaySession()
			}
			uni.showToast({
				title: `${getPayLabelMap()[payChannel.value] || '充值'}成功`,
				icon: 'none'
			})
			setTimeout(() => uni.navigateBack(), 800)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '充值失败',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	onShow(async () => {
		if (!(await ensureWalletEnabled())) {
			return
		}
		const channels = getSupportedPayChannels().filter(item => item !== 'balance')
		if (channels.length && !channels.includes(payChannel.value)) {
			payChannel.value = channels[0]
		}
	})
</script>

<style lang="scss" scoped>
	.recharge-page {
		min-height: 100vh;
		padding: 24rpx;
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.amount-card,
	.section-card {
		padding: 32rpx 28rpx;
		border-radius: 24rpx;
		background: #ffffff;
	}

	.section-card {
		margin-top: 24rpx;
	}

	.card-label,
	.section-title {
		display: block;
		font-size: 28rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.amount-input-wrap {
		display: flex;
		align-items: center;
		margin-top: 24rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #efe4d4;
	}

	.amount-prefix {
		font-size: 48rpx;
		font-weight: 700;
		color: #5b4739;
		margin-right: 12rpx;
	}

	.amount-input {
		flex: 1;
		font-size: 56rpx;
		font-weight: 700;
		color: #5b4739;
		height: 72rpx;
	}

	.amount-placeholder {
		color: #c4b8a8;
		font-size: 32rpx;
		font-weight: 500;
	}

	.quick-amounts {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		margin-top: 28rpx;
	}

	.quick-amount-chip {
		padding: 12rpx 28rpx;
		border-radius: 999rpx;
		background: #faf5ed;
		border: 1rpx solid #efe4d4;
	}

	.quick-amount-chip.active {
		background: #fff8ed;
		border-color: #d3ab72;
	}

	.quick-amount-text {
		font-size: 24rpx;
		color: #8f8070;
		font-weight: 600;
	}

	.quick-amount-chip.active .quick-amount-text {
		color: #5b4739;
	}

	.pay-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx 0;
		border-bottom: 1rpx solid #f5f0e8;
	}

	.pay-item:last-child {
		border-bottom: none;
	}

	.pay-item-left {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.pay-item-text {
		font-size: 28rpx;
		color: #5b4739;
		font-weight: 500;
	}

	.submit-wrap {
		margin-top: 48rpx;
		padding: 0 8rpx;
	}
</style>
