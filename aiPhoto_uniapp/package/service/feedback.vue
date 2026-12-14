<template>
	<view class="feedback-page">
		<view v-if="!isReviewMode" class="tab-row">
			<view class="tab-item" :class="{ active: activeTab === 'submit' }" @click="activeTab = 'submit'">提交反馈</view>
			<view class="tab-item" :class="{ active: activeTab === 'history' }" @click="switchHistoryTab">反馈历史</view>
		</view>

		<template v-if="isReviewMode || activeTab === 'submit'">
			<view class="hero-card">
				<text class="hero-title">{{ pageTitle }}</text>
				<text class="hero-desc">{{ heroDesc }}</text>
			</view>

			<view v-if="contextTips.length" class="context-card">
				<text class="context-title">{{ contextTitle }}</text>
				<text v-for="item in contextTips" :key="item" class="context-line">{{ item }}</text>
			</view>

			<view class="panel-card">
				<template v-if="isReviewMode">
					<text class="section-title">满意度</text>
					<view class="review-levels">
						<view v-for="item in reviewLevels" :key="item.value" class="review-level-item"
							:class="{ active: form.reviewLevel === item.value }" @click="form.reviewLevel = item.value">
							<text class="review-level-label">{{ item.label }}</text>
							<text class="review-level-desc">{{ item.desc }}</text>
						</view>
					</view>
				</template>

				<text v-if="!isReviewMode" class="section-title">反馈类型</text>
				<view v-if="!isReviewMode" class="type-picker" @click="typePopupShow = true">
					<view>
						<text class="type-picker-label">当前选择</text>
						<text class="type-picker-value">{{ form.type }}</text>
					</view>
					<u-icon name="arrow-right" color="#c3b29f" size="16" />
				</view>

				<text class="section-title">{{ contentLabel }}</text>
				<u--textarea v-model="form.content" :placeholder="contentPlaceholder" count maxlength="300" height="180" />

				<template v-if="!isReviewMode">
					<text class="section-title">联系方式</text>
					<u-input v-model="form.contact" placeholder="可填写手机号或微信，便于后续联系" border="surround" />
				</template>

				<view class="tips-box">
					<text class="tips-text">{{ tips[0] }}</text>
					<text class="tips-text">{{ tips[1] }}</text>
				</view>
			</view>

			<u-button :text="submitText" shape="circle" color="#d3ab72" :loading="submitting" @click="submitFeedback" />
		</template>

		<view v-else class="history-panel" :class="{ 'is-empty': !historyList.length }">
			<view v-if="!historyList.length" class="empty-state">
				<view v-if="historyLoading" class="empty-loading">加载中...</view>
				<template v-else>
					<view class="empty-icon">
						<view class="empty-icon-top"></view>
						<view class="empty-icon-inner"></view>
						<view class="empty-icon-dot"></view>
					</view>
					<text class="empty-title">暂无反馈记录</text>
				</template>
			</view>
			<template v-else>
				<view v-for="item in historyList" :key="item.id" class="history-card">
					<view class="history-head">
						<text class="history-status">{{ formatHistoryStatus(item.status) }}</text>
						<text class="history-time">{{ item.createTime || '' }}</text>
					</view>
					<text class="history-content">{{ item.content }}</text>
					<view v-if="item.reply" class="history-reply">
						<text class="history-reply-label">官方回复</text>
						<text class="history-reply-text">{{ item.reply }}</text>
					</view>
				</view>
			</template>
			<view v-if="historyList.length" class="list-footer">
				<text class="footer-text">{{ hasMoreHistory ? '上拉加载更多' : '没有更多了' }}</text>
			</view>
		</view>

		<u-popup v-if="isReviewMode || activeTab === 'submit'" :show="typePopupShow" mode="bottom" round="18"
			@close="typePopupShow = false">
			<view class="type-popup">
				<view class="type-popup-head">
					<text class="type-popup-title">选择反馈类型</text>
					<text class="type-popup-close" @click="typePopupShow = false">取消</text>
				</view>
				<view v-for="item in feedbackTypes" :key="item" class="type-popup-item" @click="selectType(item)">
					<text class="type-popup-item-text" :class="{ active: form.type === item }">{{ item }}</text>
					<u-icon v-if="form.type === item" name="checkmark" color="#d3ab72" size="18" />
				</view>
				<u-safe-bottom />
			</view>
		</u-popup>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		reactive,
		ref
	} from 'vue'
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

	const {
		proxy
	} = getCurrentInstance()

	const feedbackTypes = ['功能建议', '使用问题', '修复效果', '支付订单', '其他']
	const reviewLevels = [{
		value: 'satisfied',
		label: '满意',
		desc: '修复效果符合预期'
	}, {
		value: 'okay',
		label: '一般',
		desc: '整体可用，还有提升空间'
	}, {
		value: 'unsatisfied',
		label: '不满意',
		desc: '修复结果和预期差距较大'
	}]
	const submitting = ref(false)
	const typePopupShow = ref(false)
	const activeTab = ref('submit')
	const historyLoading = ref(false)
	const historyLoadingMore = ref(false)
	const historyList = ref([])
	const historyPage = ref(1)
	const historyTotal = ref(0)
	const orderId = ref('')
	const recordId = ref('')
	const serviceTitle = ref('')
	const source = ref('general')
	const form = reactive({
		type: feedbackTypes[0],
		content: '',
		contact: '',
		reviewLevel: reviewLevels[0].value
	})
	const isReviewMode = computed(() => source.value === 'repair-review')
	const hasMoreHistory = computed(() => historyList.value.length < historyTotal.value)
	const pageTitle = computed(() => isReviewMode.value ? '评价本次修复效果' : '告诉我们你的想法')
	const heroDesc = computed(() => isReviewMode.value ? '你的评价会展示在真实修复案例中，帮助更多用户了解照片修复效果。' :
		'欢迎反馈使用体验、问题现象或功能建议，我们会持续优化老照片修复体验。')
	const contextTitle = computed(() => isReviewMode.value ? '本次评价将关联到' : '本次反馈将关联到')
	const contentLabel = computed(() => isReviewMode.value ? '修复评价' : '问题描述')
	const contentPlaceholder = computed(() => isReviewMode.value ? '例如：人物面部细节修得很自然，破损边缘处理也比较干净，整体效果满意。' :
		'请描述你遇到的问题、期望的功能或建议，方便我们更快处理')
	const submitText = computed(() => isReviewMode.value ? '提交评价' : '提交反馈')
	const tips = computed(() => isReviewMode.value ? ['- 可以重点描述清晰度、破损修复、上色自然度等效果', '- 评价提交后需后台审核通过并推荐，才会展示在首页案例'] : [
		'- 建议尽量描述出现问题的页面和操作步骤', '- 我们会尽快处理你的反馈并持续优化体验'
	])
	const contextTips = computed(() => {
		const tips = []
		if (serviceTitle.value) {
			tips.push(`服务类型：${serviceTitle.value}`)
		}
		if (orderId.value) {
			tips.push(`关联订单：${orderId.value}`)
		}
		return tips
	})

	const selectType = type => {
		form.type = type
		typePopupShow.value = false
	}

	const formatHistoryStatus = status => {
		const map = {
			pending: '待处理',
			processing: '处理中',
			resolved: '已处理'
		}
		return map[status] || status || '待处理'
	}

	const loadHistory = async (reset = false) => {
		if (historyLoading.value || historyLoadingMore.value) {
			return
		}
		if (!reset && !hasMoreHistory.value) {
			return
		}
		if (reset) {
			historyPage.value = 1
			historyList.value = []
			historyLoading.value = true
			showListLoading()
		} else {
			historyLoadingMore.value = true
		}
		const currentPage = historyPage.value
		try {
			const res = await proxy.$http.postJson('/app/photo/feedback/page', {
				page: currentPage,
				limit: LIST_PAGE_SIZE
			})
			if (res.code === 0 && res.data) {
				const list = res.data.records || []
				historyTotal.value = Number(res.data.total || 0)
				historyList.value = mergePageRecords(historyList.value, list, reset)
				if (list.length >= LIST_PAGE_SIZE && historyList.value.length < historyTotal.value) {
					historyPage.value = currentPage + 1
				}
			} else if (reset) {
				historyList.value = []
				historyTotal.value = 0
			}
		} catch (error) {
			if (reset) {
				historyList.value = []
				historyTotal.value = 0
			}
		} finally {
			historyLoading.value = false
			historyLoadingMore.value = false
			if (reset) {
				hideListLoading()
			}
		}
	}

	const switchHistoryTab = () => {
		activeTab.value = 'history'
		loadHistory(true)
	}

	const resetForm = () => {
		form.type = feedbackTypes[0]
		form.content = ''
		form.contact = ''
		form.reviewLevel = reviewLevels[0].value
	}

	const submitFeedback = async () => {
		if (!form.content.trim()) {
			uni.showToast({
				title: isReviewMode.value ? '请先填写评价内容' : '请先填写反馈内容',
				icon: 'none'
			})
			return
		}
		submitting.value = true
		try {
			if (isReviewMode.value) {
				const res = await proxy.$http.postJson('/app/photo/review/submit', {
					orderId: orderId.value ? Number(orderId.value) : undefined,
					repairRecordId: recordId.value ? Number(recordId.value) : undefined,
					reviewLevel: form.reviewLevel,
					content: form.content.trim()
				})
				if (res.code !== 0) {
					throw new Error(res.msg || '提交失败')
				}
			} else {
				const res = await proxy.$http.postJson('/app/photo/feedback/submit', {
					feedbackType: form.type,
					content: form.content.trim(),
					contact: form.contact.trim()
				})
				if (res.code !== 0) {
					throw new Error(res.msg || '提交失败')
				}
			}
			resetForm()
			uni.showToast({
				title: isReviewMode.value ? '评价已提交，感谢你的分享' : '反馈已提交，感谢你的建议',
				icon: 'none'
			})
			if (isReviewMode.value) {
				setTimeout(() => {
					uni.navigateBack()
				}, 350)
			}
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '提交失败',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	onLoad(option => {
		orderId.value = option.orderId || ''
		recordId.value = option.recordId || ''
		serviceTitle.value = option.serviceTitle ? decodeURIComponent(option.serviceTitle) : ''
		source.value = option.source || 'general'
		if (option.tab === 'history') {
			activeTab.value = 'history'
			loadHistory(true)
		}
		if (isReviewMode.value) {
			form.type = '修复效果'
			uni.setNavigationBarTitle({
				title:'评价'
			})
		}
	})

	onShow(() => {
		if (!isReviewMode.value && activeTab.value === 'history') {
			loadHistory(true)
		}
	})

	onPullDownRefresh(async () => {
		if (!isReviewMode.value && activeTab.value === 'history') {
			await loadHistory(true)
		}
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		if (!isReviewMode.value && activeTab.value === 'history') {
			loadHistory(false)
		}
	})
</script>

<style lang="scss" scoped>
	.feedback-page {
		min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
	}

	.tab-row {
		display: flex;
		gap: 16rpx;
		margin-bottom: 24rpx;
	}

	.tab-item {
		flex: 1;
		height: 72rpx;
		line-height: 72rpx;
		text-align: center;
		border-radius: 999rpx;
		background: #fff;
		color: #9e9080;
		font-size: 28rpx;
	}

	.tab-item.active {
		background: #d3ab72;
		color: #fff;
		font-weight: 700;
	}

	.history-panel {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}

	.history-panel.is-empty {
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

	.history-card {
		padding: 24rpx;
		border-radius: 20rpx;
		background: #fff;
	}

	.history-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 12rpx;
	}

	.history-status {
		font-size: 24rpx;
		color: #c09357;
		font-weight: 600;
	}

	.history-time {
		font-size: 22rpx;
		color: #b0a495;
	}

	.history-content {
		font-size: 28rpx;
		line-height: 1.7;
		color: #5b4739;
	}

	.history-reply {
		margin-top: 16rpx;
		padding: 16rpx;
		border-radius: 12rpx;
		background: #faf2e5;
	}

	.history-reply-label {
		display: block;
		font-size: 22rpx;
		color: #c09357;
		margin-bottom: 8rpx;
	}

	.history-reply-text {
		font-size: 26rpx;
		line-height: 1.6;
		color: #6a5647;
	}

	.list-footer {
		padding: 24rpx 0 8rpx;
		text-align: center;
	}

	.footer-text {
		font-size: 24rpx;
		color: #c4b8a8;
	}


	.hero-card,
	.context-card,
	.panel-card {
		background: #ffffff;
		border-radius: 28rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.hero-card {
		padding: 32rpx 30rpx;
		background: linear-gradient(135deg, #f6ead8 0%, #f8f3ea 100%);
	}

	.hero-title,
	.hero-desc,
	.context-title,
	.context-line,
	.review-level-label,
	.review-level-desc,
	.section-title,
	.tips-text {
		display: block;
	}

	.hero-title {
		font-size: 38rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.hero-desc {
		margin-top: 14rpx;
		font-size: 25rpx;
		line-height: 1.8;
		color: #918273;
	}

	.context-card {
		padding: 24rpx 26rpx;
		margin-top: 22rpx;
		background: #fffaf2;
		border: 2rpx solid #efe1c8;
	}

	.context-title {
		font-size: 24rpx;
		font-weight: 600;
		color: #8e7759;
	}

	.context-line {
		margin-top: 12rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: #7d6d5d;
	}

	.panel-card {
		padding: 28rpx;
		margin: 24rpx 0 30rpx;
	}

	.section-title {
		margin-bottom: 18rpx;
		font-size: 28rpx;
		font-weight: 600;
		color: #5a4638;
	}

	.section-title:not(:first-child) {
		margin-top: 28rpx;
	}

	.review-levels {
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 16rpx;
		margin-bottom: 28rpx;
	}

	.review-level-item {
		padding: 22rpx 18rpx;
		border-radius: 24rpx;
		background: #fffaf2;
		border: 2rpx solid #eadfcf;
		box-sizing: border-box;
	}

	.review-level-item.active {
		background: linear-gradient(135deg, #f7e8cf 0%, #fbf3e4 100%);
		border-color: #d3ab72;
		box-shadow: 0 10rpx 22rpx rgba(211, 171, 114, 0.14);
	}

	.review-level-label {
		font-size: 28rpx;
		font-weight: 600;
		color: #5a4638;
	}

	.review-level-desc {
		margin-top: 10rpx;
		font-size: 22rpx;
		line-height: 1.6;
		color: #97836f;
	}

	.type-picker,
	.type-popup-head,
	.type-popup-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.type-picker {
		padding: 24rpx 22rpx;
		border-radius: 24rpx;
		background: #fffdf9;
		border: 2rpx solid #eadfcf;
		box-sizing: border-box;
	}

	.type-picker-label,
	.type-picker-value,
	.type-popup-title,
	.type-popup-close,
	.type-popup-item-text {
		display: block;
	}

	.type-picker-label {
		font-size: 22rpx;
		color: #a59584;
	}

	.type-picker-value {
		margin-top: 8rpx;
		font-size: 28rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.type-popup {
		padding: 24rpx 28rpx 0;
		background: #ffffff;
	}

	.type-popup-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #5a4638;
	}

	.type-popup-close {
		font-size: 24rpx;
		color: #9c8f80;
	}

	.type-popup-item {
		padding: 28rpx 4rpx;
		border-bottom: 1px solid #f1e7d9;
	}

	.type-popup-item-text {
		font-size: 28rpx;
		color: #7e6f60;
	}

	.type-popup-item-text.active {
		color: #5b4739;
		font-weight: 600;
	}

	.tips-box {
		margin-top: 26rpx;
		padding: 20rpx 22rpx;
		border-radius: 20rpx;
		background: #fbf7f1;
	}

	.tips-text {
		font-size: 22rpx;
		line-height: 1.8;
		color: #9c8f80;
	}
</style>