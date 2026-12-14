<template>
	<view class="wallet-page">
		<view class="balance-card">
			<text class="balance-label">账户余额（元）</text>
			<view class="balance-main">
				<text class="balance-value">{{ balanceText }}</text>
				<view class="balance-actions">
					<view class="balance-btn primary" @click="goRecharge">
						<text class="balance-btn-text">充值</text>
					</view>
					<view class="balance-btn secondary" @click="goWithdraw">
						<text class="balance-btn-text">提现</text>
					</view>
				</view>
			</view>
			<text class="balance-tip">余额可用于会员购买、订单支付，资金明细与提现记录可在下方查看</text>
		</view>

		<view class="link-card" @click="goWithdrawRecords">
			<view class="link-left">
				<text class="link-title">提现明细</text>
				<text class="link-desc">查看提现申请与审核进度</text>
			</view>
			<u-icon name="arrow-right" color="#d2c6b8" size="16" />
		</view>

		<view class="section-head">
			<text class="section-title">资金明细</text>
		</view>

		<view class="records-section" :class="{ 'is-empty': !records.length }">
			<view v-if="!records.length" class="empty-state">
				<view v-if="loading" class="empty-loading">加载中...</view>
				<template v-else>
					<view class="empty-icon">
						<view class="empty-icon-top"></view>
						<view class="empty-icon-inner"></view>
						<view class="empty-icon-dot"></view>
					</view>
					<text class="empty-title">暂无资金明细</text>
				</template>
			</view>
			<view v-else class="record-list">
				<view v-for="item in records" :key="item.id" class="record-item">
					<view class="record-main">
						<text class="record-title">{{ item.title || '资金明细' }}</text>
						<text class="record-desc">{{ item.description || item.createTime || '' }}</text>
					</view>
					<text class="record-amount" :class="{ income: item.direction === 1 }">
						{{ formatAmount(item) }}
					</text>
				</view>
			</view>

			<view v-if="records.length" class="list-footer">
				<text class="footer-text">{{ hasMore ? '上拉加载更多' : '没有更多了' }}</text>
			</view>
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
		onPullDownRefresh,
		onReachBottom,
		onShow
	} from '@dcloudio/uni-app'
	import {
		hideListLoading,
		LIST_PAGE_SIZE,
		mergePageRecords,
		showListLoading
	} from '@/common/listPage.js'
	import {
		loadWalletBalance,
		syncWalletConfig
	} from '@/common/wallet.js'
	import {
		isUserWalletEnabled
	} from '@/common/platform.js'

	const {
		proxy
	} = getCurrentInstance()

	const balance = ref(0)
	const records = ref([])
	const loading = ref(false)
	const loadingMore = ref(false)
	const page = ref(1)
	const total = ref(0)

	const balanceText = computed(() => Number(balance.value || 0).toFixed(2))
	const hasMore = computed(() => records.value.length < total.value)

	const formatAmount = item => {
		const prefix = item.direction === 1 ? '+' : '-'
		return `${prefix}${Number(item.amount || 0).toFixed(2)}`
	}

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

	const loadBalance = async () => {
		balance.value = await loadWalletBalance(proxy.$http)
	}

	const loadRecords = async (reset = false) => {
		if (loading.value || loadingMore.value) {
			return
		}
		if (!reset && !hasMore.value) {
			return
		}
		if (reset) {
			page.value = 1
			records.value = []
			loading.value = true
			showListLoading()
		} else {
			loadingMore.value = true
		}
		const currentPage = page.value
		try {
			const res = await proxy.$http.postJson('/app/userWalletTransaction/page', {
				page: currentPage,
				limit: LIST_PAGE_SIZE
			})
			if (res.code === 0 && res.data) {
				const list = res.data.records || []
				total.value = Number(res.data.total || 0)
				records.value = mergePageRecords(records.value, list, reset)
				if (list.length >= LIST_PAGE_SIZE && records.value.length < total.value) {
					page.value = currentPage + 1
				}
			} else if (reset) {
				records.value = []
				total.value = 0
			}
		} catch (error) {
			console.error('loadRecords failed', error)
			if (reset) {
				records.value = []
				total.value = 0
			}
		} finally {
			loading.value = false
			loadingMore.value = false
			if (reset) {
				hideListLoading()
			}
		}
	}

	const refresh = async () => {
		if (!(await ensureWalletEnabled())) {
			return
		}
		await Promise.all([loadBalance(), loadRecords(true)])
	}

	onShow(() => {
		refresh()
	})

	onPullDownRefresh(async () => {
		await refresh()
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadRecords(false)
	})

	const goRecharge = () => {
		uni.navigateTo({
			url: '/package/user/wallet-recharge'
		})
	}

	const goWithdraw = () => {
		uni.navigateTo({
			url: '/package/user/wallet-withdraw'
		})
	}

	const goWithdrawRecords = () => {
		uni.navigateTo({
			url: '/package/user/wallet-withdraw-records'
		})
	}
