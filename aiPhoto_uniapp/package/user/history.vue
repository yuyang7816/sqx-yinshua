<template>
	<view class="history-page" :class="{ 'has-fixed-tabs': records.length, 'has-merge-bar': selectionMode }">
		<!-- 筛选：订单状态 -->
		<view v-if="records.length || hasActiveFilter" class="filter-section">
			<view class="filter-toolbar">
				<view v-if="!selectionMode" class="merge-entry" @click="enterSelectionMode">
					<view class="merge-entry-left">
						<view class="merge-entry-icon">
							<view class="merge-entry-icon-stack"></view>
							<view class="merge-entry-icon-plus"></view>
						</view>
						<view class="merge-entry-copy">
							<text class="merge-entry-title">合并冲印</text>
							<text class="merge-entry-desc">多张照片一次下单，更省心</text>
						</view>
					</view>
					<view class="merge-entry-action">
						<text class="merge-entry-action-text">去选择</text>
						<u-icon name="arrow-right" color="#ffffff" size="12" />
					</view>
				</view>
				<view v-else class="merge-selection-bar">
					<text class="merge-selection-tip">点击照片进行多选，至少选择 2 张</text>
					<view class="merge-selection-cancel" @click="exitSelectionMode">
						<text class="merge-selection-cancel-text">取消</text>
					</view>
				</view>
			</view>
			<view class="filter-block">
				<!-- <text class="filter-label">订单状态</text> -->
				<scroll-view class="filter-scroll" scroll-x show-scrollbar="false">
					<view class="filter-chip-row">
						<view v-for="item in orderStatusOptions" :key="item.value" class="filter-chip"
							:class="{ active: activeOrderStatus === item.value }" @click="changeOrderStatus(item.value)">
							<text class="filter-chip-text">{{ item.label }}</text>
						</view>
					</view>
				</scroll-view>
			</view>
		</view>

		<!-- 空状态 - 无记录 -->
		<view v-if="!records.length && !loading" class="empty-state">
			<view class="empty-illustration">
				<view class="empty-icon-box">
					<view class="empty-icon-photo">
						<view class="empty-icon-mountain"></view>
						<view class="empty-icon-sun"></view>
					</view>
				</view>
			</view>
			<text class="empty-title">{{ hasActiveFilter ? '当前筛选下暂无记录' : '还没有修复记录' }}</text>
			<text class="empty-desc">{{ hasActiveFilter ? '可以切换其他筛选条件，或继续发起新的照片修复' : '完成一次照片修复后，结果会自动沉淀到这里' }}</text>
			<view class="empty-action">
				<view class="primary-btn" @click="goRepair">
					<text class="primary-btn-text">{{ hasActiveFilter ? '继续修复' : '立即修复' }}</text>
				</view>
			</view>
		</view>

		<!-- 记录列表 -->
		<view v-else-if="records.length" class="records-list">
			<view v-for="item in records" :key="item.id" class="record-item"
				:class="{ selectable: selectionMode, selected: isSelected(item.id) }"
				@click="handleRecordClick(item)">
				<view v-if="selectionMode" class="record-select-box" @click.stop="toggleSelect(item)">
					<view class="record-select-dot" :class="{ checked: isSelected(item.id), disabled: !item.canMergePrint }"></view>
				</view>
				<view class="record-content">
				<view class="record-meta-row">
					<text class="record-time">{{ item.time }}</text>
					<view class="record-status-badge" :class="item.primaryStatusType">
						<text class="record-status-text">{{ item.primaryStatusText }}</text>
					</view>
				</view>

				<view class="record-main">
					<view class="record-thumb">
						<u-image :src="item.thumbUrl || item.filePath || '/static/logo.png'" width="140rpx" height="140rpx"
							radius="16rpx" mode="aspectFill" />
					</view>

					<view class="record-body">
						<view class="record-top">
							<text class="record-title">{{ item.title }}</text>
						</view>

						<view class="record-tags">
							<text v-for="tag in item.tags" :key="tag.text" class="tag-item"
								:style="{ background: tag.bg, color: tag.color }">{{ tag.text }}</text>
						</view>

						<text v-if="item.repairOrderStatusText" class="record-hint">{{ item.repairOrderStatusText }}</text>

						<view v-if="item.pendingRepairOrder" class="pay-bar" @click.stop="goPayRepairOrder(item)">
							<view class="pay-bar-icon"></view>
							<text class="pay-bar-text">修复订单待支付 {{ item.pendingRepairOrder.price }}</text>
							<view class="pay-bar-btn">
								<text class="pay-bar-btn-text">去支付</text>
								<u-icon name="arrow-right" color="#ffffff" size="10" />
							</view>
						</view>

						<view v-else class="record-actions">
							<view class="action-btn primary" @click.stop="openResult(item)">
								<text class="action-btn-text">{{ item.saved ? '查看结果' : '保存原图' }}</text>
							</view>
							<view v-if="item.repairOrderId" class="action-btn secondary"
								@click.stop="openOrderDetail(item.repairOrderId)">
								<text class="action-btn-text">查看详情</text>
							</view>
							<view v-if="item.canReview" class="action-btn secondary"
								@click.stop="goReview(item)">
								<text class="action-btn-text">去评价</text>
							</view>
							<view v-else-if="item.reviewed" class="action-btn secondary disabled">
								<text class="action-btn-text">已评价</text>
							</view>
						</view>
					</view>
				</view>
				</view>
			</view>
		</view>

		<view v-if="selectionMode" class="merge-bar">
			<view class="merge-bar-info">
				<text class="merge-bar-text">已选 {{ selectedIds.length }} 张</text>
				<text class="merge-bar-hint">{{ selectedIds.length < 2 ? '还需再选 ' + (2 - selectedIds.length) + ' 张' : '可以合并下单了' }}</text>
			</view>
			<view class="merge-bar-btn" :class="{ disabled: selectedIds.length < 2 }" @click="goBatchPrint">
				<text class="merge-bar-btn-text">合并冲印</text>
				<u-icon name="arrow-right" color="#ffffff" size="12" />
			</view>
		</view>

		<view v-if="records.length" class="list-footer">
			<view class="footer-line"></view>
			<text class="footer-text">{{ hasMore ? '上拉加载更多' : '没有更多了' }}</text>
			<view class="footer-line"></view>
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

	const {
		proxy
	} = getCurrentInstance()

	const records = ref([])
	const loading = ref(false)
	const loadingMore = ref(false)
	const page = ref(1)
	const total = ref(0)
	const activeOrderStatus = ref('all')
	const selectionMode = ref(false)
	const selectedIds = ref([])

	const hasActiveFilter = computed(() => activeOrderStatus.value !== 'all')
	const hasMore = computed(() => records.value.length < total.value)

	const orderStatusOptions = computed(() => [{
		label: '全部',
		value: 'all'
	}, {
		label: '待支付',
		value: 'pending_pay'
	}, {
		label: '修复中',
		value: 'processing'
	}, {
		label: '已完成',
		value: 'completed'
	}, {
		label: '待评价',
		value: 'can_review'
	}])

	const resolveOrderStatusType = recordStatus => {
		if (recordStatus === 'pending_pay') {
			return 'pending'
		}
		if (recordStatus === 'processing') {
			return 'doing'
		}
		if (recordStatus === 'saved') {
			return 'saved'
		}
		return 'normal'
	}

	const resolvePrimaryStatus = (item, recordStatus, pendingRepairOrder) => {
		if (pendingRepairOrder || recordStatus === 'pending_pay') {
			return {
				text: '待支付',
				type: 'pending'
			}
		}
		if (recordStatus === 'processing') {
			return {
				text: '修复中',
				type: 'doing'
			}
		}
		if (!item.saved) {
			return {
				text: '待保存高清图',
				type: 'normal'
			}
		}
		if (item.canReview) {
			return {
				text: '待评价',
				type: 'normal'
			}
		}
		return {
			text: '已保存',
			type: 'saved'
		}
	}

	const mapRecordItem = item => {
		const pendingRepairOrder = item.pendingRepairOrderId ? {
			id: item.pendingRepairOrderId,
			price: item.pendingRepairOrderPrice
		} : null
		const recordStatus = item.recordStatus || (pendingRepairOrder ? 'pending_pay' : item.saved ? 'saved' : 'unsaved')
		const primaryStatus = resolvePrimaryStatus(item, recordStatus, pendingRepairOrder)
		return {
			id: item.id,
			title: item.title || item.serviceTitle || '修复记录',
			time: item.createTime,
			saved: !!item.saved,
			reviewed: !!item.reviewed,
			canReview: !!item.canReview,
			repairOrderId: item.repairOrderId,
			recordStatus,
			filePath: item.filePath || item.thumbUrl,
			thumbUrl: item.thumbUrl || item.filePath,
			pendingRepairOrder,
			tags: item.serviceTitle ? [{
				text: item.serviceTitle,
				bg: '#faf2e5',
				color: '#d3ab72'
			}] : [],
			orderStatusText: item.orderStatusText || item.recordStatusText || '',
			orderStatusType: resolveOrderStatusType(recordStatus),
			primaryStatusText: primaryStatus.text,
			primaryStatusType: primaryStatus.type,
			repairOrderStatusText: pendingRepairOrder ? '修复服务待支付，支付后将进入处理流程' :
				recordStatus === 'processing' ? '照片正在修复中，完成后可保存高清原图' :
				item.saved ? '修复服务已完成，可继续查看和保存' : '修复已完成，请尽快保存高清原图',
			cardStatusText: item.savedText || (item.saved ? '已保存' : '未保存'),
			cardStatusType: pendingRepairOrder ? 'pending' : item.saved ? 'saved' : 'normal',
			canMergePrint: !!item.canMergePrint,
			cannotMergePrintReason: item.cannotMergePrintReason || ''
		}
	}

	const isSelected = id => selectedIds.value.includes(id)

	const enterSelectionMode = () => {
		selectionMode.value = true
		selectedIds.value = []
	}

	const exitSelectionMode = () => {
		selectionMode.value = false
		selectedIds.value = []
	}

	const toggleSelect = item => {
		if (!item?.canMergePrint) {
			uni.showToast({
				title: item.cannotMergePrintReason || '该照片暂不可合并冲印',
				icon: 'none'
			})
			return
		}
		const index = selectedIds.value.indexOf(item.id)
		if (index >= 0) {
			selectedIds.value.splice(index, 1)
			return
		}
		if (selectedIds.value.length >= 10) {
			uni.showToast({
				title: '最多选择10张照片',
				icon: 'none'
			})
			return
		}
		selectedIds.value.push(item.id)
	}

	const handleRecordClick = item => {
		if (selectionMode.value) {
			toggleSelect(item)
			return
		}
		openResult(item)
	}

	const goBatchPrint = () => {
		if (selectedIds.value.length < 2) {
			uni.showToast({
				title: '请至少选择2张照片',
				icon: 'none'
			})
			return
		}
		uni.navigateTo({
			url: `/package/repair/print-batch-order?recordIds=${selectedIds.value.join(',')}`
		})
	}

	const loadRecords = async (reset = false) => {
		const token = uni.getStorageSync('token')
		if (!token) {
			records.value = []
			total.value = 0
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
			const res = await proxy.$http.postJson('/app/photo/repair/recordPage', {
				page: currentPage,
				limit: LIST_PAGE_SIZE,
				filterStatus: activeOrderStatus.value === 'all' ? undefined : activeOrderStatus.value
			})
			if (res.code === 0 && res.data) {
				const list = (res.data.records || []).map(mapRecordItem)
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

	const refreshRecords = () => loadRecords(true)

	const changeOrderStatus = value => {
		activeOrderStatus.value = value
		loadRecords(true)
	}

	const goReview = item => {
		const serviceTitle = item.tags?.[0]?.text || item.title || '照片修复'
		uni.navigateTo({
			url: `/package/service/feedback?source=repair-review&orderId=${item.repairOrderId || item.pendingRepairOrder?.id || ''}&recordId=${item.id}&serviceTitle=${encodeURIComponent(serviceTitle)}`
		})
	}

	const openResult = item => {
		uni.navigateTo({
			url: `/package/repair/result?id=${item.id}`
		})
	}

	const goRepair = () => {
		uni.switchTab({
			url: '/pages/msg/msg'
		})
	}

	const goPayRepairOrder = item => {
		if (!item.pendingRepairOrder?.id) {
			return
		}
		uni.navigateTo({
			url: `/package/user/order?tab=repair&orderId=${item.pendingRepairOrder.id}&pay=1`
		})
	}

	const openOrderDetail = orderId => {
		if (!orderId) {
			return
		}
		uni.navigateTo({
			url: `/package/user/order-detail?id=${orderId}`
		})
	}

	onShow(() => {
		exitSelectionMode()
		loadRecords(true)
	})

	onPullDownRefresh(async () => {
		exitSelectionMode()
		await loadRecords(true)
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadRecords(false)
	})
</script>

<style lang="scss" scoped>
	.history-page {
		min-height: 100vh;
		background: #faf8f5;
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
		padding-bottom: calc(40rpx + constant(safe-area-inset-bottom));
	}

	.history-page.has-fixed-tabs {
		padding-top: calc(196rpx + env(safe-area-inset-top));
		padding-top: calc(196rpx + constant(safe-area-inset-top));
	}

	.history-page.has-merge-bar {
		padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
		padding-bottom: calc(140rpx + constant(safe-area-inset-bottom));
	}

	.filter-section {
		position: fixed;
		top: 0rpx;
		/* #ifdef MP-WEIXIN */
		top: 0rpx;
		/* #endif */
		left: 0;
		right: 0;
		z-index: 20;
		padding: 16rpx 24rpx 14rpx;
		background: #faf8f5;
		box-sizing: border-box;
		border-bottom: 1rpx solid rgba(234, 223, 207, 0.72);
	}

	.filter-toolbar {
		margin-bottom: 16rpx;
	}

	.merge-entry {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		padding: 20rpx 24rpx;
		border-radius: 20rpx;
		background: linear-gradient(135deg, #fff8ed 0%, #fff3df 100%);
		border: 1rpx solid rgba(211, 171, 114, 0.42);
		box-shadow: 0 8rpx 24rpx rgba(211, 171, 114, 0.16);
	}

	.merge-entry-left {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex: 1;
		min-width: 0;
	}

	.merge-entry-icon {
		position: relative;
		width: 64rpx;
		height: 64rpx;
		border-radius: 18rpx;
		background: linear-gradient(135deg, #d3ab72 0%, #b8925a 100%);
		flex-shrink: 0;
		box-shadow: 0 6rpx 16rpx rgba(184, 146, 90, 0.28);
	}

	.merge-entry-icon-stack {
		position: absolute;
		top: 18rpx;
		left: 16rpx;
		width: 24rpx;
		height: 18rpx;
		border: 2rpx solid rgba(255, 255, 255, 0.92);
		border-radius: 4rpx;
		box-shadow: 10rpx -8rpx 0 -2rpx rgba(255, 255, 255, 0.55);
	}

	.merge-entry-icon-plus {
		position: absolute;
		right: 10rpx;
		bottom: 10rpx;
		width: 18rpx;
		height: 18rpx;
		border-radius: 50%;
		background: #ffffff;

		&::before,
		&::after {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			background: #b8925a;
			border-radius: 2rpx;
			transform: translate(-50%, -50%);
		}

		&::before {
			width: 10rpx;
			height: 2rpx;
		}

		&::after {
			width: 2rpx;
			height: 10rpx;
		}
	}

	.merge-entry-copy {
		display: flex;
		flex-direction: column;
		gap: 6rpx;
		min-width: 0;
	}

	.merge-entry-title {
		font-size: 30rpx;
		font-weight: 700;
		color: #5b4739;
		line-height: 1.2;
	}

	.merge-entry-desc {
		font-size: 22rpx;
		color: #a68b62;
		line-height: 1.4;
	}

	.merge-entry-action {
		display: flex;
		align-items: center;
		gap: 6rpx;
		padding: 14rpx 22rpx;
		border-radius: 999rpx;
		background: linear-gradient(135deg, #d3ab72 0%, #c39a62 100%);
		box-shadow: 0 6rpx 16rpx rgba(211, 171, 114, 0.28);
		flex-shrink: 0;
	}

	.merge-entry-action-text {
		font-size: 24rpx;
		color: #ffffff;
		font-weight: 600;
		white-space: nowrap;
	}

	.merge-selection-bar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		padding: 18rpx 22rpx;
		border-radius: 16rpx;
		background: rgba(255, 255, 255, 0.96);
		border: 1rpx dashed rgba(213, 185, 141, 0.72);
	}

	.merge-selection-tip {
		flex: 1;
		font-size: 24rpx;
		color: #8f8070;
		line-height: 1.5;
	}

	.merge-selection-cancel {
		padding: 10rpx 22rpx;
		border-radius: 999rpx;
		background: #f5f0e8;
		border: 1rpx solid #e8dfd2;
		flex-shrink: 0;
	}

	.merge-selection-cancel-text {
		font-size: 24rpx;
		color: #9a8a7a;
		font-weight: 600;
	}

	.filter-label {
		display: block;
		margin-bottom: 10rpx;
		font-size: 22rpx;
		color: #b8a898;
		font-weight: 600;
	}

	.filter-scroll {
		width: 100%;
		white-space: nowrap;
	}

	.filter-chip-row {
		display: inline-flex;
		gap: 12rpx;
		padding-bottom: 4rpx;
	}

	.filter-chip {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 12rpx 24rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.96);
		border: 1rpx solid #efe4d4;
		box-shadow: 0 4rpx 12rpx rgba(119, 95, 66, 0.04);
	}

	.filter-chip.active {
		background: #fff8ed;
		border-color: #d3ab72;
		box-shadow: 0 6rpx 16rpx rgba(211, 171, 114, 0.16);
	}

	.filter-chip-text {
		font-size: 24rpx;
		color: #8f8070;
		font-weight: 500;
		white-space: nowrap;
	}

	.filter-chip.active .filter-chip-text {
		color: #5b4739;
		font-weight: 700;
	}

	.empty-state {
		padding: 300rpx 48rpx;
		text-align: center;
	}

	.empty-illustration {
		margin-bottom: 36rpx;
	}

	.empty-icon-box {
		width: 160rpx;
		height: 160rpx;
		margin: 0 auto;
		background: linear-gradient(135deg, #f5ebe0 0%, #efe4d4 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.empty-icon-photo {
		width: 56rpx;
		height: 44rpx;
		background: #d3ab72;
		border-radius: 6rpx;
		position: relative;
		overflow: hidden;
	}

	.empty-icon-mountain {
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 0;
		height: 0;
		border-left: 20rpx solid transparent;
		border-right: 20rpx solid transparent;
		border-bottom: 24rpx solid rgba(255, 255, 255, 0.3);
	}

	.empty-icon-sun {
		position: absolute;
		top: 8rpx;
		right: 8rpx;
		width: 10rpx;
		height: 10rpx;
		background: rgba(255, 255, 255, 0.5);
		border-radius: 50%;
	}

	.empty-title {
		display: block;
		font-size: 32rpx;
		font-weight: 700;
		color: #5a4638;
	}

	.empty-desc {
		display: block;
		margin-top: 16rpx;
		font-size: 26rpx;
		color: #a89a8a;
		line-height: 1.6;
		padding: 0 20rpx;
	}

	.empty-action {
		margin-top: 48rpx;
	}

	.primary-btn {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 22rpx 64rpx;
		background: #d3ab72;
		border-radius: 999rpx;
		box-shadow: 0 8rpx 24rpx rgba(211, 171, 114, 0.3);
	}

	.primary-btn-text {
		font-size: 28rpx;
		color: #ffffff;
		font-weight: 600;
	}

	.records-list {
		padding: 0 28rpx;
		margin-top: 7%;
	}

	.record-item {
		display: flex;
		align-items: stretch;
		gap: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		background: #ffffff;
		border-radius: 20rpx;
		border: 1rpx solid #f0ebe4;
	}

	.record-item.selected {
		border-color: rgba(213, 185, 141, 0.8);
		box-shadow: 0 0 0 2rpx rgba(213, 185, 141, 0.18);
	}

	.record-content {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.record-select-box {
		display: flex;
		align-items: center;
		padding-top: 8rpx;
	}

	.record-select-dot {
		width: 32rpx;
		height: 32rpx;
		border-radius: 50%;
		border: 2rpx solid #d5b98d;
		box-sizing: border-box;
	}

	.record-select-dot.checked {
		background: #d5b98d;
		box-shadow: inset 0 0 0 6rpx #ffffff;
	}

	.record-select-dot.disabled {
		border-color: #ddd;
		background: #f5f5f5;
	}

	.merge-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 30;
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
		padding: 20rpx 24rpx calc(20rpx + constant(safe-area-inset-bottom));
		background: rgba(255, 255, 255, 0.98);
		box-shadow: 0 -8rpx 24rpx rgba(0, 0, 0, 0.06);
	}

	.merge-bar-info {
		display: flex;
		flex-direction: column;
		gap: 6rpx;
		min-width: 0;
	}

	.merge-bar-text {
		font-size: 28rpx;
		color: #5a534c;
		font-weight: 700;
	}

	.merge-bar-hint {
		font-size: 22rpx;
		color: #b8a898;
	}

	.merge-bar-btn {
		display: flex;
		align-items: center;
		gap: 8rpx;
		padding: 20rpx 36rpx;
		border-radius: 999rpx;
		background: linear-gradient(135deg, #d3ab72 0%, #c39a62 100%);
		box-shadow: 0 8rpx 20rpx rgba(211, 171, 114, 0.28);
		flex-shrink: 0;
	}

	.merge-bar-btn.disabled {
		opacity: 0.45;
		box-shadow: none;
	}

	.merge-bar-btn-text {
		font-size: 28rpx;
		color: #ffffff;
		font-weight: 700;
	}

	.record-main {
		display: flex;
		align-items: flex-start;
		gap: 24rpx;
	}

	.record-status-group {
		display: flex;
		flex-wrap: wrap;
		justify-content: flex-end;
		gap: 8rpx;
	}

	.record-status-badge {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 4rpx 12rpx;
		border-radius: 999rpx;
		font-size: 18rpx;
		font-weight: 600;
		white-space: nowrap;
	}

	.record-status-badge.pending {
		background: #fff6e7;
		color: #d39a48;
	}

	.record-status-badge.saved {
		background: #e9faec;
		color: #3ab75e;
	}

	.record-status-badge.doing {
		background: #f0f5ff;
		color: #4d87ff;
	}

	.record-status-badge.normal {
		background: #f5efe5;
		color: #8f8070;
	}

	.record-body {
		flex: 1;
		min-width: 0;
	}

	.record-meta-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 16rpx;
	}

	.record-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #4a3b2e;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.record-time {
		flex: 1;
		font-size: 22rpx;
		color: #b8a898;
		min-width: 0;
	}

	.record-tags {
		display: flex;
		gap: 10rpx;
		margin-top: 12rpx;
		flex-wrap: wrap;
	}

	.tag-item {
		padding: 4rpx 12rpx;
		border-radius: 8rpx;
		font-size: 20rpx;
		font-weight: 500;
	}

	.record-hint {
		display: block;
		margin-top: 12rpx;
		font-size: 22rpx;
		color: #b8a898;
		line-height: 1.5;
	}

	.pay-bar {
		display: flex;
		align-items: center;
		gap: 12rpx;
		margin-top: 14rpx;
		padding: 16rpx 18rpx;
		background: #fff9ed;
		border-radius: 12rpx;
		border: 1rpx solid #f5e6c8;
	}

	.pay-bar-icon {
		width: 28rpx;
		height: 28rpx;
		border-radius: 50%;
		background: #fff3da;
		flex-shrink: 0;
	}

	.pay-bar-text {
		flex: 1;
		font-size: 24rpx;
		color: #b8925a;
		font-weight: 500;
	}

	.pay-bar-btn {
		display: flex;
		align-items: center;
		gap: 6rpx;
		padding: 10rpx 22rpx;
		background: #d3ab72;
		border-radius: 999rpx;
	}

	.pay-bar-btn-text {
		font-size: 22rpx;
		color: #ffffff;
		font-weight: 600;
	}

	.record-actions {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		margin-top: 14rpx;
	}

	.action-btn {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 12rpx 24rpx;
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

	.action-btn.disabled {
		opacity: 0.72;
	}

	.list-footer {
		display: flex;
		align-items: center;
		gap: 24rpx;
		padding: 32rpx 48rpx calc(32rpx + env(safe-area-inset-bottom));
		margin-top: 8rpx;
	}

	.footer-line {
		flex: 1;
		height: 1rpx;
		background: linear-gradient(90deg, transparent, #e0d5c8, transparent);
	}

	.footer-text {
		font-size: 24rpx;
		color: #c4b8a8;
		white-space: nowrap;
	}
</style>
