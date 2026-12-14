<template>
	<view class="repair-page">
		<view v-if="serviceList.length" class="service-switcher">
			<scroll-view class="service-scroll" scroll-x show-scrollbar="false">
				<view class="service-chip-row">
					<view v-for="item in serviceList" :key="item.id || item.title" class="service-chip"
						:class="{ active: isActiveService(item) }" @click="switchService(item)">
						<text class="service-chip-text">{{ item.serviceName || item.title }}</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<view class="upload-card">
			<view class="upload-frame" @click="startRepair('album')">
				<view class="upload-mark">
					<image src="/static/image/icon/sc.png" style="width: 100%;height: 100%;"></image>
				</view>
				<text class="upload-title">点击上传照片</text>
				<text class="upload-badge">当前修复服务：{{ selectedService }}</text>
				<text class="upload-desc">{{ uploadDesc }}</text>
			</view>
		</view>

		<view class="tips-card">
			<view class="tips-head">
				<u-icon name="info-circle" color="#d3ab72" size="20" />
				<text>修复小贴士</text>
			</view>
			<text class="tips-item">• 翻拍照片时请保持光线均匀，避免反光</text>
			<text class="tips-item">• 尽量让照片充满屏幕，保持对焦清晰</text>
			<text class="tips-item">• 单张照片大小建议不超过 10MB</text>
		</view>

		<view class="agree-row" @click="toggleAgreed">
			<view class="agree-icon" :class="{ checked: agreed }">
				<u-icon :name="agreed ? 'checkmark' : 'close'" :color="agreed ? '#ffffff' : '#d3ab72'" size="12" />
			</view>
			<text class="agree-text">上传即表示您已同意</text>
			<text class="agree-link" @click.stop="openAgreement">《用户隐私协议》</text>
		</view>

		<view class="action-row">
			<view class="action-btn action-btn-plain" @click="startRepair('album')">
				<u-icon name="photo" color="#d3ab72" size="18" />
				<text class="action-btn-text action-btn-text-plain">相册选择</text>
			</view>
			<view class="action-btn action-btn-solid" @click="startRepair('camera')">
				<u-icon name="camera" color="#ffffff" size="18" />
				<text class="action-btn-text action-btn-text-solid">拍照上传</text>
			</view>
		</view>

		<view class="service-strip">
			<view class="service-chip">
				<u-icon name="clock" color="#d3ab72" size="18" />
				<text>预计 8-15 秒完成 AI 修复</text>
			</view>
			<view class="service-chip">
				<u-icon name="reload" color="#d3ab72" size="18" />
				<text>支持二次修复与冲印下单</text>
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
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'
	import {
		getSelectedServiceInfo,
		getSelectedService,
		setSelectedService
	} from '@/common/serviceSelection.js'
	import {
		getServiceByTitle
	} from '@/common/serviceCatalog.js'
	import {
		ensureLogin
	} from '@/common/authGuard.js'

	const {
		proxy
	} = getCurrentInstance()
	const agreed = ref(true)
	const isUploading = ref(false)
	const selectedService = ref(getSelectedService())
	const selectedServiceInfo = ref(getSelectedServiceInfo())
	const serviceList = ref([])
	const uploadDesc = computed(() => {
		const desc = selectedServiceInfo.value.desc || '支持破损、发霉、模糊、褪色或老旧黑白照片'
		return `当前服务能力：${desc}`
	})

	const syncSelectedService = serviceTitle => {
		if (serviceTitle) {
			setSelectedService(getServiceByTitle(serviceTitle))
		}
		selectedService.value = getSelectedService()
		selectedServiceInfo.value = getSelectedServiceInfo()
	}

	const loadServices = async () => {
		try {
			uni.showLoading({
				title: '加载中...'
			})
			const res = await proxy.$http.postJson('/app/photo/service/list', {})
			if (res.code === 0 && res.data) {
				const list = Array.isArray(res.data) ? res.data : (res.data.list || [])
				serviceList.value = list
				const current = list.find(item => item.serviceName === selectedService.value || item.title ===
					selectedService.value)
				if (current) {
					selectedServiceInfo.value = {
						...selectedServiceInfo.value,
						id: current.id,
						title: current.serviceName || current.title,
						desc: current.serviceDesc || current.desc
					}
				}
			}
		} catch (error) {
			console.error('loadServices failed', error)
		}
		uni.hideLoading()
	}

	const resolveCurrentService = () => {
		const currentTitle = selectedServiceInfo.value.title || selectedService.value
		return serviceList.value.find(item => (item.serviceName || item.title) === currentTitle) || null
	}

	const isActiveService = item => {
		const currentTitle = selectedServiceInfo.value.title || selectedService.value
		return (item.serviceName || item.title) === currentTitle
	}

	const switchService = item => {
		if (!ensureLogin('/pages/msg/msg')) {
			return
		}
		if (!item) {
			return
		}
		setSelectedService({
			title: item.serviceName || item.title,
			id: item.id,
			desc: item.serviceDesc || item.desc
		})
		selectedService.value = getSelectedService()
		selectedServiceInfo.value = getSelectedServiceInfo()
	}

	const uploadImage = filePath => new Promise((resolve, reject) => {
		uni.uploadFile({
			url: `${config.APIHOST}/file/upload`,
			filePath,
			name: 'file',
			header: {
				token: uni.getStorageSync('token') || ''
			},
			success: res => {
				try {
					const data = JSON.parse(res.data || '{}')
					if (data.code === 0 && data.data?.path) {
						resolve(data.data.path)
						return
					}
					reject(new Error(data.msg || '上传失败'))
				} catch (error) {
					reject(error)
				}
			},
			fail: reject
		})
	})

	onLoad(option => {
		syncSelectedService(option.serviceTitle ? decodeURIComponent(option.serviceTitle) : '')
	})

	onShow(() => {
		syncSelectedService('')
		loadServices()
	})

	const openAgreement = () => {
		if (!ensureLogin('/pages/msg/msg')) {
			return
		}
		uni.navigateTo({
			url: '/package/service/agreement'
		})
	}

	const toggleAgreed = () => {
		if (!ensureLogin('/pages/msg/msg')) {
			return
		}
		agreed.value = !agreed.value
	}

	const startRepair = source => {
		if (!ensureLogin('/pages/msg/msg')) {
			return
		}
		if (!agreed.value) {
			uni.showToast({
				title: '请先同意用户协议',
				icon: 'none'
			})
			return
		}
		if (isUploading.value) {
			return
		}

		isUploading.value = true
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: [source],
			success: async res => {
				const filePath = res.tempFilePaths?.[0] || ''
				if (!filePath) {
					uni.showToast({
						title: '未获取到图片，请重试',
						icon: 'none'
					})
					return
				}
				try {
					uni.showLoading({
						title: '上传中',
						mask: true
					})
					const originUrl = await uploadImage(filePath)
					const currentService = resolveCurrentService()
					const taskRes = await proxy.$http.postJson('/app/photo/repair/createTask', {
						serviceId: currentService?.id,
						serviceCode: currentService?.serviceCode,
						originUrl,
						sourceType: source
					})
					if (taskRes.code !== 0 || !taskRes.data?.taskId) {
						throw new Error(taskRes.msg || '创建修复任务失败')
					}
					uni.setStorageSync('currentRepairTask', taskRes.data)
					uni.navigateTo({
						url: `/package/repair/progress?taskId=${taskRes.data.taskId}&recordId=${taskRes.data.recordId || ''}&source=${source}`
					})
				} catch (error) {
					uni.showToast({
						title: error?.msg || error?.message || '上传失败，请重试',
						icon: 'none'
					})
				} finally {
					uni.hideLoading()
				}
			},
			fail: error => {
				if (error.errMsg?.includes('cancel')) {
					return
				}
				uni.showToast({
					title: '图片读取失败，请重试',
					icon: 'none'
				})
			},
			complete: () => {
				isUploading.value = false
			}
		})
	}
