<template>
	<view class="withdraw-records-page" :class="{ 'is-empty': !records.length }">
		<view class="section-head">
			<text class="section-title">提现明细</text>
			<text class="section-desc">查看您的余额提现申请与审核进度</text>
		</view>

		<view v-if="!records.length" class="empty-state">
			<view v-if="loading" class="empty-loading">加载中...</view>
			<template v-else>
				<view class="empty-icon">
					<view class="empty-icon-top"></view>
					<view class="empty-icon-inner"></view>
					<view class="empty-icon-dot"></view>
				</view>
				<text class="empty-title">暂无提现记录</text>
			</template>
		</view>
		<view v-else class="record-list">
			<view v-for="item in records" :key="item.id" class="record-item">
				<view class="record-main">
					<view class="record-title-row">
						<text class="record-title">{{ formatAccountType(item.accountType) }}</text>
						<text class="record-status" :class="statusClass(item.status)">{{ formatStatus(item.status) }}</text>
					</view>
					<text class="record-desc">{{ formatDesc(item) }}</text>
				</view>
				<text class="record-amount">-{{ Number(item.amount || 0).toFixed(2) }}</text>
			</view>
		</view>

		<view v-if="records.length" class="list-footer">
			<text class="footer-text">{{ hasMore ? '上拉加载更多' : '没有更多了' }}</text>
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
		syncWalletConfig
	} from '@/common/wallet.js'
	import {
		isUserWalletEnabled
	} from '@/common/platform.js'

	const {
		proxy
	} = getCurrentInstance()

	const records = ref([])
	const loading = ref(false)
	const loadingMore = ref(false)
	const page = ref(1)
	const total = ref(0)

	const hasMore = computed(() => records.value.length < total.value)

	const formatAccountType = type => {
		if (type === 1) {
			return '支付宝提现'
		}
		if (type === 2) {
			return '微信收款码提现'
		}
		return '余额提现'
	}

	const formatStatus = status => {
		if (status === 2) {
			return '已到账'
		}
		if (status === 3) {
			return '已拒绝'
		}
		return '审核中'
	}

	const statusClass = status => {
		if (status === 2) {
			return 'success'
		}
		if (status === 3) {
			return 'failed'
		}
		return 'pending'
	}

	const formatDesc = item => {
		const parts = []
		if (item.actualAmount != null) {
			parts.push(`预计到账 ¥${Number(item.actualAmount).toFixed(2)}`)
		}
		if (item.serviceFee != null && Number(item.serviceFee) > 0) {
			parts.push(`手续费 ¥${Number(item.serviceFee).toFixed(2)}`)
		}
		if (item.reason) {
			parts.push(`原因：${item.reason}`)
		}
		if (item.createTime) {
			parts.push(item.createTime)
		}
		return parts.join(' · ')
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

	const loadRecords = async (reset = false) => {
		if (!uni.getStorageSync('token')) {
			uni.showToast({
				title: '请先登录',
				icon: 'none'
			})
			setTimeout(() => {
				uni.navigateTo({
					url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Fwallet-withdraw-records'
				})
			}, 800)
			return
		}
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
			const res = await proxy.$http.postJson('/app/withdrawRecord/page', {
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
			console.error('loadWithdrawRecords failed', error)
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

	onShow(async () => {
		if (!(await ensureWalletEnabled())) {
			return
		}
		loadRecords(true)
	})

	onPullDownRefresh(async () => {
		if (!(await ensureWalletEnabled())) {
			uni.stopPullDownRefresh()
			return
		}
		await loadRecords(true)
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadRecords(false)
	})
</script>

<style lang="scss" scoped>
	.withdraw-records-page {
		min-height: 100vh;
		padding: 24rpx;
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.withdraw-records-page.is-empty {
		display: flex;
		flex-direction: column;
	}

	.withdraw-records-page.is-empty .empty-state {
		flex: 1;
	}

	.section-head {
		margin: 8rpx 8rpx 24rpx;
	}

	.section-title {
		display: block;
		font-size: 34rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.section-desc {
		display: block;
		margin-top: 10rpx;
		font-size: 24rpx;
		color: #9e9080;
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

	.record-title-row {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.record-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.record-status {
		padding: 4rpx 12rpx;
		border-radius: 999rpx;
		font-size: 20rpx;
		font-weight: 600;
	}

	.record-status.pending {
		color: #b8860b;
		background: #fff8e8;
	}

	.record-status.success {
		color: #4f8a5d;
		background: #edf7ef;
	}

	.record-status.failed {
		color: #c45c5c;
		background: #fff0f0;
	}

	.record-desc {
		display: block;
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #9e9080;
		word-break: break-all;
		line-height: 1.5;
	}

	.record-amount {
		font-size: 30rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.list-footer {
		padding: 48rpx 0;
		text-align: center;
		color: #9e9080;
		font-size: 26rpx;
	}
</style>
