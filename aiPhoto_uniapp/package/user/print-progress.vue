<template>
	<view class="print-progress-page">
		<view v-if="orders.length || hasActiveFilter" class="status-tabs-row">
			<scroll-view class="status-scroll" scroll-x show-scrollbar="false">
				<view class="status-chip-row">
					<view v-for="item in statusTabs" :key="item.value" class="status-chip"
						:class="{ active: activeStatusFilter === item.value }" @click="changeStatusFilter(item.value)">
						<text class="status-chip-text">{{ item.label }}</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<view class="order-content" :class="{ 'with-status-tabs': orders.length || hasActiveFilter }">
			<view v-if="!filteredOrders.length" class="empty-card">
				<view class="empty-icon">
					<view class="empty-icon-top"></view>
					<view class="empty-icon-inner"></view>
					<view class="empty-icon-dot"></view>
				</view>
				<text class="empty-title">{{ hasActiveFilter ? '当前筛选下暂无冲印订单' : '暂无冲印订单' }}</text>
				<text class="empty-desc">冲印订单支付后，制作与发货进度会同步展示在这里。</text>
			</view>

			<view v-for="item in filteredOrders" :key="item.id" class="order-card" @click="openOrderDetail(item)">
				<!-- <view class="card-left-bar"></view> -->
				<view class="card-content">
					<view class="order-header">
						<view class="order-header-left">
							<text class="order-type-tag">冲印订单</text>
							<text class="order-id">订单编号：{{ displayOrderNo(item.orderNo) }}</text>
						</view>
						<text class="order-status" :class="item.statusType">{{ item.status }}</text>
					</view>

					<view class="order-body">
						<view class="order-info">
							<text class="order-name">{{ item.name }}</text>
							<text class="order-time">{{ item.time }}</text>
						</view>
						<view class="order-price-wrap">
							<text class="order-price">{{ item.price }}</text>
						</view>
					</view>

					<view v-if="hasOrderActions(item)" class="order-footer">
						<view v-if="item.statusType === 'pending'" class="action-btn primary" @click.stop="openOrderPay(item)">
							<text class="action-btn-text">立即支付</text>
						</view>
						<view v-if="item.statusType === 'pending'" class="action-btn secondary"
							:class="{ loading: cancelingOrderId === item.id }" @click.stop="cancelOrder(item)">
							<text class="action-btn-text">{{ cancelingOrderId === item.id ? '取消中...' : '取消订单' }}</text>
						</view>
						<view v-if="item.statusType === 'shipped' && item.canConfirmReceive" class="action-btn primary"
							:class="{ loading: confirmingOrderId === item.id }" @click.stop="confirmReceive(item)">
							<text class="action-btn-text">{{ confirmingOrderId === item.id ? '提交中...' : '确认收货' }}</text>
						</view>
						<view v-if="['doing', 'shipped', 'done'].includes(item.statusType)" class="action-btn secondary"
							@click.stop="openLogistics(item)">
							<text class="action-btn-text">查看物流进度</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<view v-if="filteredOrders.length" class="list-footer">
			<text class="footer-text">{{ hasMore ? '上拉加载更多' : '没有更多了' }}</text>
		</view>

		<payment-popup v-model:show="payPopupShow" title="选择冲印订单支付方式" desc="支付成功后，商家将按收货地址冲印实体照片并安排发货"
			:amount="currentPayOrder?.price || ''" :pay-amount="currentPayAmountValue" :wallet-balance="walletBalance"
			:loading="isPaying" @confirm="confirmOrderPay" />
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import PaymentPopup from '@/components/payment-popup/payment-popup.vue'
	import {
		requestOrderPay,
		getPayLabelMap
	} from '@/common/pay.js'
	import {
		loadWalletBalance,
		validateBalancePay,
		parsePayAmount
	} from '@/common/wallet.js'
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

	const activeStatusFilter = ref('all')
	const orders = ref([])
	const loading = ref(false)
	const loadingMore = ref(false)
	const page = ref(1)
	const total = ref(0)
	const payPopupShow = ref(false)
	const isPaying = ref(false)
	const confirmingOrderId = ref(null)
	const cancelingOrderId = ref(null)
	const currentPayOrder = ref(null)
	const walletBalance = ref(null)

	const hasActiveFilter = computed(() => activeStatusFilter.value !== 'all')
	const hasMore = computed(() => orders.value.length < total.value)
	const currentPayAmountValue = computed(() => parsePayAmount(currentPayOrder.value?.price, currentPayOrder.value
		?.payAmount))

	const resolveStatusFilterType = item => {
		if (item.orderStatus === 'paid' || item.orderStatus === 'processing') {
			return 'doing'
		}
		return item.statusType
	}

	const statusTabs = computed(() => [{
		label: '全部',
		value: 'all'
	}, {
		label: '待支付',
		value: 'pending'
	}, {
		label: '制作中',
		value: 'doing'
	}, {
		label: '待收货',
		value: 'shipped'
	}, {
		label: '已完成',
		value: 'done'
	}])

	const resolveOrderStatusParam = filterValue => {
		if (filterValue === 'pending') {
			return 'pending_pay'
		}
		if (filterValue === 'shipped') {
			return 'shipped'
		}
		if (filterValue === 'done') {
			return 'completed'
		}
		if (filterValue === 'doing') {
			return 'processing'
		}
		return undefined
	}

	const mapOrderItem = item => ({
		id: item.id,
		orderNo: item.orderNo,
		orderStatus: item.orderStatus,
		name: item.title,
		time: item.createTime,
		price: item.price || `¥${item.payAmount}`,
		payAmount: Number(item.payAmount || 0),
		status: item.statusText,
		statusType: item.statusType,
		canConfirmReceive: !!item.canConfirmReceive
	})

	const filteredOrders = computed(() => {
		if (activeStatusFilter.value === 'all') {
			return orders.value
		}
		return orders.value.filter(item => resolveStatusFilterType(item) === activeStatusFilter.value)
	})

	const hasOrderActions = item => {
		if (item.statusType === 'pending') {
			return true
		}
		if (item.statusType === 'shipped' && item.canConfirmReceive) {
			return true
		}
		if (['doing', 'shipped', 'done'].includes(item.statusType)) {
			return true
		}
		return false
	}

	const loadOrders = async (reset = false) => {
		if (loading.value || loadingMore.value) {
			return
		}
		if (!reset && !hasMore.value) {
			return
		}
		if (reset) {
			page.value = 1
			orders.value = []
			loading.value = true
			showListLoading()
		} else {
			loadingMore.value = true
		}
		const currentPage = page.value
		try {
			const res = await proxy.$http.postJson('/app/photo/order/page', {
				page: currentPage,
				limit: LIST_PAGE_SIZE,
				orderType: 'print',
				orderStatus: resolveOrderStatusParam(activeStatusFilter.value)
			})
			if (res.code === 0 && res.data) {
				let list = (res.data.records || []).map(mapOrderItem)
				if (activeStatusFilter.value === 'doing') {
					list = list.filter(item => resolveStatusFilterType(item) === 'doing')
				}
				total.value = Number(res.data.total || 0)
				orders.value = mergePageRecords(orders.value, list, reset)
				if (list.length >= LIST_PAGE_SIZE && orders.value.length < total.value) {
					page.value = currentPage + 1
				}
			} else if (reset) {
				orders.value = []
				total.value = 0
			}
		} catch (error) {
			console.error('loadOrders failed', error)
			if (reset) {
				orders.value = []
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

	const refreshOrders = () => loadOrders(true)

	const changeStatusFilter = value => {
		activeStatusFilter.value = value
		loadOrders(true)
	}

	const loadWalletBalanceInfo = async () => {
		walletBalance.value = await loadWalletBalance(proxy.$http)
	}

	const openOrderPay = async item => {
		currentPayOrder.value = item
		await loadWalletBalanceInfo()
		payPopupShow.value = true
	}

	const confirmOrderPay = async payType => {
		if (isPaying.value || !currentPayOrder.value?.id) {
			return
		}
		if (payType === 'balance') {
			const message = validateBalancePay(walletBalance.value, currentPayAmountValue.value)
			if (message) {
				uni.showToast({
					title: message,
					icon: 'none'
				})
				return
			}
		}
		isPaying.value = true
		try {
			const payRes = await requestOrderPay(proxy.$http, {
				orderId: currentPayOrder.value.id,
				payChannel: payType
			})
			if (payRes?.redirected) {
				return
			}
			const payLabelMap = getPayLabelMap()
			payPopupShow.value = false
			await refreshOrders()
			uni.showToast({
				title: `${payLabelMap[payType] || '支付'}成功`,
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '支付失败',
				icon: 'none'
			})
		} finally {
			isPaying.value = false
		}
	}

	const confirmReceive = async item => {
		if (confirmingOrderId.value || !item?.id) {
			return
		}
		confirmingOrderId.value = item.id
		try {
			const res = await proxy.$http.postJson('/app/photo/order/confirmReceive', {
				id: item.id
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '确认收货失败')
			}
			await refreshOrders()
			uni.showToast({
				title: '已确认收货，订单完成',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '确认收货失败',
				icon: 'none'
			})
		} finally {
			confirmingOrderId.value = null
		}
	}

	const cancelOrder = async item => {
		if (cancelingOrderId.value || !item?.id) {
			return
		}
		const confirmed = await new Promise(resolve => {
			uni.showModal({
				title: '取消订单',
				content: '确认取消该待支付订单吗？',
				success: res => resolve(!!res.confirm)
			})
		})
		if (!confirmed) {
			return
		}
		cancelingOrderId.value = item.id
		try {
			const res = await proxy.$http.postJson('/app/photo/order/cancel', {
				id: item.id
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '取消订单失败')
			}
			await refreshOrders()
			uni.showToast({
				title: '订单已取消',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '取消订单失败',
				icon: 'none'
			})
		} finally {
			cancelingOrderId.value = null
		}
	}

	const openOrderDetail = item => {
		uni.navigateTo({
			url: `/package/user/order-detail?id=${item.id}`
		})
	}

	const openLogistics = item => {
		if (!item?.id) {
			return
		}
		uni.navigateTo({
			url: `/package/user/logistics?orderId=${item.id}`
		})
	}

	onShow(() => {
		loadOrders(true)
		loadWalletBalanceInfo()
	})

	onPullDownRefresh(async () => {
		await loadOrders(true)
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadOrders(false)
	})
</script>

<style lang="scss" scoped>
	.print-progress-page {
		min-height: 100vh;
		padding: 0 28rpx 24rpx;
		box-sizing: border-box;
		background: #faf8f5;
	}

	.status-tabs-row {
		position: fixed;
		left: 0;
		top: 0rpx;
		/* #ifdef MP-WEIXIN */
		top: 0rpx;
		/* #endif */
		z-index: 20;
		width: 100%;
		padding: 16rpx 28rpx 12rpx;
		background: rgba(250, 248, 245, 0.96);
		box-sizing: border-box;
		border-bottom: 1rpx solid rgba(234, 223, 207, 0.72);
	}

	.status-scroll {
		width: 100%;
		white-space: nowrap;
	}

	.status-chip-row {
		display: inline-flex;
		gap: 12rpx;
	}

	.status-chip {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 12rpx 24rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.96);
		border: 1rpx solid #efe4d4;
	}

	.status-chip.active {
		background: #fff8ed;
		border-color: #d3ab72;
	}

	.status-chip-text {
		font-size: 24rpx;
		color: #8f8070;
		font-weight: 500;
		white-space: nowrap;
	}

	.status-chip.active .status-chip-text {
		color: #5b4739;
		font-weight: 700;
	}

	.order-content {
		padding-top: calc(24rpx + env(safe-area-inset-top));
	}

	.order-content.with-status-tabs {
		padding-top: calc(120rpx + env(safe-area-inset-top));
	}

	.empty-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 80rpx 40rpx;
		margin-top: 40rpx;
		background: #ffffff;
		border-radius: 24rpx;
		border: 1rpx solid #f0ebe4;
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
		font-size: 32rpx;
		font-weight: 700;
		color: #5a4638;
	}

	.empty-desc {
		margin-top: 16rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: #9c8f80;
		text-align: center;
	}

	.order-card {
		display: flex;
		margin-bottom: 20rpx;
		background: #ffffff;
		border-radius: 20rpx;
		border: 1rpx solid #f0ebe4;
		overflow: hidden;
	}

	.card-left-bar {
		width: 8rpx;
		flex-shrink: 0;
		background: #67a0ff;
	}

	.card-content {
		flex: 1;
		padding: 24rpx 28rpx;
	}

	.order-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.order-header-left {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex-wrap: wrap;
	}

	.order-type-tag {
		padding: 4rpx 14rpx;
		border-radius: 8rpx;
		font-size: 22rpx;
		font-weight: 500;
		background: #f0f6ff;
		color: #67a0ff;
	}

	.order-id {
		font-size: 22rpx;
		color: #c4b8a8;
	}

	.order-status {
		padding: 4rpx 14rpx;
		border-radius: 8rpx;
		font-size: 22rpx;
		font-weight: 500;
		flex-shrink: 0;
	}

	.order-status.done {
		background: #f0faf2;
		color: #3ab75e;
	}

	.order-status.doing {
		background: #f0f5ff;
		color: #4d87ff;
	}

	.order-status.pending {
		background: #fff9ed;
		color: #d39a48;
	}

	.order-status.shipped {
		background: #fff7ed;
		color: #e08a2e;
	}

	.order-body {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		gap: 20rpx;
	}

	.order-info {
		flex: 1;
		min-width: 0;
	}

	.order-name {
		display: block;
		font-size: 30rpx;
		font-weight: 600;
		color: #5a4638;
		line-height: 1.4;
	}

	.order-time {
		display: block;
		margin-top: 10rpx;
		font-size: 24rpx;
		color: #b5a898;
	}

	.order-price-wrap {
		flex-shrink: 0;
		text-align: right;
	}

	.order-price {
		font-size: 36rpx;
		font-weight: 700;
		color: #5a4638;
	}

	.order-footer {
		display: flex;
		flex-wrap: wrap;
		justify-content: flex-end;
		align-items: center;
		gap: 16rpx;
		margin-top: 20rpx;
		padding-top: 20rpx;
		border-top: 1rpx solid #f5f0e8;
	}

	.action-btn {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 12rpx 28rpx;
		border-radius: 999rpx;
	}

	.action-btn.primary {
		background: #d3ab72;
	}

	.action-btn.secondary {
		background: #f5f0e8;
		border: 1rpx solid #e8dfd2;
	}

	.action-btn-text {
		font-size: 24rpx;
		font-weight: 600;
	}

	.action-btn.primary .action-btn-text {
		color: #ffffff;
	}

	.action-btn.secondary .action-btn-text {
		color: #9a8a7a;
	}

	.action-btn.loading {
		opacity: 0.72;
	}

	.list-footer {
		padding: 24rpx 0 40rpx;
		text-align: center;
	}

	.footer-text {
		font-size: 24rpx;
		color: #c4b8a8;
	}
</style>
