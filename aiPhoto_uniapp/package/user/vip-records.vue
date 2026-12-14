<template>
	<view class="vip-records-page" :class="{ 'is-empty': !vipRecords.length }">
		<view v-if="!vipRecords.length" class="empty-state">
			<view v-if="loading" class="empty-loading">加载中...</view>
			<template v-else>
				<view class="empty-icon">
					<view class="empty-icon-top"></view>
					<view class="empty-icon-inner"></view>
					<view class="empty-icon-dot"></view>
				</view>
				<text class="empty-title">暂无开通记录</text>
			</template>
		</view>
		<view v-else class="record-list">
			<view v-for="item in vipRecords" :key="item.id" class="record-card">
				<view class="record-card-top">
					<text class="record-plan">{{ item.vipPlanName || item.title || '会员套餐' }}</text>
					<text class="record-status" :class="item.statusType">{{ item.statusText || item.orderStatus }}</text>
				</view>
				<text class="record-order-no">订单号：{{ displayOrderNo(item.orderNo) }}</text>
				<view class="record-card-bottom">
					<text class="record-price">{{ item.price || `¥${item.payAmount || 0}` }}</text>
					<text class="record-time">{{ item.payTime || item.createTime || '-' }}</text>
				</view>
			</view>
		</view>

		<view v-if="vipRecords.length" class="list-footer">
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
		displayOrderNo
	} from '@/common/orderDisplay.js'

	const {
		proxy
	} = getCurrentInstance()

	const vipRecords = ref([])
	const loading = ref(false)
	const loadingMore = ref(false)
	const page = ref(1)
	const total = ref(0)

	const hasMore = computed(() => vipRecords.value.length < total.value)

	const ensureLogin = () => {
		if (uni.getStorageSync('token')) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent('/package/user/vip-records')}`
		})
		return false
	}

	const mapVipRecord = item => ({
		id: item.id,
		orderNo: item.orderNo,
		orderStatus: item.orderStatus,
		vipPlanName: item.vipPlanName || item.title,
		title: item.title,
		price: item.price,
		payAmount: item.payAmount,
		statusText: mapVipRecordStatus(item.orderStatus),
		statusType: mapVipRecordStatusType(item.orderStatus),
		createTime: item.createTime,
		payTime: item.payTime
	})

	const mapVipRecordStatus = status => {
		if (status === 'pending_pay') return '待支付'
		if (status === 'canceled') return '已取消'
		if (status === 'completed' || status === 'done') return '已开通'
		return status || '-'
	}

	const mapVipRecordStatusType = status => {
		if (status === 'pending_pay') return 'pending'
		if (status === 'canceled') return 'canceled'
		if (status === 'completed' || status === 'done') return 'success'
		return 'default'
	}

	const loadVipRecords = async (reset = false) => {
		if (!ensureLogin()) {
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
			vipRecords.value = []
			loading.value = true
			showListLoading()
		} else {
			loadingMore.value = true
		}
		const currentPage = page.value
		try {
			const res = await proxy.$http.postJson('/app/photo/order/vipPage', {
				page: currentPage,
				limit: LIST_PAGE_SIZE
			})
			if (res.code === 0 && res.data) {
				const list = Array.isArray(res.data.records) ? res.data.records : (Array.isArray(res.data.list) ? res.data
					.list : [])
				total.value = Number(res.data.total || 0)
				vipRecords.value = mergePageRecords(vipRecords.value, list.map(mapVipRecord), reset)
				if (list.length >= LIST_PAGE_SIZE && vipRecords.value.length < total.value) {
					page.value = currentPage + 1
				}
			} else if (reset) {
				vipRecords.value = []
				total.value = 0
			}
		} catch (error) {
			console.error('loadVipRecords failed', error)
			if (reset) {
				vipRecords.value = []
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

	onShow(() => {
		loadVipRecords(true)
	})

	onPullDownRefresh(async () => {
		await loadVipRecords(true)
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadVipRecords(false)
	})
</script>

<style lang="scss" scoped>
	.vip-records-page {
		min-height: 100vh;
		padding: 24rpx;
		background: #f7f4ef;
		box-sizing: border-box;
	}

	.vip-records-page.is-empty {
		display: flex;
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

	.record-card {
		padding: 24rpx;
		border-radius: 20rpx;
		background: #fff;
	}

	.record-card-top {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.record-plan {
		font-size: 30rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.record-status {
		font-size: 22rpx;
		font-weight: 600;
	}

	.record-status.pending {
		color: #d39a48;
	}

	.record-status.canceled {
		color: #9e9080;
	}

	.record-status.success {
		color: #3ab75e;
	}

	.record-order-no {
		display: block;
		margin-top: 12rpx;
		font-size: 24rpx;
		color: #9e9080;
	}

	.record-card-bottom {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 16rpx;
	}

	.record-price {
		font-size: 32rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.record-time {
		font-size: 22rpx;
		color: #b0a495;
	}

	.list-footer {
		padding: 48rpx 0;
		text-align: center;
		color: #9e9080;
		font-size: 26rpx;
	}
</style>