</script>

<style lang="scss" scoped>
	.repair-page {
		// min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.service-switcher {
		margin-bottom: 20rpx;
	}

	.service-scroll {
		width: 100%;
		white-space: nowrap;
	}

	.service-chip-row {
		display: inline-flex;
		gap: 16rpx;
		padding: 4rpx 0;
	}

	.service-chip {
		display: inline-flex;
		align-items: center;
		padding: 14rpx 28rpx;
		border-radius: 999rpx;
		background: #fff;
	}

	.service-chip.active {
		background: #d3ab72;
	}

	.service-chip-text {
		font-size: 26rpx;
		color: #8a7358;
	}

	.service-chip.active .service-chip-text {
		color: #fff;
		font-weight: 700;
	}

	.upload-card,
	.tips-card {
		background: #ffffff;
		border-radius: 32rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.upload-card {
		padding: 28rpx;
	}

	.upload-frame {
		min-height: 580rpx;
		border: 2rpx dashed #eadbc3;
		border-radius: 28rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 40rpx;
		box-sizing: border-box;
		background: linear-gradient(180deg, #fffdfa 0%, #fff8ef 100%);
		cursor: pointer;
	}

	.upload-mark {
		width: 168rpx;
		height: 168rpx;
		border-radius: 84rpx;
		background: #fbf5eb;
		display: flex;
		align-items: center;
		justify-content: center;
		border: 4rpx dashed #e8d5b8;
		animation: markPulse 2.5s ease-in-out infinite;
	}

	@keyframes markPulse {

		0%,
		100% {
			transform: scale(1);
			border-color: #e8d5b8;
		}

		50% {
			transform: scale(1.04);
			border-color: #d3ab72;
		}
	}

	.upload-title,
	.upload-badge,
	.upload-desc {
		display: block;
		text-align: center;
	}

	.upload-title {
		margin-top: 34rpx;
		font-size: 34rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.upload-badge {
		margin-top: 20rpx;
		padding: 8rpx 20rpx;
		border-radius: 999rpx;
		background: rgba(211, 171, 114, 0.14);
		font-size: 24rpx;
		color: #c09357;
	}

	.upload-desc {
		margin-top: 18rpx;
		font-size: 28rpx;
		line-height: 1.7;
		color: #88796a;
	}

	.tips-card {
		padding: 28rpx;
		margin-top: 26rpx;
	}

	.tips-head {
		display: flex;
		align-items: center;
		gap: 12rpx;
		font-size: 28rpx;
		font-weight: 600;
		color: #6a5647;
		margin-bottom: 14rpx;
	}

	.tips-item {
		display: block;
		font-size: 24rpx;
		line-height: 1.8;
		color: #8b7b6a;
	}

	.agree-row {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 10rpx;
		margin: 28rpx 0;
	}

	.agree-icon {
		width: 28rpx;
		height: 28rpx;
		border-radius: 14rpx;
		border: 2rpx solid #d3ab72;
		display: flex;
		align-items: center;
		justify-content: center;
		background: transparent;
	}

	.agree-icon.checked {
		background: #d3ab72;
	}

	.agree-text,
	.agree-link {
		font-size: 22rpx;
		color: #9b8d7e;
	}

	.agree-link {
		color: #c49b62;
	}

	.action-row {
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 22rpx;
	}

	.action-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		height: 96rpx;
		border-radius: 999rpx;
		box-sizing: border-box;
	}

	.action-btn:active {
		transform: scale(0.985);
	}

	.action-btn-plain {
		background: rgba(255, 255, 255, 0.82);
		border: 2rpx solid rgba(211, 171, 114, 0.68);
		box-shadow: 0 12rpx 24rpx rgba(211, 171, 114, 0.1);
	}

	.action-btn-solid {
		background: linear-gradient(135deg, #dfbe89 0%, #d3ab72 100%);
		box-shadow: 0 16rpx 28rpx rgba(211, 171, 114, 0.26);
	}

	.action-btn-text {
		font-size: 28rpx;
		font-weight: 600;
		line-height: 1;
	}

	.action-btn-text-plain {
		color: #c49b62;
	}

	.action-btn-text-solid {
		color: #ffffff;
	}

	.service-strip {
		margin-top: 28rpx;
	}

	.service-chip {
		display: flex;
		align-items: center;
		gap: 10rpx;
		padding: 22rpx 24rpx;
		margin-bottom: 18rpx;
		background: rgba(255, 255, 255, 0.75);
		border-radius: 24rpx;
		font-size: 24rpx;
		color: #857566;
	}
</style>
