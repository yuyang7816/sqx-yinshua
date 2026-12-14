<template>
	<view class="order-detail-page">
		<!-- 顶部状态栏区域 -->
		<view v-if="order" class="status-banner">
			<view class="status-content">
				<view class="status-icon-wrap">
					<view class="status-icon" :class="order.statusType"></view>
				</view>
				<view class="status-text-wrap">
					<text class="status-title">{{ statusTitle }}</text>
					<text class="status-desc">{{ statusDesc }}</text>
				</view>
			</view>
		</view>

		<!-- 订单头部信息 -->
		<view v-if="order" class="detail-header">
			<view class="detail-card">
				<view class="card-tag" :class="order.type">{{ order.typeText }}</view>
				<view class="card-content">
					<view class="detail-head">
						<text class="detail-name">{{ order.name }}</text>
						<!-- <text class="detail-status" :class="order.statusType">{{ order.status }}</text> -->
					</view>

					<view class="info-list">
						<view class="info-row">
							<text class="info-label">订单编号</text>
							<view class="info-copy-wrap" @click="copyText(order.orderNo, '订单编号')">
								<text class="info-value copy-text">{{ displayOrderNo(order.orderNo) }}</text>
								<text v-if="hasOrderNo(order.orderNo)" class="copy-action">复制</text>
							</view>
						</view>
						<view class="info-row">
							<text class="info-label">下单时间</text>
							<text class="info-value">{{ order.time }}</text>
						</view>
						<view v-if="order.payTime" class="info-row">
							<text class="info-label">支付时间</text>
							<text class="info-value">{{ order.payTime }}</text>
						</view>
						<view class="info-row">
							<text class="info-label">支付金额</text>
							<text class="info-value price">{{ order.price }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 关联照片（修复/冲印订单） -->
		<view v-if="order && hasPhotoPreview" class="section-card photo-section">
			<view class="section-header">
				<view class="section-icon icon-photo"></view>
				<text class="section-title">{{ order.type === 'print' ? '冲印照片' : '修复照片' }}</text>
			</view>
			<view class="section-body photo-body">
				<view v-if="order.recordTitle || order.serviceTitle" class="photo-meta">
					<text v-if="order.recordTitle" class="photo-title">{{ order.recordTitle }}</text>
					<text v-if="order.serviceTitle" class="photo-subtitle">{{ order.serviceTitle }}</text>
				</view>
				<view class="photo-compare">
					<view class="photo-item" @click="previewImage(order.beforeImage)">
						<u-image :src="resolveImageUrl(order.beforeImage)" width="100%" height="220rpx" mode="aspectFill"
							radius="16rpx" />
						<text class="photo-tag">修复前</text>
					</view>
					<view class="photo-item" @click="previewImage(order.afterImage)">
						<u-image :src="resolveImageUrl(order.afterImage)" width="100%" height="220rpx" mode="aspectFill"
							radius="16rpx" />
						<text class="photo-tag photo-tag-after">修复后</text>
					</view>
				</view>
				<!-- <text class="photo-hint">点击照片可放大查看，便于确认是哪一张</text> -->
			</view>
		</view>

		<!-- 服务/会员信息 -->
		<view v-if="order && (order.serviceTitle || order.vipPlanName)" class="section-card">
			<view class="section-header">
				<view class="section-icon icon-service"></view>
				<text class="section-title">{{ order.type === 'vip' ? '会员信息' : '服务信息' }}</text>
			</view>
			<view class="section-body">
				<view v-if="order.type === 'vip' && order.vipPlanName" class="info-row">
					<text class="info-label">会员套餐</text>
					<text class="info-value">{{ order.vipPlanName }}</text>
				</view>
				<view v-if="order.serviceTitle" class="info-row">
					<text class="info-label">关联服务</text>
					<text class="info-value">{{ order.serviceTitle }}</text>
				</view>
			</view>
		</view>

		<!-- 冲印信息 -->
		<view v-if="order?.type === 'print'" class="section-card">
			<view class="section-header">
				<view class="section-icon icon-print"></view>
				<text class="section-title">冲印信息</text>
			</view>
			<view class="section-body">
				<view v-if="order.printItemCount > 1" class="info-row">
					<text class="info-label">照片数量</text>
					<text class="info-value">共 {{ order.printItemCount }} 张</text>
				</view>
				<view v-if="order.printSpec" class="info-row">
					<text class="info-label">冲印规格</text>
					<text class="info-value">{{ order.printSpec }}</text>
				</view>
				<view v-for="item in order.printItems" :key="item.id || item.repairRecordId" class="print-item-row">
					<image class="print-item-thumb" :src="item.afterImage || item.beforeImage || '/static/logo.png'"
						mode="aspectFill" />
					<view class="print-item-body">
						<text class="print-item-title">{{ item.recordTitle || '修复照片' }}</text>
						<text class="print-item-spec">{{ item.itemSpec || order.printSpec || '-' }}</text>
					</view>
				</view>
				<view v-for="item in printDetailRows" :key="item.label" class="info-row">
					<text class="info-label">{{ item.label }}</text>
					<text class="info-value">{{ item.value }}</text>
				</view>
			</view>
		</view>

		<!-- 收货信息 -->
		<view v-if="order?.type === 'print' && order.fullAddress" class="section-card">
			<view class="section-header">
				<view class="section-icon icon-address"></view>
				<text class="section-title">收货信息</text>
				<text v-if="order.canUpdateAddress" class="section-action" @click="openAddressPopup">修改地址</text>
			</view>
			<view class="section-body">
				<view class="info-row">
					<text class="info-label">收货人</text>
					<view class="info-value receiver-line">
						<text>{{ order.receiverName }} </text>
						<phone-text :phone="order.receiverPhone" />
					</view>
				</view>
				<view class="info-row">
					<text class="info-label">收货地址</text>
					<text class="info-value">{{ order.fullAddress }}</text>
				</view>
			</view>
		</view>

		<!-- 订单进度 -->
		<!-- <view v-if="order?.timeline?.length" class="section-card">
			<view class="section-header">
				<view class="section-icon icon-timeline"></view>
				<text class="section-title">订单进度</text>
			</view>
			<view class="section-body timeline-body">
				<view v-for="(item, index) in order.timeline" :key="`${item.title}-${index}`" class="timeline-item"
					:class="{ done: item.done }">
					<view class="timeline-dot"></view>
					<view class="timeline-content">
						<text class="timeline-title">{{ item.title }}</text>
						<text class="timeline-time">{{ item.time || (item.done ? '已完成' : '待完成') }}</text>
					</view>
				</view>
			</view>
		</view> -->

		<!-- 物流信息 -->
		<view v-if="order?.type === 'print' && order.logisticsNo" class="section-card">
			<view class="section-header">
				<view class="section-icon icon-logistics"></view>
				<text class="section-title">物流信息</text>
			</view>
			<view class="section-body">
				<view class="info-row">
					<text class="info-label">物流公司</text>
					<text class="info-value">{{ order.logisticsCompany || '-' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">物流单号</text>
					<view class="info-copy-wrap" @click="copyText(order.logisticsNo, '物流单号')">
						<text class="info-value copy-text">{{ order.logisticsNo }}</text>
						<text class="copy-action">复制</text>
					</view>
				</view>
			</view>
			<view class="section-footer">
				<u-button text="查看物流轨迹" shape="circle" plain color="#d5b98d" customStyle="width: 100%;"
					@click="openLogistics" />
			</view>
		</view>

		<!-- 退款/售后信息 -->
		<view v-if="order && (order.statusType === 'refunded' || order.refundApplyStatusText)" class="section-card">
			<view class="section-header">
				<view class="section-icon icon-service"></view>
				<text class="section-title">售后信息</text>
			</view>
			<view class="section-body">
				<view v-if="order.refundApplyStatusText" class="info-row">
					<text class="info-label">申请状态</text>
					<text class="info-value">{{ order.refundApplyStatusText }}</text>
				</view>
				<view v-if="order.refundApplyAdminReply" class="info-row">
					<text class="info-label">审核说明</text>
					<text class="info-value">{{ order.refundApplyAdminReply }}</text>
				</view>
				<view v-if="order.statusType === 'refunded'" class="info-row">
					<text class="info-label">退款结果</text>
					<text class="info-value">订单已退款，请留意账户变动</text>
				</view>
				<view v-if="order.refundTime" class="info-row">
					<text class="info-label">退款时间</text>
					<text class="info-value">{{ order.refundTime }}</text>
				</view>
			</view>
		</view>

		<!-- 底部操作栏 -->
		<view v-if="order && hasActionButtons" class="action-bar-wrap">
			<view class="action-bar" :class="{ 'action-bar--stacked': order.statusType === 'pending' }">
				<template v-if="order.statusType === 'pending'">
					<u-button :text="`立即支付 ${order.price}`" shape="circle" color="#d5b98d" @click="openPayPopup" />
					<u-button text="取消订单" shape="circle" plain color="#c7b49b" :loading="isCanceling"
						@click="cancelOrder" />
				</template>

				<template v-else>
					<u-button v-if="order.statusType === 'doing' && order.type === 'repair' && order.recordId"
						text="查看修复结果" shape="circle" plain color="#d5b98d" @click="openRepairResult" />
					<u-button v-if="order.statusType === 'doing' && order.type === 'print'" text="查看物流进度"
						shape="circle" plain color="#d5b98d" @click="openLogistics" />
					<u-button v-if="order.statusType === 'shipped'" text="确认收货" shape="circle" color="#d5b98d"
						:loading="isConfirming" @click="confirmReceive" />
					<u-button v-if="order.statusType === 'done' && order.type === 'repair' && order.recordId"
						text="查看修复结果" shape="circle" plain color="#d5b98d" @click="openRepairResult" />
					<u-button v-if="order.type === 'repair' && order.canReview" text="评价修复效果" shape="circle"
						plain color="#c7b49b" @click="openFeedback" />
					<u-button v-else-if="order.type === 'repair' && order.reviewed" text="已提交修复评价" shape="circle"
						plain color="#c7b49b" disabled />
					<u-button v-if="showCustomerServiceBtn" text="联系在线客服" shape="circle" plain color="#c7b49b"
						@click="openCustomer" />
					<u-button v-if="order.canApplyRefund" text="申请退款" shape="circle" plain color="#c7b49b"
						@click="openRefundPopup" />
				</template>
			</view>
		</view>

		<!-- 空状态 -->
		<view v-if="!order" class="empty-card">
			<view class="empty-icon">
				<view class="empty-icon-inner"></view>
			</view>
			<text class="empty-title">订单不存在</text>
			<text class="empty-desc">当前订单可能已失效，请返回订单列表重新查看。</text>
		</view>

		<payment-popup v-model:show="payPopupShow" :title="paymentPopupTitle" :desc="paymentPopupDesc"
			:amount="order?.price || ''" :pay-amount="currentPayAmountValue" :wallet-balance="walletBalance"
			:loading="isPaying" @confirm="confirmPay" />

		<u-popup :show="refundPopupShow" mode="bottom" round="24" @close="refundPopupShow = false">
			<view class="form-popup">
				<view class="form-popup-head">
					<text class="form-popup-title">申请退款</text>
					<view class="form-popup-close" @click="refundPopupShow = false">
						<u-icon name="close" size="18" color="#8f7f70" />
					</view>
				</view>
				<text class="form-popup-desc">请填写退款原因，提交后平台将在 1-3 个工作日内审核。</text>
				<u-textarea v-model="refundReason" placeholder="例如：重复下单、地址填写错误、暂时不需要等" maxlength="200" count
					height="180" />
				<u-button text="提交申请" shape="circle" color="#d5b98d" :loading="isRefundSubmitting"
					customStyle="margin-top: 28rpx;" @click="submitRefundApply" />
			</view>
		</u-popup>

		<u-popup :show="addressPopupShow" mode="bottom" round="24" @close="addressPopupShow = false">
			<view class="form-popup address-popup">
				<view class="form-popup-head">
					<text class="form-popup-title">修改收货地址</text>
					<view class="form-popup-close" @click="addressPopupShow = false">
						<u-icon name="close" size="18" color="#8f7f70" />
					</view>
				</view>
				<text class="form-popup-desc">冲印制作中可修改一次收货地址，发货后将无法变更。</text>
				<view class="form-item">
					<text class="form-label">收货人</text>
					<u-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" border="surround" />
				</view>
				<view class="form-item">
					<text class="form-label">联系电话</text>
					<u-input v-model="addressForm.receiverPhone" placeholder="请输入手机号" type="number" maxlength="11"
						border="surround" />
				</view>
				<view class="form-item">
					<text class="form-label">所在地区</text>
					<view class="region-trigger" @click="chooseAddressLocation">
						<view class="region-content">
							<text class="region-value" :class="{ placeholder: !addressRegionText }">{{ addressRegionText || '点击选择所在地区' }}</text>
							<text v-if="addressLocationName" class="region-name">{{ addressLocationName }}</text>
						</view>
						<text class="region-arrow">></text>
					</view>
				</view>
				<view class="form-item">
					<text class="form-label">详细地址</text>
					<u-textarea v-model="addressForm.detailAddress" placeholder="街道、门牌号等详细地址" maxlength="120" count />
				</view>
				<u-button text="保存地址" shape="circle" color="#d5b98d" :loading="isAddressSaving"
					customStyle="margin-top: 28rpx;" @click="submitAddressUpdate" />
			</view>
		</u-popup>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import PaymentPopup from '@/components/payment-popup/payment-popup.vue'
	import PhoneText from '@/components/phone-text/phone-text.vue'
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
		displayOrderNo,
		hasOrderNo
	} from '@/common/orderDisplay.js'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'

	const {
		proxy
	} = getCurrentInstance()

	const orderId = ref('')
	const order = ref(null)
	const orderFeedback = ref(null)
	const payPopupShow = ref(false)
	const isPaying = ref(false)
	const isConfirming = ref(false)
	const isCanceling = ref(false)
	const refundPopupShow = ref(false)
	const refundReason = ref('')
	const isRefundSubmitting = ref(false)
	const addressPopupShow = ref(false)
	const addressLocationName = ref('')
	const isAddressSaving = ref(false)
	const addressForm = ref({
		receiverName: '',
		receiverPhone: '',
		province: '',
		city: '',
		district: '',
		detailAddress: ''
	})
	const walletBalance = ref(null)
	const paymentPopupTitle = computed(() => order.value?.type === 'repair' ? '选择修复服务支付方式' : '选择订单支付方式')
	const paymentPopupDesc = computed(() => {
		if (order.value?.type === 'repair') {
			return '支付成功后，可继续查看修复结果并保存高清原图'
		}
		return '支付成功后，商家将按收货地址冲印实体照片并安排发货'
	})
	const currentPayAmountValue = computed(() => parsePayAmount(order.value?.price, order.value?.payAmount))
	const addressRegionText = computed(() => [addressForm.value.province, addressForm.value.city, addressForm.value.district]
		.filter(Boolean).join(' '))

	const statusTitle = computed(() => {
		if (!order.value) {
			return ''
		}
		if (order.value.statusType === 'refunded') {
			return '订单已退款'
		}
		if (order.value.statusType === 'pending') {
			return '订单待支付'
		}
		if (order.value.statusType === 'doing') {
			if (order.value.type === 'print' && order.value.statusText) {
				return order.value.statusText
			}
			return order.value.type === 'repair' ? '修复服务进行中' : '商家冲印制作中'
		}
		if (order.value.statusType === 'shipped') {
			return '照片已发货，请注意查收'
		}
		return '订单已完成'
	})

	const statusDesc = computed(() => {
		if (!order.value) {
			return ''
		}
		if (order.value.statusType === 'refunded') {
			return '退款已完成，如有疑问可联系在线客服。'
		}
		if (order.value.refundApplyStatus === 'pending') {
			return '退款申请已提交，请耐心等待平台审核。'
		}
		if (order.value.refundApplyStatus === 'rejected') {
			return order.value.refundApplyAdminReply
				? `退款申请未通过：${order.value.refundApplyAdminReply}`
				: '退款申请未通过，如有疑问可联系在线客服。'
		}
		if (order.value.statusType === 'pending') {
			return '完成支付后，系统将立即为你安排当前服务。'
		}
		if (order.value.statusType === 'doing') {
			if (order.value.type === 'print' && order.value.logisticsStatusText) {
				return `商家${order.value.logisticsStatusText}，完成后将安排快递发货。`
			}
			return order.value.type === 'repair' ? 'AI 正在处理你的照片，请稍后查看结果。' : '商家正在冲印你的照片，完成后将安排快递发货。'
		}
		if (order.value.statusType === 'shipped') {
			return `包裹已由 ${order.value.logisticsCompany || '快递公司'} 发出，单号 ${order.value.logisticsNo || '-'}，收到后请确认收货。`
		}
		return order.value.type === 'print' ? '冲印订单已完成，感谢你的信任。' : '订单已完成，可随时回看本次服务记录。'
	})

	const hasPhotoPreview = computed(() => {
		if (!order.value) {
			return false
		}
		return !!(order.value.beforeImage || order.value.afterImage)
	})

	const showCustomerServiceBtn = computed(() => {
		if (!order.value) {
			return false
		}
		if (order.value.statusType === 'refunded') {
			return true
		}
		if (order.value.statusType === 'shipped') {
			return true
		}
		return order.value.statusType === 'doing' && order.value.type === 'print'
	})

	const hasActionButtons = computed(() => {
		if (!order.value) {
			return false
		}
		if (order.value.statusType === 'pending') {
			return true
		}
		if (order.value.statusType === 'doing') {
			return (order.value.type === 'repair' && !!order.value.recordId)
				|| order.value.type === 'print'
				|| order.value.canApplyRefund
		}
		if (order.value.statusType === 'shipped') {
			return true
		}
		if (order.value.statusType === 'done') {
			return (order.value.type === 'repair' && !!order.value.recordId)
				|| order.value.canApplyRefund
				|| (order.value.type === 'repair' && (order.value.canReview || order.value.reviewed))
		}
		if (order.value.statusType === 'refunded') {
			return true
		}
		return !!(order.value.canApplyRefund
			|| (order.value.type === 'repair' && (order.value.canReview || order.value.reviewed)))
	})

	const printDetailRows = computed(() => {
		if (!order.value?.remark) {
			return []
		}
		const rows = []
		const remark = order.value.remark
		if (remark.includes('含数字保存')) {
			rows.push({
				label: '数字保存',
				value: '冲印支付成功后赠送高清数字保存'
			})
		}
		const addonMatch = remark.match(/addons:([^|]+)/)
		if (addonMatch?.[1]) {
			rows.push({
				label: '增值选项',
				value: `已选 ${addonMatch[1].split(',').filter(Boolean).length} 项`
			})
		}
		return rows
	})

	const resolveImageUrl = url => {
		if (!url) {
			return '/static/logo.png'
		}
		if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/static/')) {
			return url
		}
		if (url.startsWith('/')) {
			return `${config.APIHOST}${url}`
		}
		return url
	}

	const previewImage = url => {
		// const current = resolveImageUrl(url)
		// const urls = [order.value?.beforeImage, order.value?.afterImage]
		// 	.map(item => resolveImageUrl(item))
		// 	.filter(Boolean)
		// uni.previewImage({
		// 	current,
		// 	urls: urls.length ? urls : [current]
		// })
	}

	const mapOrderDetail = item => ({
		id: item.id,
		orderNo: item.orderNo,
		type: item.orderType,
		typeText: item.orderTypeText,
		name: item.title,
		time: item.createTime,
		payTime: item.payTime,
		price: item.price || `¥${item.payAmount}`,
		payAmount: Number(item.payAmount || 0),
		status: item.statusText,
		statusType: item.statusType,
		recordId: item.recordId,
		recordTitle: item.recordTitle,
		beforeImage: item.beforeImage,
		afterImage: item.afterImage,
		receiverName: item.receiverName,
		receiverPhone: item.receiverPhone,
		province: item.province,
		city: item.city,
		district: item.district,
		detailAddress: item.detailAddress,
		fullAddress: item.fullAddress,
		printSpec: item.printSpec,
		printItems: item.printItems || [],
		printItemCount: Number(item.printItemCount || (item.printItems?.length || 0)),
		remark: item.remark,
		logisticsCompany: item.logisticsCompany,
		logisticsNo: item.logisticsNo,
		logisticsStatusText: item.logisticsStatusText,
		canConfirmReceive: item.canConfirmReceive,
		canApplyRefund: !!item.canApplyRefund,
		canUpdateAddress: !!item.canUpdateAddress,
		refundApplyStatus: item.refundApplyStatus,
		refundApplyStatusText: item.refundApplyStatusText,
		refundApplyAdminReply: item.refundApplyAdminReply,
		refundTime: item.refundTime,
		serviceTitle: item.serviceTitle,
		vipPlanName: item.vipPlanName,
		timeline: item.timeline || [],
		reviewed: !!item.reviewed,
		canReview: !!item.canReview
	})

	const copyText = (value, label) => {
		if (!value) {
			uni.showToast({
				title: `${label}暂无数据`,
				icon: 'none'
			})
			return
		}
		uni.setClipboardData({
			data: `${value}`,
			success: () => {
				uni.showToast({
					title: `${label}已复制`,
					icon: 'none'
				})
			}
		})
	}

	const refreshOrder = async () => {
		if (!orderId.value) {
			order.value = null
			return
		}
		try {
			const res = await proxy.$http.postJson('/app/photo/order/info', {
				id: Number(orderId.value)
			})
			if (res.code === 0 && res.data) {
				order.value = mapOrderDetail(res.data)
				orderFeedback.value = res.data.reviewed ? {
					id: 'reviewed'
				} : null
				return
			}
			order.value = null
		} catch (error) {
			console.error('refreshOrder failed', error)
			order.value = null
		}
	}

	const loadWalletBalanceInfo = async () => {
		walletBalance.value = await loadWalletBalance(proxy.$http)
	}

	const openPayPopup = async () => {
		await loadWalletBalanceInfo()
		payPopupShow.value = true
	}

	const confirmPay = async payType => {
		if (isPaying.value || !order.value?.id) {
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
				orderId: order.value.id,
				payChannel: payType
			})
			if (payRes?.redirected) {
				return
			}
			const payLabelMap = getPayLabelMap()
			payPopupShow.value = false
			await refreshOrder()
			uni.showToast({
				title: `${payLabelMap[payType] || '支付'}成功，${order.value?.typeText || '订单'}已进入处理中`,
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

	const openRepairResult = () => {
		if (!order.value?.recordId) {
			return
		}
		uni.navigateTo({
			url: `/package/repair/result?id=${order.value.recordId}`
		})
	}

	const openLogistics = () => {
		if (!order.value?.id) {
			return
		}
		uni.navigateTo({
			url: `/package/user/logistics?orderId=${order.value.id}`
		})
	}

	const openCustomer = () => {
		uni.navigateTo({
			url: '/package/service/customer'
		})
	}

	const confirmReceive = async () => {
		if (isConfirming.value || !order.value?.id) {
			return
		}
		isConfirming.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/order/confirmReceive', {
				id: order.value.id
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '确认收货失败')
			}
			await refreshOrder()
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
			isConfirming.value = false
		}
	}

	const openFeedback = () => {
		if (!order.value?.id) {
			return
		}
		if (order.value.reviewed || orderFeedback.value?.id) {
			uni.showToast({
				title: '该修复已提交评价',
				icon: 'none'
			})
			return
		}
		const serviceTitle = order.value.serviceTitle || order.value.name || '照片修复服务'
		uni.navigateTo({
			url: `/package/service/feedback?source=repair-review&orderId=${order.value.id}&recordId=${order.value.recordId || ''}&serviceTitle=${encodeURIComponent(serviceTitle)}`
		})
	}

	const cancelOrder = async () => {
		if (isCanceling.value || !order.value?.id) {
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
		isCanceling.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/order/cancel', {
				id: order.value.id
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '取消订单失败')
			}
			await refreshOrder()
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
			isCanceling.value = false
		}
	}

	const openRefundPopup = () => {
		refundReason.value = ''
		refundPopupShow.value = true
	}

	const submitRefundApply = async () => {
		if (isRefundSubmitting.value || !order.value?.id) {
			return
		}
		const reason = (refundReason.value || '').trim()
		if (!reason) {
			uni.showToast({
				title: '请填写退款原因',
				icon: 'none'
			})
			return
		}
		isRefundSubmitting.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/order/refundApply', {
				orderId: order.value.id,
				reason
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '提交退款申请失败')
			}
			refundPopupShow.value = false
			await refreshOrder()
			uni.showToast({
				title: '退款申请已提交',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '提交退款申请失败',
				icon: 'none'
			})
		} finally {
			isRefundSubmitting.value = false
		}
	}

	const parseRegionFromAddress = address => {
		const normalized = (address || '').replace(/\s+/g, '')
		if (!normalized) {
			return {
				province: '',
				city: '',
				district: '',
				detail: ''
			}
		}
		const directCityMatch = normalized.match(/^(北京市|上海市|天津市|重庆市)/)
		if (directCityMatch) {
			const province = directCityMatch[1]
			const rest = normalized.slice(province.length)
			const districtMatch = rest.match(/^(.*?(区|县|市))/)
			return {
				province,
				city: province,
				district: districtMatch ? districtMatch[1] : '',
				detail: districtMatch ? rest.slice(districtMatch[1].length) : rest
			}
		}
		const provinceMatch = normalized.match(/^(.*?(省|自治区|特别行政区|行政区))/)
		const province = provinceMatch ? provinceMatch[1] : ''
		const provinceRest = province ? normalized.slice(province.length) : normalized
		const cityMatch = provinceRest.match(/^(.*?(市|自治州|地区|盟))/)
		const city = cityMatch ? cityMatch[1] : ''
		const cityRest = city ? provinceRest.slice(city.length) : provinceRest
		const districtMatch = cityRest.match(/^(.*?(区|县|旗|市))/)
		const district = districtMatch ? districtMatch[1] : ''
		const detail = district ? cityRest.slice(district.length) : cityRest
		return {
			province,
			city,
			district,
			detail
		}
	}

	const chooseAddressLocation = () => {
		uni.chooseLocation({
			success: res => {
				const parsed = parseRegionFromAddress(res.address || '')
				addressForm.value.province = parsed.province
				addressForm.value.city = parsed.city
				addressForm.value.district = parsed.district
				addressLocationName.value = res.name || ''
				if (!addressForm.value.detailAddress) {
					const locationDetail = [res.name, parsed.detail || res.address].filter(Boolean).join(' ')
					addressForm.value.detailAddress = locationDetail.trim()
				}
			},
			fail: error => {
				if (error?.errMsg?.includes('cancel')) {
					return
				}
				uni.showToast({
					title: '选择地区失败，请重试',
					icon: 'none'
				})
			}
		})
	}

	const openAddressPopup = () => {
		if (!order.value) {
			return
		}
		addressForm.value = {
			receiverName: order.value.receiverName || '',
			receiverPhone: order.value.receiverPhone || '',
			province: order.value.province || '',
			city: order.value.city || '',
			district: order.value.district || '',
			detailAddress: order.value.detailAddress || ''
		}
		addressLocationName.value = ''
		addressPopupShow.value = true
	}

	const submitAddressUpdate = async () => {
		if (isAddressSaving.value || !order.value?.id) {
			return
		}
		const form = addressForm.value
		if (!form.receiverName?.trim() || !form.receiverPhone?.trim() || !form.province?.trim() ||
			!form.city?.trim() || !form.district?.trim() || !form.detailAddress?.trim()) {
			uni.showToast({
				title: '请完整填写收货地址',
				icon: 'none'
			})
			return
		}
		isAddressSaving.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/order/updateAddress', {
				orderId: order.value.id,
				receiverName: form.receiverName.trim(),
				receiverPhone: form.receiverPhone.trim(),
				province: form.province.trim(),
				city: form.city.trim(),
				district: form.district.trim(),
				detailAddress: form.detailAddress.trim()
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '修改地址失败')
			}
			addressPopupShow.value = false
			await refreshOrder()
			uni.showToast({
				title: '收货地址已更新',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '修改地址失败',
				icon: 'none'
			})
		} finally {
			isAddressSaving.value = false
		}
	}

	onLoad(option => {
		orderId.value = option.id || ''
		refreshOrder()
	})

	onShow(() => {
		refreshOrder()
		loadWalletBalanceInfo()
	})
