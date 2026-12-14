<template>
	<view class="progress-page">
		<view class="progress-mark">
			<view class="progress-ring">
				<view class="progress-ring-inner"></view>
			</view>
			<view class="progress-icon-wrap">
				<u-icon name="photo" color="#d3ab72" size="56" />
			</view>
		</view>
		<text class="progress-title">正在为您还原时光</text>
		<text class="progress-desc">AI 正在深度扫描照片细节，消除破损、重塑回忆色彩。</text>
		<text class="progress-service">当前服务：{{ currentService }}</text>

		<view class="progress-panel">
			<view class="progress-head">
				<text>修复进度</text>
				<text>{{ progress }}%</text>
			</view>
			<u-line-progress :percentage="progress" activeColor="#d3ab72" inactiveColor="#f0e7db" height="8"
				:showText="false" />
		</view>

		<view class="hint-card">
			<u-icon name="clock" color="#d3ab72" size="18" />
			<text>预计等待 8-15 秒，请勿关闭页面</text>
		</view>

		<u-button v-if="ready" text="查看结果" shape="circle" color="#d3ab72" @click="viewResult" />
	</view>
</template>

<script setup>
	import {
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onLoad,
		onUnload
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'

	const {
		proxy
	} = getCurrentInstance()
	const progress = ref(12)
	const ready = ref(false)
	const currentService = ref('老照片修复')
	const taskId = ref('')
	const recordId = ref('')
	const isPersisting = ref(false)
	let timer = null
	let pollTimer = null
	let pollStartAt = 0
	const MAX_POLL_MS = 3 * 60 * 1000

	const isTempResultUrl = url => {
		if (!url) {
			return false
		}
		const lower = `${url}`.toLowerCase()
		return lower.includes('byteimg.com') || lower.includes('bytedance.net') || lower.includes('volces.com/tos')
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

	const downloadTempImage = url => new Promise((resolve, reject) => {
		uni.downloadFile({
			url,
			success: res => {
				if (res.statusCode === 200 && res.tempFilePath) {
					resolve(res.tempFilePath)
					return
				}
				reject(new Error('下载结果图失败'))
			},
			fail: reject
		})
	})

	const persistTempResultToOss = async tempUrl => {
		const tempFilePath = await downloadTempImage(tempUrl)
		const ossUrl = await uploadImage(tempFilePath)
		const res = await proxy.$http.postJson('/app/photo/repair/persistResult', {
			taskId: Number(taskId.value),
			resultUrl: ossUrl
		})
		if (res.code !== 0) {
			throw new Error(res.msg || '保存结果失败')
		}
		return res.data
	}

	const stopTimer = () => {
		if (timer) {
			clearInterval(timer)
			timer = null
		}
		if (pollTimer) {
			clearInterval(pollTimer)
			pollTimer = null
		}
	}

	const pollTaskStatus = async () => {
		if (!taskId.value) {
			return
		}
		if (pollStartAt && Date.now() - pollStartAt > MAX_POLL_MS) {
			stopTimer()
			uni.showToast({
				title: '修复超时，请稍后到历史记录查看或重试',
				icon: 'none'
			})
			return
		}
		try {
			const res = await proxy.$http.postJson('/app/photo/repair/taskStatus', {
				taskId: Number(taskId.value)
			})
			if (res.code !== 0 || !res.data) {
				return
			}
			const data = res.data
			if (data.serviceName) {
				currentService.value = data.serviceName
			}
			if (data.progress) {
				progress.value = data.progress
			}
			if (data.recordId) {
				recordId.value = `${data.recordId}`
			}
			if (typeof data.failReason === 'string' && data.failReason.trim()) {
				stopTimer()
				uni.showToast({
					title: '修复失败请重试',
					icon: 'none'
				})
				setTimeout(() => {
					uni.navigateBack({
						delta: 1
					})
				}, 1200)
				return
			}
			if (data.status === 'SUCCESS') {
				if ((data.needClientPersist || isTempResultUrl(data.resultUrl)) && !isPersisting.value) {
					isPersisting.value = true
					try {
						uni.showLoading({
							title: '保存结果中',
							mask: true
						})
						const persisted = await persistTempResultToOss(data.resultUrl)
						if (persisted?.recordId) {
							recordId.value = `${persisted.recordId}`
						}
					} catch (error) {
						console.error('persistTempResultToOss failed', error)
						uni.showToast({
							title: '结果暂未永久保存，可先查看修复效果',
							icon: 'none'
						})
					} finally {
						uni.hideLoading()
					}
				}
				progress.value = 100
				ready.value = true
				stopTimer()
				setTimeout(() => {
					viewResult()
				}, 600)
				return
			}
			if (data.status === 'FAILED') {
				stopTimer()
				uni.showToast({
					title: data.failReason || '修复失败，请重试',
					icon: 'none'
				})
			}
		} catch (error) {
			console.error('pollTaskStatus failed', error)
		}
	}

	const startProgress = () => {
		stopTimer()
		progress.value = 12
		ready.value = false
		pollStartAt = Date.now()
		pollTaskStatus()
		pollTimer = setInterval(pollTaskStatus, 1500)
		timer = setInterval(() => {
			if (progress.value >= 95 || ready.value) {
				return
			}
			progress.value += progress.value > 82 ? 3 : 8
		}, 900)
	}

	const viewResult = () => {
		if (!recordId.value) {
			uni.showToast({
				title: '当前没有可查看的修复任务，请重新上传照片',
				icon: 'none'
			})
			setTimeout(() => {
				uni.switchTab({
					url: '/pages/msg/msg'
				})
			}, 450)
			return
		}
		uni.redirectTo({
			url: `/package/repair/result?id=${recordId.value}`
		})
	}

	onLoad(option => {
		taskId.value = option.taskId || uni.getStorageSync('currentRepairTask')?.taskId || ''
		recordId.value = option.recordId || uni.getStorageSync('currentRepairTask')?.recordId || ''
		if (!taskId.value) {
			uni.showToast({
				title: '请先上传老照片再开始修复',
				icon: 'none'
			})
			setTimeout(() => {
				uni.switchTab({
					url: '/pages/msg/msg'
				})
			}, 450)
			return
		}
		startProgress()
	})

	onUnload(() => {
		stopTimer()
	})
</script>

<style lang="scss" scoped>
	.progress-page {
		min-height: 100vh;
		padding: 140rpx 40rpx calc(80rpx + constant(safe-area-inset-bottom));
		padding: 140rpx 40rpx calc(80rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		background: linear-gradient(180deg, #fdfbf7 0%, #f5efe6 100%);
	}

	.progress-mark {
		width: 200rpx;
		height: 200rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.6);
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		box-shadow: 0 8rpx 32rpx rgba(211, 171, 114, 0.12);
	}

	.progress-ring {
		position: absolute;
		width: 100%;
		height: 100%;
		border-radius: 50%;
		border: 3rpx solid rgba(211, 171, 114, 0.2);
		animation: ringPulse 2s ease-in-out infinite;
	}

	.progress-ring-inner {
		position: absolute;
		width: 72%;
		height: 72%;
		border-radius: 50%;
		border: 3rpx solid rgba(211, 171, 114, 0.1);
		top: 14%;
		left: 14%;
		animation: ringPulse 2s ease-in-out 0.5s infinite;
	}

	.progress-icon-wrap {
		position: relative;
		z-index: 1;
		animation: iconBounce 2s ease-in-out infinite;
	}

	@keyframes ringPulse {

		0%,
		100% {
			transform: scale(1);
			opacity: 1;
		}

		50% {
			transform: scale(1.1);
			opacity: 0.5;
		}
	}

	@keyframes iconBounce {

		0%,
		100% {
			transform: translateY(0);
		}

		50% {
			transform: translateY(-6rpx);
		}
	}

	.progress-title,
	.progress-desc {
		display: block;
		text-align: center;
	}

	.progress-title {
		margin-top: 48rpx;
		font-size: 44rpx;
		font-weight: 700;
		color: #5b4739;
		letter-spacing: 2rpx;
	}

	.progress-desc {
		margin-top: 20rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: #9a8a7a;
		max-width: 520rpx;
	}

	.progress-service {
		margin-top: 24rpx;
		padding: 8rpx 24rpx;
		border-radius: 999rpx;
		background: rgba(211, 171, 114, 0.1);
		font-size: 22rpx;
		color: #b08a52;
		font-weight: 500;
	}

	.progress-panel {
		width: 100%;
		margin-top: 80rpx;
		padding: 32rpx;
	}

	.progress-head {
		display: flex;
		justify-content: space-between;
		margin-bottom: 16rpx;
		font-size: 24rpx;
		font-weight: 600;
		color: #c89d64;
	}

	.hint-card {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 10rpx;
		margin-top: 56rpx;
		padding: 18rpx 28rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.6);
		font-size: 22rpx;
		color: #a89b8e;
	}

	.progress-page>.u-button {
		width: 80%;
		margin-top: 56rpx;
		height: 90rpx;
		font-size: 30rpx;
		font-weight: 600;
		box-shadow: 0 8rpx 24rpx rgba(211, 171, 114, 0.25);
	}
</style>
