<template>
	<scroll-view class="case-detail-page" scroll-y>
		<view class="hero-card">
			<view class="hero-copy">
				<text class="hero-tag">修复案例详情</text>
				<text class="hero-title">{{ detail.title }}</text>
				<text class="hero-subtitle">{{ detail.subtitle }}</text>
			</view>
			<u-button text="体验同款修复" shape="circle" color="#d3ab72" size="small" @click="goRepair" />
		</view>

		<view class="compare-card">
			<view class="compare-head">
				<text class="section-title">修复前后对比</text>
				<text class="compare-tip">点击图片可放大查看</text>
			</view>
			<view class="compare-grid">
				<view class="compare-item" @click="previewCompare(0)">
					<u-image :src="compareImages[0]" width="100%" height="280rpx" mode="aspectFill" />
					<text class="compare-label">修复前</text>
				</view>
				<view class="compare-item" @click="previewCompare(1)">
					<u-image :src="compareImages[1]" width="100%" height="280rpx" mode="aspectFill" />
					<text class="compare-label after">修复后</text>
				</view>
			</view>
		</view>

		<!-- <view class="info-card">
			<text class="section-title">案例概况</text>
			<text class="info-line">修复服务：{{ detail.serviceTitle }}</text>
			<text v-if="detail.reviewLabel" class="info-line">用户满意度：{{ detail.reviewLabel }}</text>
			<text class="info-line">问题描述：{{ detail.scene }}</text>
			<text class="info-line">修复结果：{{ detail.result }}</text>
		</view> -->

		<view class="info-card">
			<text class="section-title">处理亮点</text>
			<view class="highlight-row">
				<text v-for="item in detail.highlights" :key="item" class="highlight-chip">{{ item }}</text>
			</view>
		</view>

		<view class="story-card">
			<text class="section-title">案例故事</text>
			<text class="story-text">{{ detail.story }}</text>
		</view>

		<u-safe-bottom />
	</scroll-view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onLoad
	} from '@dcloudio/uni-app'
	import {
		getServiceByTitle
	} from '@/common/serviceCatalog.js'
	import {
		setSelectedService
	} from '@/common/serviceSelection.js'
	import {
		ensureLogin
	} from '@/common/authGuard.js'
	import config from '@/common/config.js'

	const {
		proxy
	} = getCurrentInstance()

	const detail = ref({
		title: '修复案例',
		subtitle: '案例内容加载中',
		serviceTitle: '老照片修复',
		scene: '该案例展示修复前后的典型差异。',
		highlights: ['细节增强', '清晰度优化'],
		story: '该案例用于展示首页修复案例详情页的完整内容。',
		result: '修复结果可用于保存、分享或继续冲印。'
	})
	const compareImages = computed(() => {
		const beforeImage = detail.value.beforeImage || detail.value.filePath || '/static/logo.png'
		const afterImage = detail.value.afterImage || '/static/logo.png'
		return [beforeImage, afterImage]
	})

	const parseHighlights = highlightsJson => {
		if (!highlightsJson) {
			return ['细节增强', '清晰度优化']
		}
		try {
			const parsed = JSON.parse(highlightsJson)
			return Array.isArray(parsed) ? parsed : [highlightsJson]
		} catch (error) {
			return [highlightsJson]
		}
	}

	const resolveImageUrl = url => {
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

	const mapCaseDetail = item => ({
		...item,
		title: item.title || '修复案例',
		subtitle: item.subtitle || item.serviceTitle || '',
		serviceTitle: item.serviceTitle || '老照片修复',
		scene: item.scene || '该案例展示修复前后的典型差异。',
		highlights: parseHighlights(item.highlightsJson),
		story: item.story || item.title || '该案例用于展示首页修复案例详情页的完整内容。',
		result: item.resultDesc || '修复结果可用于保存、分享或继续冲印。',
		beforeImage: resolveImageUrl(item.beforeImage || item.filePath),
		afterImage: resolveImageUrl(item.afterImage || item.resultFilePath),
		filePath: resolveImageUrl(item.filePath || item.beforeImage),
		resultFilePath: resolveImageUrl(item.resultFilePath || item.afterImage)
	})

	const loadCaseDetail = async option => {
		try {
			const params = {}
			if (option.caseId) {
				params.caseId = Number(option.caseId)
			}
			if (option.recordId) {
				params.recordId = Number(option.recordId)
			}
			if (option.feedbackId) {
				params.feedbackId = Number(option.feedbackId)
			}
			const res = await proxy.$http.get('/app/photo/case/info', params)
			if (res.code === 0 && res.data) {
				detail.value = mapCaseDetail(res.data)
				if (option.preview === 'compare') {
					// setTimeout(() => previewCompare(0), 300)
				}
				return
			}
		} catch (error) {
			console.error('loadCaseDetail failed', error)
		}
		uni.showToast({
			title: '案例加载失败',
			icon: 'none'
		})
	}

	const previewCompare = index => {
		uni.previewImage({
			urls: compareImages.value,
			current: compareImages.value[index] || compareImages.value[0]
		})
	}

	const goRepair = () => {
		if (!ensureLogin('/pages/msg/msg')) {
			return
		}
		setSelectedService(getServiceByTitle(detail.value.serviceTitle))
		uni.switchTab({
			url: '/pages/msg/msg'
		})
	}

	onLoad(option => {
		loadCaseDetail(option)
	})
</script>

<style lang="scss" scoped>
	.case-detail-page {
		height: 100vh;
		background: #faf8f5;
		padding: 24rpx;
		box-sizing: border-box;
	}

	.hero-card,
	.compare-card,
	.info-card,
	.story-card {
		background: #ffffff;
		border-radius: 20rpx;
	}

	.hero-card {
		padding: 36rpx 32rpx 32rpx;
	}

	.hero-copy {
		margin-bottom: 28rpx;
	}

	.hero-tag,
	.hero-title,
	.hero-subtitle,
	.section-title,
	.info-line,
	.story-text {
		display: block;
	}

	.hero-tag {
		font-size: 22rpx;
		color: #d3ab72;
		font-weight: 500;
	}

	.hero-title {
		margin-top: 14rpx;
		font-size: 38rpx;
		font-weight: 700;
		line-height: 1.5;
		color: #5c483a;
	}

	.hero-subtitle {
		margin-top: 10rpx;
		font-size: 26rpx;
		color: #a09080;
	}

	.compare-card,
	.info-card,
	.story-card {
		padding: 28rpx;
		margin-top: 16rpx;
	}

	.compare-head {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.compare-grid {
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 16rpx;
	}

	.compare-item {
		position: relative;
		overflow: hidden;
		border-radius: 16rpx;
	}

	.compare-tip {
		font-size: 22rpx;
		color: #c0b5aa;
	}

	.compare-label {
		position: absolute;
		left: 12rpx;
		bottom: 12rpx;
		padding: 6rpx 14rpx;
		border-radius: 8rpx;
		font-size: 20rpx;
		color: #ffffff;
		background: rgba(92, 72, 58, 0.72);
	}

	.compare-label.after {
		background: rgba(211, 171, 114, 0.95);
	}

	.section-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #5c483a;
	}

	.info-line {
		margin-top: 14rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: #a09080;
	}

	.highlight-row {
		display: flex;
		gap: 12rpx;
		margin-top: 18rpx;
		flex-wrap: wrap;
	}

	.highlight-chip {
		padding: 8rpx 16rpx;
		border-radius: 8rpx;
		font-size: 22rpx;
		color: #d3ab72;
		background: #fdf6ec;
	}

	.story-text {
		margin-top: 16rpx;
		font-size: 26rpx;
		line-height: 1.8;
		color: #a09080;
	}
</style>