</script>

<style lang="scss" scoped>
	// ==================== 基础变量 ====================
	$primary: #d5b98d;
	$primary-light: #e8dcc4;
	$primary-dark: #b89a6e;
	$bg: #f7f4ef;
	$white: #ffffff;
	$text-main: #2c2c2c;
	$text-sub: #8a8a8a;
	$text-light: #b0b0b0;
	$border: #ede8df;
	$success: #7eb89a;
	$warning: #e8b87d;
	$danger: #d4847a;

	// ==================== 页面容器 ====================
	.order-detail-page {
		min-height: 100vh;
		background: $bg;
		padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
		padding-bottom: calc(140rpx + constant(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	// ==================== 顶部状态横幅 ====================
	.status-banner {
		position: relative;
		padding: 48rpx 32rpx 80rpx;
		background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
		overflow: hidden;

		&::before {
			content: '';
			position: absolute;
			top: -40rpx;
			right: -40rpx;
			width: 200rpx;
			height: 200rpx;
			border-radius: 50%;
			background: rgba(255, 255, 255, 0.08);
		}

		&::after {
			content: '';
			position: absolute;
			bottom: -60rpx;
			left: 10%;
			width: 120rpx;
			height: 120rpx;
			border-radius: 50%;
			background: rgba(255, 255, 255, 0.05);
		}
	}

	.status-content {
		position: relative;
		z-index: 1;
		display: flex;
		align-items: flex-start;
		gap: 24rpx;
	}

	.status-icon-wrap {
		flex-shrink: 0;
	}

	.status-icon {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.2);
		position: relative;

		&::after {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -50%);
			width: 32rpx;
			height: 32rpx;
			border-radius: 50%;
			background: $white;
		}

		&.pending::after {
			background: $warning;
		}

		&.doing::after {
			background: $primary-light;
		}

		&.shipped::after {
			background: $success;
		}

		&.done::after {
			background: $white;
		}
	}

	.status-text-wrap {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.status-title {
		font-size: 36rpx;
		font-weight: 600;
		color: $white;
		line-height: 1.3;
	}

	.status-desc {
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.75);
		line-height: 1.5;
	}

	// ==================== 订单卡片 ====================
	.detail-header {
		margin-top: -48rpx;
		padding: 0 32rpx;
		position: relative;
		z-index: 2;
	}

	.detail-card {
		background: $white;
		border-radius: 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.04);
		overflow: hidden;
		position: relative;
	}

	.card-tag {
		position: absolute;
		top: 0;
		right: 0;
		padding: 8rpx 20rpx;
		font-size: 22rpx;
		font-weight: 500;
		color: $white;
		background: $primary;
		border-bottom-left-radius: 20rpx;

		&.repair {
			background: #9ab8c7;
		}

		&.print {
			background: #c7a89a;
		}

		&.vip {
			background: #b89a6e;
		}
	}

	.card-content {
		padding: 32rpx;
	}

	.detail-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 28rpx;
		padding-bottom: 24rpx;
		border-bottom: 1rpx solid $border;
	}

	.detail-name {
		font-size: 32rpx;
		font-weight: 600;
		color: $text-main;
		line-height: 1.4;
		flex: 1;
		margin-right: 20rpx;
	}

	.detail-status {
		font-size: 24rpx;
		font-weight: 500;
		padding: 6rpx 16rpx;
		border-radius: 8rpx;
		flex-shrink: 0;

		&.pending {
			color: $warning;
			background: rgba(232, 184, 125, 0.12);
		}

		&.doing {
			color: $primary;
			background: rgba(213, 185, 141, 0.12);
		}

		&.shipped {
			color: $success;
			background: rgba(126, 184, 154, 0.12);
		}

		&.done {
			color: $text-sub;
			background: rgba(138, 138, 138, 0.08);
		}
	}

	// ==================== 信息列表 ====================
	.info-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.info-row {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		gap: 24rpx;
	}

	.info-label {
		font-size: 26rpx;
		color: $text-sub;
		flex-shrink: 0;
		line-height: 1.5;
	}

	.info-value {
		font-size: 26rpx;
		color: $text-main;
		text-align: right;
		line-height: 1.5;
		word-break: break-all;
		flex: 1;

		&.price {
			font-size: 30rpx;
			font-weight: 600;
			color: $primary-dark;
		}
	}

	.receiver-line {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		flex-wrap: wrap;
		gap: 8rpx;
	}

	.print-item-row {
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding: 12rpx 0;
		border-bottom: 1rpx solid $border;
	}

	.print-item-row:last-child {
		border-bottom: none;
	}

	.print-item-thumb {
		width: 96rpx;
		height: 96rpx;
		border-radius: 12rpx;
		flex-shrink: 0;
		background: #f0ede8;
	}

	.print-item-body {
		flex: 1;
		min-width: 0;
	}

	.print-item-title {
		display: block;
		font-size: 26rpx;
		color: $text-main;
	}

	.print-item-spec {
		display: block;
		margin-top: 6rpx;
		font-size: 22rpx;
		color: $text-sub;
	}

	.info-copy-wrap {
		display: flex;
		align-items: center;
		gap: 12rpx;
		flex: 1;
		justify-content: flex-end;
	}

	.copy-text {
		color: $text-main;
	}

	.copy-action {
		font-size: 22rpx;
		color: $primary;
		padding: 4rpx 14rpx;
		border: 1rpx solid $primary-light;
		border-radius: 8rpx;
		flex-shrink: 0;
	}

	// ==================== 通用区块卡片 ====================
	.section-card {
		margin: 24rpx 32rpx 0;
		background: $white;
		border-radius: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		overflow: hidden;
	}

	.section-header {
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding: 28rpx 32rpx;
		border-bottom: 1rpx solid $border;
	}

	.section-action {
		margin-left: auto;
		font-size: 24rpx;
		color: $primary-dark;
	}

	.section-icon {
		width: 40rpx;
		height: 40rpx;
		border-radius: 10rpx;
		position: relative;
		flex-shrink: 0;

		&.icon-address {
			background: rgba(213, 185, 141, 0.15);

			&::after {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -60%);
				width: 14rpx;
				height: 14rpx;
				border-radius: 50%;
				background: $primary;
				box-shadow: 0 6rpx 0 -2rpx $primary;
			}
		}

		&.icon-logistics {
			background: rgba(126, 184, 154, 0.15);

			&::after {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				width: 18rpx;
				height: 12rpx;
				border: 2rpx solid $success;
				border-radius: 2rpx;
			}
		}

		&.icon-photo {
			background: rgba(213, 185, 141, 0.15);

			&::after {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				width: 18rpx;
				height: 14rpx;
				border: 2rpx solid $primary;
				border-radius: 4rpx;
			}
		}

		&.icon-service,
		&.icon-print,
		&.icon-timeline {
			background: rgba(213, 185, 141, 0.15);

			&::after {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				width: 16rpx;
				height: 16rpx;
				border-radius: 4rpx;
				background: $primary;
			}
		}
	}

	.section-title {
		font-size: 28rpx;
		font-weight: 600;
		color: $text-main;
	}

	.section-body {
		padding: 24rpx 32rpx;
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.section-footer {
		padding: 0 32rpx 28rpx;
	}

	.photo-body {
		gap: 24rpx;
	}

	.photo-meta {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.photo-title {
		font-size: 30rpx;
		font-weight: 600;
		color: $text-main;
		line-height: 1.4;
	}

	.photo-subtitle {
		font-size: 24rpx;
		color: $text-sub;
	}

	.photo-compare {
		display: grid;
		grid-template-columns: 1fr 1fr;
		gap: 20rpx;
	}

	.photo-item {
		position: relative;
		border-radius: 16rpx;
		overflow: hidden;
		background: #f5f1ea;
	}

	.photo-tag {
		position: absolute;
		left: 12rpx;
		top: 12rpx;
		padding: 4rpx 12rpx;
		border-radius: 999rpx;
		background: rgba(0, 0, 0, 0.45);
		color: $white;
		font-size: 20rpx;
	}

	.photo-tag-after {
		background: rgba(213, 185, 141, 0.92);
		color: #4a3b2d;
	}

	.photo-hint {
		font-size: 22rpx;
		color: $text-light;
		line-height: 1.5;
	}

	.timeline-body {
		gap: 0;
		padding-top: 8rpx;
		padding-bottom: 8rpx;
	}

	.timeline-item {
		display: flex;
		gap: 20rpx;
		padding-bottom: 28rpx;
		position: relative;

		&:not(:last-child)::after {
			content: '';
			position: absolute;
			left: 11rpx;
			top: 28rpx;
			bottom: 0;
			width: 2rpx;
			background: $border;
		}

		&.done .timeline-dot {
			background: $primary;
			box-shadow: 0 0 0 6rpx rgba(213, 185, 141, 0.18);
		}

		&.done .timeline-title {
			color: $text-main;
		}
	}

	.timeline-dot {
		width: 24rpx;
		height: 24rpx;
		border-radius: 50%;
		background: $border;
		margin-top: 6rpx;
		flex-shrink: 0;
	}

	.timeline-content {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}

	.timeline-title {
		font-size: 28rpx;
		color: $text-sub;
		font-weight: 500;
	}

	.timeline-time {
		font-size: 22rpx;
		color: $text-light;
	}

	// ==================== 底部操作栏 ====================
	.action-bar-wrap {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 30;
		padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
		padding: 16rpx 24rpx calc(16rpx + constant(safe-area-inset-bottom));
		background: linear-gradient(180deg, rgba(247, 244, 239, 0) 0%, rgba(247, 244, 239, 0.94) 24%, rgba(247, 244, 239, 1) 100%);
		box-sizing: border-box;
	}

	.action-bar {
		display: flex;
		flex-direction: row;
		flex-wrap: wrap;
		align-items: stretch;
		justify-content: flex-end;
		gap: 12rpx;
		padding: 16rpx 20rpx;
		border-radius: 24rpx;
		background: rgba(255, 255, 255, 0.96);
		box-shadow: 0 10rpx 28rpx rgba(0, 0, 0, 0.06);
	}

	.action-bar--stacked {
		flex-direction: row;
		flex-wrap: wrap;
		justify-content: flex-end;
		gap: 12rpx;
	}

	.action-bar :deep(.u-button) {
		flex: 0 1 auto;
		min-width: 180rpx;
		max-width: 100%;
		width: auto !important;
		margin: 0 !important;
		height: 72rpx !important;
		font-size: 24rpx !important;
		padding: 0 22rpx !important;
	}

	.action-bar--stacked :deep(.u-button) {
		flex: 0 1 auto;
		width: auto !important;
		height: 72rpx !important;
		font-size: 24rpx !important;
		padding: 0 22rpx !important;
	}

	.form-popup {
		padding: 32rpx 32rpx calc(32rpx + env(safe-area-inset-bottom));
		background: $white;
		box-sizing: border-box;
	}

	.form-popup-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 16rpx;
	}

	.form-popup-title {
		font-size: 32rpx;
		font-weight: 600;
		color: $text-main;
	}

	.form-popup-close {
		width: 56rpx;
		height: 56rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.form-popup-desc {
		display: block;
		margin-bottom: 24rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: $text-sub;
	}

	.form-item {
		margin-bottom: 24rpx;
	}

	.form-label {
		display: block;
		margin-bottom: 12rpx;
		font-size: 26rpx;
		color: $text-main;
	}

	.region-trigger {
		display: flex;
		align-items: center;
		justify-content: space-between;
		min-height: 76rpx;
		padding: 0 24rpx;
		border: 1rpx solid #dcdfe6;
		border-radius: 8rpx;
		box-sizing: border-box;
	}

	.region-content {
		flex: 1;
		min-width: 0;
	}

	.region-value {
		display: block;
		font-size: 28rpx;
		color: $text-main;

		&.placeholder {
			color: $text-light;
		}
	}

	.region-name {
		display: block;
		margin-top: 6rpx;
		font-size: 22rpx;
		color: $text-sub;
	}

	.region-arrow {
		margin-left: 16rpx;
		font-size: 24rpx;
		color: $text-light;
	}

	// ==================== 空状态 ====================
	.empty-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 160rpx 60rpx;
		min-height: 60vh;
	}

	.empty-icon {
		width: 160rpx;
		height: 160rpx;
		border-radius: 50%;
		background: rgba(213, 185, 141, 0.1);
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 40rpx;
	}

	.empty-icon-inner {
		width: 60rpx;
		height: 60rpx;
		border: 4rpx solid $primary-light;
		border-radius: 50%;
		position: relative;

		&::after {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -50%);
			width: 4rpx;
			height: 24rpx;
			background: $primary-light;
		}

		&::before {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -50%) rotate(90deg);
			width: 4rpx;
			height: 24rpx;
			background: $primary-light;
		}
	}

	.empty-title {
		font-size: 32rpx;
		font-weight: 600;
		color: $text-main;
		margin-bottom: 12rpx;
	}

	.empty-desc {
		font-size: 26rpx;
		color: $text-sub;
		text-align: center;
		line-height: 1.6;
	}
</style>
