<template>
	<view class="order-page">
		<view class="tabs-row">
			<up-tabs :list="typeTabs" keyName="label" :scrollable="false" :current="currentTypeTabIndex"
				lineColor="#d3ab72" activeStyle="color: #5b4739; font-weight: 700;"
				inactiveStyle="color: #9e9080;" itemStyle="height: 96rpx; padding: 0;" @change="handleTypeTabChange" />
		</view>

		<view class="order-content">
			<view v-if="!filteredOrders.length" class="empty-card">
				<view class="empty-icon">
					<view class="empty-icon-inner"></view>
				</view>
				<text class="empty-title">当前分类暂无订单</text>
				<text class="empty-desc">去完成一次修复或发起一次冲印，下单记录会自动同步到这里。</text>
				<u-button text="去修复" shape="circle" plain color="#d3ab72"
					customStyle="margin-top: 40rpx; width: 280rpx; height: 80rpx;" @click="goRepair" />
			</view>

			<view v-for="item in filteredOrders" :key="item.id" class="order-card" @click="openOrderDetail(item)">
				<view class="card-left-bar" :class="item.type"></view>
				<view class="card-content">
					<view class="order-header">
						<view class="order-header-left">
							<text class="order-type-tag" :class="item.type">{{ item.typeText }}</text>
							<text class="order-id">订单编号：{{ displayOrderNo(item.orderNo) }}</text>
						</view>
						<view class="order-header-right">
							<text class="order-status" :class="item.statusType">{{ item.status }}</text>
							<text v-if="item.refundApplyStatusText" class="order-refund-status">{{ item.refundApplyStatusText }}</text>
						</view>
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
						<view v-if="item.statusType === 'pending'" class="action-btn primary"
							@click.stop="openOrderPay(item)">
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
						<view v-if="item.statusType === 'doing' && item.type === 'repair' && item.recordId"
							class="action-btn secondary" @click.stop="openRepairResult(item)">
							<text class="action-btn-text">查看修复结果</text>
						</view>
						<view v-if="item.type === 'print' && ['doing', 'shipped', 'done'].includes(item.statusType)"
							class="action-btn secondary" @click.stop="openLogistics(item)">
							<text class="action-btn-text">查看物流进度</text>
						</view>
						<view v-if="item.type === 'repair' && item.canReview" class="action-btn secondary"
							@click.stop="goReview(item)">
							<text class="action-btn-text">评价修复效果</text>
						</view>
						<text v-else-if="item.type === 'repair' && item.reviewed" class="order-reviewed-text">已提交修复评价</text>
					</view>
				</view>
			</view>
		</view>

		<view v-if="filteredOrders.length" class="list-footer">
			<text class="footer-text">{{ hasMore ? '上拉加载更多' : '没有更多了' }}</text>
		</view>

		<payment-popup v-model:show="payPopupShow" :title="paymentPopupTitle" :desc="paymentPopupDesc"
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
		onLoad,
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

	const currentTab = ref('all')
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
	const pendingPayOrderId = ref('')

	const paymentPopupDesc = computed(() => {
		if (currentPayOrder.value?.type === 'repair') {
			return '支付成功后，可继续保存高清原图并在订单中心查看服务状态'
		}
		return '支付成功后，商家将按收货地址冲印实体照片并安排发货'
	})
	const paymentPopupTitle = computed(() => currentPayOrder.value?.type === 'repair' ? '选择修复服务支付方式' : '选择订单支付方式')
	const currentPayAmountValue = computed(() => parsePayAmount(currentPayOrder.value?.price, currentPayOrder.value?.payAmount))

	const typeTabs = [{
		label: '全部',
		value: 'all'
	}, {
		label: '修复订单',
		value: 'repair'
	}, {
		label: '冲印订单',
		value: 'print'
	}]

	const currentTypeTabIndex = computed(() => typeTabs.findIndex(item => item.value === currentTab.value))
	const hasMore = computed(() => orders.value.length < total.value)

	const mapOrderItem = item => ({
		id: item.id,
		orderNo: item.orderNo,
		orderStatus: item.orderStatus,
		type: item.orderType,
		typeText: item.orderTypeText || item.orderType,
		name: item.title,
		time: item.createTime,
		price: item.price || `¥${item.payAmount}`,
		payAmount: Number(item.payAmount || 0),
		status: item.statusText,
		statusType: item.statusType,
		recordId: item.recordId,
		serviceTitle: item.serviceTitle,
		reviewed: !!item.reviewed,
		canReview: !!item.canReview,
		canConfirmReceive: !!item.canConfirmReceive,
		refundApplyStatus: item.refundApplyStatus,
		refundApplyStatusText: item.refundApplyStatusText
	})

	const filteredOrders = computed(() => {
		if (currentTab.value === 'all') {
			return orders.value
		}
		return orders.value.filter(item => item.type === currentTab.value)
	})

	const hasOrderActions = item => {
		if (item.statusType === 'pending') {
			return true
		}
		if (item.statusType === 'shipped' && item.canConfirmReceive) {
			return true
		}
		if (item.statusType === 'doing' && item.type === 'repair' && item.recordId) {
			return true
		}
		if (item.type === 'print' && ['doing', 'shipped', 'done'].includes(item.statusType)) {
			return true
		}
		if (item.type === 'repair' && (item.canReview || item.reviewed)) {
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
				orderType: currentTab.value === 'all' ? undefined : currentTab.value
			})
			if (res.code === 0 && res.data) {
				const list = (res.data.records || []).map(mapOrderItem)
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

	const handleTypeTabChange = item => {
		currentTab.value = typeTabs[item.index]?.value || 'all'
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

	const goRepair = () => {
		uni.switchTab({
			url: '/pages/msg/msg'
		})
	}

	const openOrderDetail = item => {
		uni.navigateTo({
			url: `/package/user/order-detail?id=${item.id}`
		})
	}

	const openRepairResult = item => {
		if (!item?.recordId) {
			return
		}
		uni.navigateTo({
			url: `/package/repair/result?id=${item.recordId}`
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

	const goReview = item => {
		const serviceTitle = item.serviceTitle || item.name || '照片修复服务'
		uni.navigateTo({
			url: `/package/service/feedback?source=repair-review&orderId=${item.id}&recordId=${item.recordId || ''}&serviceTitle=${encodeURIComponent(serviceTitle)}`
		})
	}

	onLoad(option => {
		if (option.tab) {
			currentTab.value = option.tab
		}
		if (option.pay === '1' && option.orderId) {
			pendingPayOrderId.value = `${option.orderId}`
		}
	})

	onShow(async () => {
		await loadOrders(true)
		loadWalletBalanceInfo()
		if (pendingPayOrderId.value) {
			const pendingOrder = orders.value.find(item => `${item.id}` === pendingPayOrderId.value)
			pendingPayOrderId.value = ''
			if (pendingOrder?.statusType === 'pending') {
				openOrderPay(pendingOrder)
			}
		}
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
	.order-page {
		padding: 0 28rpx 24rpx;
		box-sizing: border-box;
		background: #faf8f5;
	}

	.tabs-row {
		position: fixed;
		left: 0;
		top: 0rpx;
		/* #ifdef MP-WEIXIN */
		top: 0rpx;
		/* #endif */
		z-index: 20;
		width: 100%;
		padding: 0 28rpx env(safe-area-inset-top);
		background: rgba(250, 248, 245, 0.96);
		box-sizing: border-box;
	}

	.order-content {
		padding-top: calc(96rpx + env(safe-area-inset-top) + 24rpx);
	}

	:deep(.up-tabs) {
		background: transparent;
	}

	:deep(.u-tabs__wrapper__nav) {
		background: #faf8f5;
	}

	:deep(.u-tabs__wrapper__nav__item) {
		flex: 1;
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
		display: flex;
		align-items: center;
		justify-content: center;
		background: #faf5ed;
		border-radius: 50%;
		margin-bottom: 32rpx;
	}

	.empty-icon-inner {
		width: 64rpx;
		height: 64rpx;
		border: 4rpx solid #d3ab72;
		border-radius: 16rpx;
		position: relative;
	}

	.empty-icon-inner::after {
		content: '';
		position: absolute;
		top: 50%;
		left: 50%;
		transform: translate(-50%, -50%);
		width: 24rpx;
		height: 4rpx;
		background: #d3ab72;
		border-radius: 2rpx;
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

	// .card-left-bar {
	// 	width: 8rpx;
	// 	flex-shrink: 0;
	// }

	// .card-left-bar.repair {
	// 	background: #d3ab72;
	// }

	// .card-left-bar.print {
	// 	background: #67a0ff;
	// }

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

	.order-header-right {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
		gap: 8rpx;
		flex-shrink: 0;
	}

	.order-refund-status {
		font-size: 22rpx;
		color: #c07a4d;
		line-height: 1.2;
	}

	.order-type-tag {
		padding: 4rpx 14rpx;
		border-radius: 8rpx;
		font-size: 22rpx;
		font-weight: 500;
	}

	.order-type-tag.repair {
		background: #fff8ed;
		color: #d3ab72;
	}

	.order-type-tag.print {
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

	.order-reviewed-text {
		font-size: 24rpx;
		color: #b5a898;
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