</script>

<style lang="scss" scoped>
	.wallet-page {
		min-height: 100vh;
		padding: 24rpx;
		background: #f7f1e7;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
	}

	.balance-card {
		position: relative;
		padding: 40rpx 32rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #f3e3c8 0%, #e8d2ad 100%);
		box-shadow: 0 12rpx 32rpx rgba(211, 171, 114, 0.18);
	}

	.balance-label {
		display: block;
		font-size: 26rpx;
		color: #8a7358;
	}

	.balance-main {
		margin-top: 12rpx;
	}

	.balance-value {
		display: block;
		font-size: 64rpx;
		font-weight: 700;
		color: #5b4739;
		line-height: 1;
		padding-right: 230rpx;
	}

	.balance-tip {
		display: block;
		margin-top: 16rpx;
		font-size: 24rpx;
		color: #9a8568;
		line-height: 1.5;
	}

	.balance-actions {
		display: flex;
		position: absolute;
		right: 32rpx;
		top: 62rpx;
		justify-content: flex-end;
		gap: 16rpx;
	}

	.balance-btn {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 14rpx 36rpx;
		border-radius: 999rpx;
	}

	.balance-btn.primary {
		background: #d3ab72;
	}

	.balance-btn.secondary {
		background: rgba(255, 255, 255, 0.88);
		border: 1rpx solid rgba(211, 171, 114, 0.35);
	}

	.balance-btn-text {
		font-size: 26rpx;
		font-weight: 600;
	}

	.balance-btn.primary .balance-btn-text {
		color: #ffffff;
	}

	.balance-btn.secondary .balance-btn-text {
		color: #8a7358;
	}

	.section-head {
		margin: 32rpx 8rpx 16rpx;
	}

	.link-card {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 24rpx;
		padding: 28rpx 24rpx;
		border-radius: 20rpx;
		background: #fff;
	}

	.link-left {
		flex: 1;
		min-width: 0;
		padding-right: 16rpx;
	}

	.link-title {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.link-desc {
		display: block;
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #9e9080;
	}

	.section-title {
		font-size: 30rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.records-section {
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.records-section.is-empty {
		align-items: center;
		justify-content: center;
	}

	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		width: 100%;
		padding: 0 48rpx;
		box-sizing: border-box;
	}

	.empty-loading {
		font-size: 26rpx;
		color: #9e9080;
	}

	.empty-icon {
		width: 160rpx;
		height: 160rpx;
		position: relative;
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(180deg, #fcf7f0 0%, #f7efe3 100%);
		border-radius: 50%;
		margin-bottom: 32rpx;
		box-shadow: inset 0 0 0 2rpx rgba(213, 185, 141, 0.14);
	}

	.empty-icon-top {
		position: absolute;
		top: 34rpx;
		left: 50%;
		width: 70rpx;
		height: 18rpx;
		margin-left: -35rpx;
		border-radius: 999rpx;
		background: linear-gradient(90deg, #efdcbc 0%, #d7b587 100%);
		box-shadow: 0 6rpx 12rpx rgba(213, 185, 141, 0.18);
	}

	.empty-icon-inner {
		position: relative;
		width: 76rpx;
		height: 60rpx;
		margin-top: 18rpx;
		border: 4rpx solid #d5b98d;
		border-radius: 14rpx;
		background: linear-gradient(180deg, #ffffff 0%, #fbf4e8 100%);
		box-shadow: 0 10rpx 18rpx rgba(213, 185, 141, 0.16);
	}

	.empty-icon-inner::before,
	.empty-icon-inner::after {
		content: '';
		position: absolute;
		top: 18rpx;
		width: 4rpx;
		height: 20rpx;
		border-radius: 999rpx;
		background: rgba(213, 185, 141, 0.55);
	}

	.empty-icon-inner::before {
		left: 22rpx;
	}

	.empty-icon-inner::after {
		right: 22rpx;
	}

	.empty-icon-dot {
		position: absolute;
		right: 34rpx;
		top: 46rpx;
		width: 18rpx;
		height: 18rpx;
		border-radius: 50%;
		background: #f3c56d;
		box-shadow: 0 0 0 6rpx rgba(243, 197, 109, 0.16);
	}

	.empty-title {
		font-size: 28rpx;
		color: #9e9080;
		line-height: 1.5;
		text-align: center;
	}

	.record-list {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}

	.record-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 28rpx 24rpx;
		border-radius: 20rpx;
		background: #fff;
	}

	.record-main {
		flex: 1;
		min-width: 0;
		padding-right: 24rpx;
	}

	.record-title {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.record-desc {
		display: block;
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #9e9080;
		word-break: break-all;
	}

	.record-amount {
		font-size: 30rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.record-amount.income {
		color: #c58b3d;
	}

	.list-footer {
		padding: 48rpx 0;
		text-align: center;
		color: #9e9080;
		font-size: 26rpx;
	}
</style>
