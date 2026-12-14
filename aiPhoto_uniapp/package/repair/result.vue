<template>
	<view class="result-page">
		<!-- 图片对比区域 -->
		<view class="compare-section">
			<view class="compare-card">
				<view v-if="compareMode === 'split'" class="compare-split">
					<view class="compare-half left" @click="previewImages('before')">
						<image class="compare-img" :src="originalImageSrc" mode="aspectFill" />
						<view class="compare-tag before">原图</view>
					</view>
					<view class="compare-half right" @click="previewImages('after')">
						<image class="compare-img" :src="resultImageSrc" mode="aspectFill" />
						<view class="compare-tag after">修复后</view>
					</view>
				</view>
				<view v-else class="compare-single" @click="previewImages('after')">
					<image class="compare-img" :src="resultImageSrc" mode="aspectFill" />
					<view class="compare-tag after">修复后大图</view>
				</view>
				<view class="compare-switch" @click.stop="toggleCompareMode">
					<u-icon :name="compareMode === 'split' ? 'photo' : 'reload'" color="#ffffff" size="20" />
					<text class="compare-switch-text">{{ compareMode === 'split' ? '看大图' : '看对比' }}</text>
				</view>
			</view>
		</view>

		<!-- 结果信息 -->
		<view class="result-info">
			<text class="result-title">{{ hasCompareResult ? '修复已完成' : '修复结果生成中' }}</text>
			<text
				class="result-subtitle">{{ hasCompareResult ? (resultInfo.title || '左右滑动查看修复前后对比效果') : '请稍候，AI 正在生成修复后的图片' }}</text>
			<!-- <text class="result-meta">{{ resultInfo.serviceTitle }} · {{ resultInfo.savedText }}</text> -->
		</view>

		<!-- VIP 提示 -->
		<view v-if="showVipPrompt" class="vip-card" @click="openVipPage">
			<view class="vip-icon-wrap">
				<view class="vip-icon"></view>
			</view>
			<view class="vip-content">
				<text class="vip-title">开通会员可不限次数免费解锁原图</text>
				<text class="vip-desc">当前解锁高清原图仅需 {{ payAmount }}，会员可直接免费保存</text>
			</view>
			<text class="vip-link">去开通</text>
		</view>

		<!-- 保存按钮区域 -->
		<view class="save-section">
			<view v-if="showSaveButton" class="save-btn" :class="{ 'is-loading': isSavingAlbum }" @click="saveResult">
				<view class="save-btn-content">
					<view class="save-btn-icon"></view>
					<text class="save-btn-text">{{ isSavingAlbum ? '保存中...' : saveButtonText }}</text>
				</view>
			</view>
			<view v-else class="saved-wrap">
				<view class="saved-banner">
					<view class="saved-icon"></view>
					<text>该修复结果已解锁高清原图并永久保存</text>
				</view>
				<view class="save-btn save-btn-secondary" :class="{ 'is-loading': isSavingAlbum }" @click="saveToAlbumAgain">
					<view class="save-btn-content">
						<view class="save-btn-icon save-btn-icon-secondary"></view>
						<text class="save-btn-text save-btn-text-secondary">{{ isSavingAlbum ? '保存中...' : '再次保存到相册' }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 快捷操作 -->
		<view class="quick-actions">
			<view class="quick-btn" @click="retryRepair">
				<view class="quick-btn-icon icon-retry"></view>
				<text class="quick-btn-text">再次修复</text>
			</view>
			<view class="quick-btn" @click="goOrder">
				<view class="quick-btn-icon icon-print"></view>
				<text class="quick-btn-text">{{ printEntryText }}</text>
			</view>
			<view v-if="canReview" class="quick-btn" @click="goReview">
				<view class="quick-btn-icon icon-review"></view>
				<text class="quick-btn-text">评价效果</text>
			</view>
			<view v-else-if="reviewed" class="quick-btn disabled">
				<view class="quick-btn-icon icon-review"></view>
				<text class="quick-btn-text">已评价</text>
			</view>
		</view>

		<!-- 待支付订单提示：仅在没有免费解锁资格时展示 -->
		<view v-if="showPendingRepairOrder" class="order-card" @click="goPayRepairOrder">
			<view class="order-card-icon icon-pay"></view>
			<view class="order-card-content">
				<text class="order-card-title">解锁高清原图需完成支付</text>
				<text class="order-card-desc">支付 {{ pendingRepairOrder.price }} 后可永久保存本次修复结果；冲印实体照片可单独下单</text>
			</view>
			<text class="order-card-link">去支付</text>
		</view>

		<!-- 邀请好友 -->
		<view class="invite-card" style="justify-content: space-between;" @click="inviteFriend">
			<view class="flex align-center">
				<view class="invite-card-icon icon-gift"></view>
				<view class="invite-card-content" style="display: block;margin-left: 15rpx;">
					<view class="invite-card-title">邀请好友修复</view>
					<view class="invite-card-desc">已邀请 {{ inviteCount }} 人，剩余奖励 {{ rewardTimes }} 次</view>
				</view>
			</view>
			<view class="invite-action" @click.stop="inviteFriend">
				<u-button text="去邀请" shape="circle" plain color="#d5b98d" size="mini" @click="inviteFriend" />
			</view>
		</view>

		<!-- 支付弹窗 -->
		<payment-popup v-model:show="payPopupShow" title="选择支付方式" desc="解锁本次修复高清原图，支付成功后将永久保存到账号" :amount="payAmount"
			:pay-amount="currentPayAmountValue" :wallet-balance="walletBalance" :loading="isPaying" :showVipBanner="true"
			vipTitle="开通会员，当前结果可直接免费解锁" vipDesc="同时解锁更多修复权益与高清无损导出" @confirm="confirmPaySave" @vip="openVipPage" />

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
		onShow,
		onUnload
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'
	import {
		requestOrderPay,
		getPayLabelMap
	} from '@/common/pay.js'
	import {
		queryPayStatus
	} from '@/common/payResult.js'
	import {
		getRuntimePlatform
	} from '@/common/platform.js'
	import {
		loadWalletBalance,
		validateBalancePay,
		parsePayAmount
	} from '@/common/wallet.js'

	const {
		proxy
	} = getCurrentInstance()

	const resultId = ref('')
	const resultInfo = ref({
		title: '',
		serviceTitle: '老照片修复',
		savedText: '未保存原图',
		saved: false
	})
	const pendingRepairOrder = ref(null)
	const repairOrder = ref(null)
	const reviewed = ref(false)
	const canReview = ref(false)
	const inviteCount = ref(0)
	const rewardTimes = ref(0)
	const vipActive = ref(false)
	const payPopupShow = ref(false)
	const isPaying = ref(false)
	const isSavingAlbum = ref(false)
	const walletBalance = ref(null)
	const compareMode = ref('split')
	const printStartPriceText = ref('')
	let pollTimer = null
	const payAmount = computed(() => pendingRepairOrder.value?.price || resultInfo.value.servicePriceText || '¥9.90')
	const currentPayAmountValue = computed(() => parsePayAmount(payAmount.value))
	const serviceSavePriceText = computed(() => resultInfo.value.servicePriceText || pendingRepairOrder.value?.price ||
		payAmount.value)
	const printEntryText = computed(() => printStartPriceText.value ? `冲印 ${printStartPriceText.value}起` : '冲印照片')
	const originalImageSrc = computed(() => resolveImageUrl(resultInfo.value.filePath || '') || '/static/logo.png')

	const resolveImageUrl = (url) => {
		if (!url) {
			return ''
		}
		if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/static/')) {
			return url
		}
		if (url.startsWith('/')) {
			return `${config.APIHOST}${url}`
		}
		return url
	}

	const getResultImageRaw = () => resultInfo.value.resultFilePath || resultInfo.value.thumbUrl || ''

	const resultImageSrc = computed(() => {
		const resultPath = resolveImageUrl(getResultImageRaw())
		return resultPath || '/static/logo.png'
	})

	const hasCompareResult = computed(() => {
		const resultPath = resolveImageUrl(getResultImageRaw())
		if (!resultPath) {
			return false
		}
		const originPath = resolveImageUrl(resultInfo.value.filePath || '')
		return !originPath || resultPath !== originPath
	})

	const syncInviteInfo = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/invite/info', {})
			if (res.code === 0 && res.data) {
				inviteCount.value = res.data.count || 0
				rewardTimes.value = res.data.rewardTimes || 0
			}
		} catch (error) {
			console.error('syncInviteInfo failed', error)
		}
	}

	const loadResult = async id => {
		if (!id) {
			return
		}
		try {
			const res = await proxy.$http.postJson('/app/photo/repair/recordInfo', {
				id: Number(id)
			})
			if (res.code === 0 && res.data) {
				const data = res.data
				resultInfo.value = {
					...data,
					title: data.title || '修复已完成',
					saved: !!data.saved,
					savedText: data.savedText || (data.saved ? '已保存原图' : '未保存原图'),
					serviceTitle: data.serviceTitle || '老照片修复'
				}
				resultId.value = `${data.id}`
				reviewed.value = !!data.reviewed
				canReview.value = !!data.canReview
				if (data.pendingRepairOrderId) {
					pendingRepairOrder.value = {
						id: data.pendingRepairOrderId,
						price: data.pendingRepairOrderPrice || payAmount.value
					}
				} else {
					pendingRepairOrder.value = null
				}
				if (data.repairOrderId) {
					repairOrder.value = {
						id: data.repairOrderId
					}
					try {
						const orderRes = await proxy.$http.postJson('/app/photo/order/info', {
							id: data.repairOrderId
						})
						if (orderRes.code === 0 && orderRes.data) {
							repairOrder.value = {
								id: orderRes.data.id,
								statusType: orderRes.data.statusType
							}
						}
					} catch (error) {
						console.error('load repair order failed', error)
					}
				} else {
					repairOrder.value = null
				}
				if (hasCompareResult.value) {
					stopPoll()
				}
			}
			const dashboardRes = await proxy.$http.get('/app/photo/user/dashboard', {})
			if (dashboardRes.code === 0 && dashboardRes.data) {
				vipActive.value = !!dashboardRes.data.vipActive
				rewardTimes.value = dashboardRes.data.rewardTimes || rewardTimes.value
			}
		} catch (error) {
			console.error('loadResult failed', error)
		}
		await syncInviteInfo()
	}

	const saveMode = computed(() => {
		if (resultInfo.value.saved) {
			return 'saved'
		}
		if (vipActive.value) {
			return 'vip-free'
		}
		if (rewardTimes.value > 0) {
			return 'reward-free'
		}
		if (pendingRepairOrder.value?.id) {
			return 'repair-order-pending'
		}
		if (repairOrder.value?.statusType && ['doing', 'done'].includes(repairOrder.value.statusType)) {
			return 'order-paid-free'
		}
		return 'paid'
	})
	const saveButtonText = computed(() => {
		if (saveMode.value === 'repair-order-pending') {
			return `支付 ${pendingRepairOrder.value?.price || payAmount.value} 解锁原图`
		}
		if (saveMode.value === 'order-paid-free') {
			return '免费解锁原图'
		}
		if (saveMode.value === 'vip-free') {
			return '会员免费解锁'
		}
		if (saveMode.value === 'reward-free') {
			return `免费解锁原图 (剩${rewardTimes.value}次)`
		}
		if (saveMode.value === 'saved') {
			return '已解锁并保存'
		}
		return `${serviceSavePriceText.value} 解锁原图`
	})
	const saveModeHint = computed(() => {
		if (saveMode.value === 'repair-order-pending') {
			return '预览修复效果免费；解锁高清原图需完成本次修复服务支付'
		}
		if (saveMode.value === 'order-paid-free') {
			return '当前修复服务已支付，可直接免费解锁高清原图'
		}
		if (saveMode.value === 'vip-free') {
			return '当前账号已开通会员，可直接免费解锁高清原图'
		}
		if (saveMode.value === 'reward-free') {
			return '当前有邀请奖励次数，可直接兑换本次高清原图解锁'
		}
		return `解锁高清原图需支付对应修复服务费用 ${serviceSavePriceText.value}；有免费次数或会员时不扣费`
	})
	const showSaveButton = computed(() => saveMode.value !== 'saved')
	const showPendingRepairOrder = computed(() => Boolean(pendingRepairOrder.value?.id) && saveMode.value ===
		'repair-order-pending')
	const showVipPrompt = computed(() => showSaveButton.value && saveMode.value === 'paid')

	const requireLogin = redirectUrl => {
		const token = uni.getStorageSync('token')
		if (token) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent(redirectUrl)}`
		})
		return false
	}

	const retryRepair = () => {
		uni.switchTab({
			url: '/pages/msg/msg'
		})
	}

	const toggleCompareMode = () => {
		compareMode.value = compareMode.value === 'split' ? 'single' : 'split'
	}

	const previewImages = current => {
		const urls = [originalImageSrc.value, resultImageSrc.value].filter(Boolean)
		if (!urls.length) {
			return
		}
		uni.previewImage({
			urls,
			current: current === 'before' ? originalImageSrc.value : resultImageSrc.value
		})
	}

	const openVipPage = () => {
		payPopupShow.value = false
		uni.navigateTo({
			url: `/package/user/vip?redirect=${encodeURIComponent(`/package/repair/result?id=${resultId.value}`)}`
		})
	}

	const goOrder = () => {
		const redirectUrl = `/package/repair/print-order?recordId=${resultId.value}`
		if (!requireLogin(redirectUrl)) {
			return
		}
		if (!hasCompareResult.value) {
			uni.showToast({
				title: '修复结果生成中，请稍后再冲印',
				icon: 'none'
			})
			return
		}
		uni.navigateTo({
			url: redirectUrl
		})
	}

	const loadPrintOptions = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/print/options', {})
			if (res.code === 0 && res.data) {
				printStartPriceText.value = res.data.startPriceText || ''
			}
		} catch (error) {
			console.error('loadPrintOptions failed', error)
		}
	}

	const goReview = () => {
		if (!resultId.value) {
			return
		}
		if (reviewed.value) {
			uni.showToast({
				title: '该修复已提交评价',
				icon: 'none'
			})
			return
		}
		const serviceTitle = resultInfo.value.serviceTitle || '照片修复'
		uni.navigateTo({
			url: `/package/service/feedback?source=repair-review&orderId=${repairOrder.value?.id || pendingRepairOrder.value?.id || ''}&recordId=${resultId.value}&serviceTitle=${encodeURIComponent(serviceTitle)}`
		})
	}

	const goPayRepairOrder = () => {
		if (!pendingRepairOrder.value?.id) {
			return
		}
		uni.navigateTo({
			url: `/package/user/order?tab=repair&orderId=${pendingRepairOrder.value.id}&pay=1`
		})
	}

	const markResultSaved = successText => {
		resultInfo.value = {
			...resultInfo.value,
			saved: true,
			savedText: '已保存原图'
		}
		loadResult(resultId.value)
		uni.showToast({
			title: successText,
			icon: 'none'
		})
	}

	const getAlbumFilePath = () => new Promise((resolve, reject) => {
		const currentPath = resultImageSrc.value || ''
		if (!currentPath) {
			uni.getImageInfo({
				src: '/static/logo.png',
				success: res => resolve(res.path),
				fail: reject
			})
			return
		}
		// #ifdef H5
		resolve(currentPath)
		return
		// #endif
		if (currentPath.startsWith('http://') || currentPath.startsWith('https://')) {
			uni.downloadFile({
				url: currentPath,
				success: res => {
					if (res.statusCode === 200 && res.tempFilePath) {
						resolve(res.tempFilePath)
						return
					}
					reject(new Error('download failed'))
				},
				fail: reject
			})
			return
		}
		resolve(currentPath)
	})

	const isH5Runtime = () => {
		const platform = getRuntimePlatform()
		return platform === 'h5' || platform === 'mp-account'
	}

	const saveImageOnH5 = async imageUrl => {
		// #ifdef H5
		try {
			const response = await fetch(imageUrl)
			if (!response.ok) {
				throw new Error('download failed')
			}
			const blob = await response.blob()
			const blobUrl = URL.createObjectURL(blob)
			const link = document.createElement('a')
			link.href = blobUrl
			const fileName = (imageUrl.split('/').pop() || 'repair_result.jpg').split('?')[0]
			link.download = fileName.includes('.') ? fileName : `${fileName}.jpg`
			link.style.display = 'none'
			document.body.appendChild(link)
			link.click()
			document.body.removeChild(link)
			URL.revokeObjectURL(blobUrl)
			return {
				mode: 'download',
				success: true
			}
		} catch (error) {
			uni.previewImage({
				urls: [imageUrl],
				current: imageUrl
			})
			return {
				mode: 'preview',
				success: false
			}
		}
		// #endif
		return {
			mode: 'unsupported',
			success: false
		}
	}

	const openAlbumPermissionSetting = () => {
		uni.showModal({
			title: '无法保存到相册',
			content: '请允许保存到相册权限后重试。',
			confirmText: '去设置',
			success: res => {
				if (!res.confirm) {
					return
				}
				uni.openSetting()
			}
		})
	}

	const saveImageToAlbum = async ({
		successText,
		onSuccess
	} = {}) => {
		if (isSavingAlbum.value) {
			return false
		}
		isSavingAlbum.value = true
		uni.showLoading({
			title: '保存到相册中',
			mask: true
		})
		try {
			const filePath = await getAlbumFilePath()
			if (isH5Runtime()) {
				const h5Result = await saveImageOnH5(filePath)
				if (h5Result.success) {
					onSuccess?.()
					markResultSaved(successText || '原图已开始下载，请在浏览器下载记录中查看')
					return true
				}
				uni.showToast({
					title: '当前浏览器不支持自动保存，请长按预览图片保存',
					icon: 'none'
				})
				return false
			}
			await new Promise((resolve, reject) => {
				uni.saveImageToPhotosAlbum({
					filePath,
					success: resolve,
					fail: reject
				})
			})
			onSuccess?.()
			markResultSaved(successText || '原图已保存到相册')
			return true
		} catch (error) {
			const errorMessage = error?.errMsg || ''
			if (error?.message === 'reward expired') {
				loadResult(resultId.value)
				uni.showToast({
					title: '相册已保存，但奖励次数已失效',
					icon: 'none'
				})
				return false
			}
			if (errorMessage.includes('auth deny') || errorMessage.includes('authorize') || errorMessage.includes(
					'auth denied')) {
				openAlbumPermissionSetting()
			} else {
				uni.showToast({
					title: '保存到相册失败，请重试',
					icon: 'none'
				})
			}
			return false
		} finally {
			isSavingAlbum.value = false
			uni.hideLoading()
		}
	}

	const confirmPaySave = async payType => {
		if (isPaying.value) {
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
			let orderId = pendingRepairOrder.value?.id
			if (!orderId) {
				const createRes = await proxy.$http.postJson('/app/photo/order/createRepair', {
					id: Number(resultId.value)
				})
				if (createRes.code !== 0 || !createRes.data?.id) {
					throw new Error(createRes.msg || '创建修复订单失败')
				}
				orderId = createRes.data.id
				pendingRepairOrder.value = {
					id: createRes.data.id,
					price: createRes.data.price || (createRes.data.payAmount ? `¥${createRes.data.payAmount}` :
						serviceSavePriceText.value)
				}
			}
			const payRes = await requestOrderPay(proxy.$http, {
				orderId,
				payChannel: payType,
				returnPath: `/package/repair/result?id=${resultId.value}`
			})
			if (payRes?.redirected) {
				return
			}
			payPopupShow.value = false
			const payLabelMap = getPayLabelMap()
			await saveImageToAlbum({
				successText: `${payLabelMap[payType] || '支付'}成功，原图已保存到相册`
			})
			await loadResult(resultId.value)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '支付失败',
				icon: 'none'
			})
		} finally {
			isPaying.value = false
		}
	}

	const loadWalletBalanceInfo = async () => {
		walletBalance.value = await loadWalletBalance(proxy.$http)
	}

	const openPayPopup = async () => {
		await loadWalletBalanceInfo()
		payPopupShow.value = true
	}

	const saveResult = async () => {
		const redirectUrl = `/package/repair/result?id=${resultId.value}`
		if (!requireLogin(redirectUrl)) {
			return
		}
		if (resultInfo.value.saved) {
			uni.showToast({
				title: '该结果已永久保存',
				icon: 'none'
			})
			return
		}
		if (saveMode.value === 'repair-order-pending') {
			goPayRepairOrder()
			return
		}
		try {
			const saveRes = await proxy.$http.postJson('/app/photo/repair/saveOrigin', {
				id: Number(resultId.value)
			})
			if (saveRes.code !== 0) {
				throw new Error(saveRes.msg || '保存失败')
			}
			if (saveRes.data?.needPay) {
				await openPayPopup()
				return
			}
			if (saveMode.value === 'order-paid-free' || saveMode.value === 'vip-free' || saveMode.value ===
				'reward-free') {
				await saveImageToAlbum({
					successText: saveMode.value === 'vip-free' ? '会员权益已生效，高清原图已保存到相册' : saveMode.value === 'reward-free' ?
						'已使用奖励次数解锁原图并保存到相册' : '修复服务已支付，高清原图已保存到相册'
				})
				await loadResult(resultId.value)
				return
			}
			await saveImageToAlbum({
				successText: '原图已保存到相册'
			})
			await loadResult(resultId.value)
		} catch (error) {
			if (saveMode.value === 'paid') {
				await openPayPopup()
				return
			}
			uni.showToast({
				title: error?.msg || error?.message || '保存失败',
				icon: 'none'
			})
		}
	}

	const saveToAlbumAgain = () => {
		saveImageToAlbum({
			successText: '原图已重新保存到相册'
		})
	}

	const inviteFriend = () => {
		const redirectUrl = `/package/repair/invite?resultId=${resultId.value}`
		if (!requireLogin(redirectUrl)) {
			return
		}
		uni.navigateTo({
			url: redirectUrl
		})
	}

	const reconcilePendingPay = async () => {
		if (!pendingRepairOrder.value?.id) {
			return
		}
		try {
			await queryPayStatus(proxy.$http, {
				bizType: 'order',
				orderId: Number(pendingRepairOrder.value.id)
			})
			await loadResult(resultId.value)
		} catch (error) {
			console.error('reconcilePendingPay failed', error)
		}
	}

	const stopPoll = () => {
		if (pollTimer) {
			clearInterval(pollTimer)
			pollTimer = null
		}
	}

	const startPollIfNeeded = () => {
		stopPoll()
		if (!resultId.value || hasCompareResult.value) {
			return
		}
		pollTimer = setInterval(() => {
			loadResult(resultId.value)
		}, 2000)
	}

	onLoad(option => {
		resultId.value = option.id || ''
		loadResult(resultId.value).then(() => {
			startPollIfNeeded()
			loadPrintOptions()
		})
	})

	onShow(() => {
		loadResult(resultId.value).then(async () => {
			await reconcilePendingPay()
			startPollIfNeeded()
		})
		loadWalletBalanceInfo()
	})

	onUnload(() => {
		stopPoll()
	})
</script>

<style lang="scss" scoped>
	$primary: #d5b98d;
	$primary-deep: #b98d57;
	$primary-soft: #efe2ce;
	$bg: #f6f1e8;
	$bg-deep: #efe6d9;
	$white: #ffffff;
	$text-main: #36281f;
	$text-sub: #8f7f70;
	$text-light: #b1a393;
	$line: rgba(115, 84, 53, 0.08);
	$success: #7aa989;
	$danger: #d78767;

	.result-page {
		min-height: 100vh;
		padding: 26rpx 24rpx 44rpx;
		background:
			radial-gradient(circle at top right, rgba(213, 185, 141, 0.18) 0, rgba(213, 185, 141, 0) 36%),
			linear-gradient(180deg, #fbf8f2 0%, $bg 46%, $bg-deep 100%);
		box-sizing: border-box;
	}

	.compare-section {
		margin-bottom: 30rpx;
	}

	.compare-card {
		position: relative;
		padding: 18rpx;
		border-radius: 34rpx;
		background: linear-gradient(145deg, #fffdf8 0%, #f4e9d9 100%);
		box-shadow: 0 24rpx 60rpx rgba(112, 79, 48, 0.12);
		overflow: hidden;

		&::before {
			content: '';
			position: absolute;
			right: -90rpx;
			top: -90rpx;
			width: 240rpx;
			height: 240rpx;
			border-radius: 50%;
			background: rgba(255, 255, 255, 0.5);
		}
	}

	.compare-split,
	.compare-single {
		position: relative;
		z-index: 1;
		border-radius: 26rpx;
		overflow: hidden;
		background: #291f18;
	}

	.compare-split {
		display: flex;
		height: 760rpx;
	}

	.compare-single {
		height: 760rpx;
	}

	.compare-half,
	.compare-single {
		position: relative;
	}

	.compare-half {
		flex: 1;

		&.left {
			border-right: 2rpx solid rgba(255, 255, 255, 0.18);
		}
	}

	.compare-img {
		width: 100%;
		height: 100%;
		display: block;
	}

	.compare-tag {
		position: absolute;
		top: 22rpx;
		left: 22rpx;
		padding: 12rpx 22rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 600;
		letter-spacing: 1rpx;
		backdrop-filter: blur(10rpx);
		color: $white;

		&.before {
			background: rgba(54, 40, 31, 0.52);
		}

		&.after {
			background: rgba(213, 185, 141, 0.82);
			color: #4d3724;
		}
	}

	.compare-switch {
		position: absolute;
		left: 50%;
		bottom: 24rpx;
		transform: translateX(-50%);
		display: flex;
		align-items: center;
		gap: 12rpx;
		padding: 14rpx 24rpx;
		border-radius: 999rpx;
		background: rgba(25, 19, 14, 0.52);
		backdrop-filter: blur(14rpx);
		z-index: 2;
	}

	.compare-switch-text {
		font-size: 24rpx;
		color: $white;
		font-weight: 600;
	}

	.result-info {
		padding: 8rpx 8rpx 0;
		margin-bottom: 30rpx;
	}

	.result-title,
	.result-subtitle,
	.result-meta {
		display: block;
	}

	.result-title {
		font-size: 34rpx;
		line-height: 1.15;
		font-weight: 700;
		color: $text-main;
		letter-spacing: 1rpx;
	}

	.result-subtitle {
		margin-top: 16rpx;
		font-size: 27rpx;
		line-height: 1.7;
		color: $text-sub;
	}

	.result-meta {
		margin-top: 22rpx;
		display: inline-flex;
		padding: 10rpx 22rpx;
		border-radius: 999rpx;
		background: rgba(213, 185, 141, 0.14);
		color: $primary-deep;
		font-size: 22rpx;
		font-weight: 600;
	}

	.vip-card,
	.order-card,
	.invite-card {
		position: relative;
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 26rpx 24rpx;
		margin-bottom: 22rpx;
		border-radius: 28rpx;
		background: rgba(255, 255, 255, 0.92);
		box-shadow: 0 12rpx 32rpx rgba(98, 70, 45, 0.08);
		border: 1rpx solid rgba(255, 255, 255, 0.7);
		overflow: hidden;
	}

	.vip-card {
		background: linear-gradient(135deg, #fff5e7 0%, #f9ecd8 100%);

		&::after {
			content: '';
			position: absolute;
			right: -40rpx;
			top: -30rpx;
			width: 160rpx;
			height: 160rpx;
			border-radius: 50%;
			background: rgba(255, 255, 255, 0.35);
		}
	}

	.order-card {
		background: linear-gradient(135deg, #fff9f0 0%, #fff 100%);
	}

	.invite-card {
		background: linear-gradient(135deg, #ffffff 0%, #fbf5ec 100%);
	}

	.invite-action {
		width: 100rpx;
		flex-shrink: 0;
	}

	.vip-icon-wrap,
	.order-card-icon,
	.invite-card-icon {
		width: 88rpx;
		height: 88rpx;
		border-radius: 24rpx;
		flex-shrink: 0;
		position: relative;
	}

	.vip-icon-wrap {
		background: linear-gradient(180deg, #f1d2a6 0%, #d5a86c 100%);
		box-shadow: inset 0 2rpx 0 rgba(255, 255, 255, 0.5);
	}

	.order-card-icon,
	.invite-card-icon {
		background: linear-gradient(180deg, #f8efe4 0%, #efdfc6 100%);
	}

	.vip-icon,
	.order-card-icon::before,
	.invite-card-icon::before,
	.quick-btn-icon::before,
	.quick-btn-icon::after {
		position: absolute;
		content: '';
	}

	.vip-icon {
		left: 50%;
		top: 50%;
		width: 38rpx;
		height: 24rpx;
		transform: translate(-50%, -34%);
		border-radius: 0 0 10rpx 10rpx;
		background: #7a4e20;

		&::before,
		&::after {
			content: '';
			position: absolute;
			top: -16rpx;
			width: 14rpx;
			height: 20rpx;
			background: #7a4e20;
		}

		&::before {
			left: 0;
			transform: skewX(-18deg);
		}

		&::after {
			right: 0;
			transform: skewX(18deg);
		}
	}

	.icon-pay::before {
		left: 50%;
		top: 50%;
		width: 34rpx;
		height: 34rpx;
		transform: translate(-50%, -50%);
		border-radius: 50%;
		background: $primary;
		box-shadow: inset 0 0 0 6rpx rgba(255, 255, 255, 0.9);
	}

	.icon-gift::before {
		left: 50%;
		top: 52%;
		width: 34rpx;
		height: 26rpx;
		transform: translate(-50%, -30%);
		border-radius: 6rpx;
		background: $primary;
		box-shadow: inset -4rpx 0 0 rgba(255, 255, 255, 0.7);
	}

	.icon-gift::after {
		content: '';
		position: absolute;
		left: 50%;
		top: 24rpx;
		width: 38rpx;
		height: 12rpx;
		transform: translateX(-50%);
		border-radius: 8rpx;
		background: $primary;
	}

	.vip-content,
	.order-card-content,
	.invite-card-content {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 8rpx;
		position: relative;
		z-index: 1;
	}

	.vip-title,
	.order-card-title,
	.invite-card-title {
		font-size: 30rpx;
		font-weight: 700;
		color: $text-main;
	}

	.vip-desc,
	.order-card-desc,
	.invite-card-desc {
		font-size: 23rpx;
		line-height: 1.6;
		color: $text-sub;
	}

	.vip-link,
	.order-card-link {
		font-size: 24rpx;
		font-weight: 700;
		color: $primary-deep;
		flex-shrink: 0;
	}

	.save-section {
		margin-bottom: 26rpx;
	}

	.save-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 100%;
		height: 96rpx;
		border-radius: 12rpx;
		background: linear-gradient(90deg, #ddcbae 0%, #d5b98d 52%, #bf9c66 100%);
		box-shadow: 0 18rpx 34rpx rgba(191, 156, 102, 0.2);
		transition: transform 0.2s ease, opacity 0.2s ease;
	}

	.save-btn:active {
		transform: scale(0.985);
	}

	.save-btn.is-loading {
		opacity: 0.82;
	}

	.save-btn-secondary {
		margin-top: 18rpx;
		background: #ffffff;
		border: 2rpx solid #d5b98d;
		box-shadow: none;
	}

	.save-btn-content {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		gap: 14rpx;
	}

	.save-btn-icon {
		position: relative;
		width: 30rpx;
		height: 30rpx;
		flex-shrink: 0;
	}

	.save-btn-icon::before {
		content: '';
		position: absolute;
		left: 13rpx;
		top: 3rpx;
		width: 4rpx;
		height: 14rpx;
		border-radius: 999rpx;
		background: #ffffff;
	}

	.save-btn-icon::after {
		content: '';
		position: absolute;
		left: 7rpx;
		top: 11rpx;
		width: 12rpx;
		height: 12rpx;
		border-right: 4rpx solid #ffffff;
		border-bottom: 4rpx solid #ffffff;
		transform: rotate(45deg);
	}

	.save-btn-icon-secondary::before {
		background: #1f1f1f;
	}

	.save-btn-icon-secondary::after {
		border-right-color: #1f1f1f;
		border-bottom-color: #1f1f1f;
	}

	.save-btn-icon-secondary {
		border-bottom: 4rpx solid #1f1f1f;
		border-radius: 0 0 8rpx 8rpx;
	}

	.save-btn-icon {
		border-bottom: 4rpx solid #ffffff;
		border-radius: 0 0 8rpx 8rpx;
	}

	.save-btn-text {
		font-size: 30rpx;
		font-weight: 500;
		line-height: 1;
		letter-spacing: 0;
		color: #ffffff;
	}

	.save-btn-text-secondary {
		color: #b6935e;
	}

	.save-hint {
		display: block;
		margin-top: 18rpx;
		font-size: 22rpx;
		line-height: 1.7;
		color: $text-sub;
		text-align: center;
	}

	.saved-wrap {
		padding: 6rpx 0 2rpx;
	}

	.saved-banner {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		padding: 22rpx 24rpx;
		border-radius: 22rpx;
		background: linear-gradient(135deg, rgba(122, 169, 137, 0.12) 0%, rgba(255, 255, 255, 0.96) 100%);
		font-size: 25rpx;
		font-weight: 600;
		color: #557c62;
	}

	.saved-icon {
		width: 30rpx;
		height: 18rpx;
		border-left: 4rpx solid $success;
		border-bottom: 4rpx solid $success;
		transform: rotate(-45deg);
		margin-top: -4rpx;
	}

	.quick-actions {
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 18rpx;
		margin-bottom: 22rpx;
	}

	.quick-btn {
		padding: 28rpx 24rpx;
		border-radius: 28rpx;
		background: rgba(255, 255, 255, 0.9);
		box-shadow: 0 12rpx 32rpx rgba(94, 66, 38, 0.07);
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 16rpx;
	}

	.quick-btn-icon {
		width: 74rpx;
		height: 74rpx;
		border-radius: 22rpx;
		background: linear-gradient(180deg, #f8efe4 0%, #efdfc7 100%);
		position: relative;
	}

	.icon-retry::before {
		left: 18rpx;
		top: 18rpx;
		width: 32rpx;
		height: 32rpx;
		border: 4rpx solid $primary-deep;
		border-right-color: transparent;
		border-radius: 50%;
	}

	.icon-retry::after {
		right: 12rpx;
		top: 17rpx;
		width: 0;
		height: 0;
		border-top: 8rpx solid transparent;
		border-bottom: 8rpx solid transparent;
		border-left: 12rpx solid $primary-deep;
	}

	.icon-print::before {
		left: 17rpx;
		top: 18rpx;
		width: 40rpx;
		height: 18rpx;
		border-radius: 6rpx 6rpx 0 0;
		background: $primary-deep;
	}

	.icon-print::after {
		left: 21rpx;
		top: 34rpx;
		width: 32rpx;
		height: 22rpx;
		border-radius: 4rpx;
		background: $primary-deep;
		box-shadow: 0 -10rpx 0 rgba(255, 255, 255, 0.7) inset;
	}

	.icon-review::before {
		left: 18rpx;
		top: 20rpx;
		width: 38rpx;
		height: 24rpx;
		border-radius: 12rpx 12rpx 4rpx 4rpx;
		background: $primary-deep;
	}

	.icon-review::after {
		left: 24rpx;
		top: 44rpx;
		width: 26rpx;
		height: 4rpx;
		border-radius: 999rpx;
		background: $primary-deep;
	}

	.quick-btn.disabled {
		opacity: 0.72;
	}

	.quick-btn-text {
		font-size: 25rpx;
		font-weight: 600;
		color: $text-main;
	}

	@media screen and (min-width: 768px) {
		.result-page {
			max-width: 860rpx;
			margin: 0 auto;
			padding-top: 34rpx;
		}

		.compare-split,
		.compare-single {
			height: 680rpx;
		}
	}
</style>
