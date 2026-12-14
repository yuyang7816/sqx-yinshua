<template>
	<view class="page-shell" :class="{ 'is-wechat-browser': isWechatBrowser }">
		<view class="hero-card">
			<view>
				<text class="hero-eyebrow">{{ homeConfig.eyebrow || '限时福利' }}</text>
				<text class="hero-title">{{ homeConfig.title || '新人首次修复 0 元' }}</text>
				<text class="hero-desc">{{ homeConfig.desc || 'AI 算法深度还原，留住珍贵记忆' }}</text>
				<u-button text="立即体验" shape="circle" size="small" @click="openUploadPage(services[0])" />
			</view>
			<view class="hero-mark">
				<u-image src="/static/image/icon/jiaojuan.png" width="128rpx" height="128rpx" mode="aspectFit" />
			</view>
		</view>

		<view class="service-grid">
			<view v-for="item in services" :key="item.title" class="service-card" @click="openService(item)">
				<view class="service-top">
					<view class="service-icon" :style="{ background: item.bg }">
						<u-image v-if="isServiceImage(item)" :src="resolveServiceImage(item.image || item.icon)" width="48rpx"
							height="48rpx" mode="aspectFill" radius="12rpx" />
						<u-icon v-else :name="item.icon || 'photo'" :color="item.color" size="24" />
					</view>
				</view>
				<view class="service-body">
					<text class="service-title">{{ item.title }}</text>
					<text class="service-price">{{ item.price }}</text>
					<text class="service-desc">{{ item.desc }}</text>
				</view>
			</view>
			<view v-if="serviceLoaded && !services.length" class="empty-card empty-card-compact">
				<text class="empty-title">暂无可用服务</text>
				<text class="empty-desc">当前没有获取到修复服务，请稍后再试。</text>
			</view>
		</view>

		<view class="section-head">
			<text class="section-title">修复案例</text>
			<text v-if="homeConfig.caseMeta" class="section-meta">{{ homeConfig.caseMeta }}</text>
		</view>

		<view v-for="item in cases" :key="item.id || item.title" class="case-card" @click="openCase(item)">
			<view class="case-gallery">
				<view class="case-image-wrap">
					<u-image :src="item.beforeImage || item.filePath || '/static/logo.png'" width="100%" height="280rpx"
						mode="aspectFill" />
					<text class="case-tag">修复前</text>
				</view>
				<view class="case-image-wrap">
					<u-image :src="item.afterImage || item.resultFilePath || item.filePath || '/static/logo.png'" width="100%"
						height="280rpx" mode="aspectFill" />
					<text class="case-tag case-tag-after">修复后</text>
				</view>
			</view>
			<!-- <view v-if="item.reviewLabel" class="case-review-chip" :class="`is-${item.reviewLevel || 'satisfied'}`">
				{{ item.reviewLabel }}
			</view> -->
			<text v-if="item.title" class="case-quote">“{{ item.title }}”</text>
			<!-- <text v-if="item.subtitle" class="case-subtitle">{{ item.subtitle }}</text> -->
			<text class="case-preview-hint">点击查看并放大修复前后对比</text>
		</view>

		<view v-if="caseLoaded && !cases.length" class="empty-card">
			<text class="empty-title">暂无修复案例</text>
			<text class="empty-desc">用户评价经后台审核并推荐后，会展示在这里。</text>
		</view>

		<view class="vip-banner-wrap">
			<view class="vip-banner" @click="goVip">
				<view class="vip-left">
					<u-icon name="gift" color="#fff3da" size="28" />
					<view>
						<text class="vip-title">{{ vipBannerTitle }}</text>
						<text class="vip-desc">{{ vipBannerDesc }}</text>
					</view>
				</view>
				<u-icon name="arrow-right" color="#ffffff" size="20" />
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		onBeforeUnmount,
		computed,
		getCurrentInstance,
		onMounted,
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import {
		setSelectedService
	} from '@/common/serviceSelection.js'
	import config from '@/common/config.js'
	import {
		ensureLogin
	} from '@/common/authGuard.js'
	import {
		buildMonthlyVipBannerDesc,
		findMonthlyVipPlan,
		mapVipPlanItem
	} from '@/common/vipPlan.js'

	const {
		proxy
	} = getCurrentInstance()
	const services = ref([])
	const cases = ref([])
	const homeConfig = ref({})
	const vipInfo = ref({
		active: false,
		level: '普通会员'
	})
	const monthlyVipPlan = ref(null)
	const serviceLoaded = ref(false)
	const caseLoaded = ref(false)
	const isWechatBrowser = ref(false)
	const wechatViewportShift = ref('0px')
	let baseWechatViewportHeight = 0
	const vipBannerTitle = computed(() => vipInfo.value.active ? '尊享会员已开通' : (homeConfig.value.vipTitle || '开通会员享无限修复'))
	const vipBannerDesc = computed(() => {
		if (vipInfo.value.active) {
			return `当前已开通${vipInfo.value.level || '尊享会员'}，可畅享无限修复`
		}
		if (monthlyVipPlan.value) {
			return buildMonthlyVipBannerDesc(monthlyVipPlan.value)
		}
		return homeConfig.value.vipDesc || '开通会员享无限修复'
	})

	const isServiceImage = item => {
		const src = item?.image || item?.icon || ''
		return /^https?:\/\//.test(src) || src.startsWith('/')
	}

	const resolveServiceImage = url => {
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

	const resolveCaseImage = url => {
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

	const normalizeCaseItem = item => ({
		...item,
		caseType: item.caseType || (item.feedbackId ? 'feedback' : 'library'),
		beforeImage: resolveCaseImage(item.beforeImage || item.filePath),
		afterImage: resolveCaseImage(item.afterImage || item.resultFilePath || item.filePath),
		filePath: resolveCaseImage(item.filePath || item.beforeImage),
		resultFilePath: resolveCaseImage(item.resultFilePath || item.afterImage)
	})

	const refreshCases = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/home/cases', {})
			if (res.code === 0 && Array.isArray(res.data)) {
				cases.value = res.data.map(normalizeCaseItem)
			} else {
				cases.value = []
			}
		} catch (error) {
			cases.value = []
		} finally {
			caseLoaded.value = true
		}
	}

	const loadHomeData = async () => {
		try {
			const [serviceRes, configRes, planRes] = await Promise.all([
				proxy.$http.postJson('/app/photo/service/list', {}),
				proxy.$http.get('/app/photo/home/config', {}),
				proxy.$http.postJson('/app/vipPlan/list', {})
			])
			if (serviceRes.code === 0 && serviceRes.data) {
				const serviceItems = Array.isArray(serviceRes.data) ? serviceRes.data : (serviceRes.data.list || [])
				services.value = serviceItems.length ?
					serviceItems.map(item => ({
						...item,
						title: item.serviceName || item.title,
						desc: item.serviceDesc || item.desc,
						price: item.priceText || item.savePriceText || `¥${item.servicePrice || item.price}`,
						bg: item.bg || item.bgColor,
						image: item.icon || item.image
					})) : []
			} else {
				services.value = []
			}
			if (configRes.code === 0 && configRes.data) {
				homeConfig.value = configRes.data
			}
			if (planRes.code === 0 && Array.isArray(planRes.data)) {
				monthlyVipPlan.value = findMonthlyVipPlan(planRes.data.map(mapVipPlanItem))
			} else {
				monthlyVipPlan.value = null
			}
		} catch (error) {
			services.value = []
			monthlyVipPlan.value = null
			console.error('loadHomeData failed', error)
		} finally {
			serviceLoaded.value = true
		}
	}

	const syncVipInfo = async () => {
		const token = uni.getStorageSync('token')
		if (!token) {
			vipInfo.value = {
				active: false,
				level: '普通会员'
			}
			return
		}
		try {
			const res = await proxy.$http.get('/app/photo/user/dashboard', {})
			if (res.code === 0 && res.data) {
				vipInfo.value = {
					active: !!res.data.vipActive,
					level: res.data.vipLevel || '普通会员'
				}
			}
		} catch (error) {
			console.error('syncVipInfo failed', error)
		}
	}

	onShow(() => {
		loadHomeData()
		refreshCases()
		syncVipInfo()
	})

	const openUploadPage = service => {
		if (!ensureLogin('/pages/msg/msg')) {
			return
		}
		if (!service) {
			uni.showToast({
				title: '暂无可用服务',
				icon: 'none'
			})
			return
		}
		setSelectedService(service)
		uni.switchTab({
			url: '/pages/msg/msg'
		})
	}

	const goVip = () => {
		if (!ensureLogin('/package/user/vip')) {
			return
		}
		uni.navigateTo({
			url: '/package/user/vip'
		})
	}

	const openService = item => {
		openUploadPage(item)
	}

	const openCase = item => {
		if (item.id) {
			uni.navigateTo({
				url: `/package/case/detail?caseId=${item.id}&preview=compare`
			})
			return
		}
		uni.navigateTo({
			url: item.caseType === 'feedback' ?
				`/package/case/detail?recordId=${item.recordId}&feedbackId=${item.feedbackId}&preview=compare` :
				`/package/case/detail?recordId=${item.id}&preview=compare`
		})
	}

	const updateWechatViewportShift = () => {
		if (!isWechatBrowser.value || !window.visualViewport) {
			wechatViewportShift.value = '0px'
			return
		}

		const currentViewportBottom = window.visualViewport.height + window.visualViewport.offsetTop
		if (!baseWechatViewportHeight) {
			baseWechatViewportHeight = currentViewportBottom
		}

		const shift = Math.max(0, currentViewportBottom - baseWechatViewportHeight)
		wechatViewportShift.value = `${shift}px`
	}

	onMounted(() => {
		// 微信内置浏览器滚动时会重算 H5 底部可视区域，导致 fixed 元素与底部间距抖动。
		// #ifdef H5
		isWechatBrowser.value = /micromessenger/i.test(window.navigator.userAgent)
		if (isWechatBrowser.value) {
			updateWechatViewportShift()
			window.visualViewport?.addEventListener('resize', updateWechatViewportShift)
			window.visualViewport?.addEventListener('scroll', updateWechatViewportShift)
		}
		// #endif
	})

	onBeforeUnmount(() => {
		// #ifdef H5
		window.visualViewport?.removeEventListener('resize', updateWechatViewportShift)
		window.visualViewport?.removeEventListener('scroll', updateWechatViewportShift)
		// #endif
	})
</script>

<style lang="scss" scoped>
	.page-shell {
		--vip-banner-side-gap: 24rpx;
		--vip-banner-bottom-gap: 24rpx;
		--vip-banner-reserve-height: 160rpx;
		--vip-banner-tabbar-offset: var(--window-bottom, 0px);
		--vip-banner-bottom-offset: var(--vip-banner-tabbar-offset);
		--wechat-viewport-shift: v-bind(wechatViewportShift);
		background: linear-gradient(180deg, #f7f1e7 0%, #fbf8f3 38%, #f7f1e7 100%);
		padding: 0 20rpx;
		padding-bottom: calc(var(--vip-banner-reserve-height) + var(--vip-banner-bottom-offset));
		padding-bottom: calc(var(--vip-banner-reserve-height) + var(--vip-banner-bottom-offset) + constant(safe-area-inset-bottom));
		padding-bottom: calc(var(--vip-banner-reserve-height) + var(--vip-banner-bottom-offset) + env(safe-area-inset-bottom));
	}

	.page-shell.is-wechat-browser .vip-banner-wrap {
		transform: translateY(var(--wechat-viewport-shift));
	}

	.home-page {
		height: 100%;
		padding: 24rpx 24rpx 160rpx;
		box-sizing: border-box;
	}

	.vip-banner-wrap {
		position: fixed;
		left: 0;
		right: 0;
		bottom: var(--vip-banner-bottom-offset);
		z-index: 100;
		padding: 0 var(--vip-banner-side-gap) var(--vip-banner-bottom-gap);
		padding-bottom: calc(var(--vip-banner-bottom-gap) + constant(safe-area-inset-bottom));
		padding-bottom: calc(var(--vip-banner-bottom-gap) + env(safe-area-inset-bottom));
		background: linear-gradient(180deg, rgba(247, 241, 231, 0) 0%, rgba(247, 241, 231, 0.95) 40%, #f7f1e7 100%);
		pointer-events: none;
	}

	.vip-banner-wrap .vip-banner {
		pointer-events: auto;
	}

	.hero-card {
		position: relative;
		display: flex;
		justify-content: space-between;
		align-items: flex-end;
		padding: 34rpx 32rpx;
		border-radius: 34rpx;
		background: linear-gradient(135deg, #d8b684 0%, #caa36a 100%);
		color: #ffffff;
		box-shadow: 0 20rpx 44rpx rgba(187, 150, 98, 0.18);
		overflow: hidden;
	}

	.hero-card::before {
		content: '';
		position: absolute;
		right: -48rpx;
		top: -62rpx;
		width: 220rpx;
		height: 220rpx;
		border-radius: 110rpx;
		background: radial-gradient(circle, rgba(255, 245, 226, 0.34) 0%, rgba(255, 245, 226, 0) 72%);
		pointer-events: none;
	}

	.hero-card::after {
		content: '';
		position: absolute;
		left: 28rpx;
		right: 28rpx;
		bottom: 0;
		height: 64rpx;
		// background: linear-gradient(180deg, rgba(255, 245, 230, 0) 0%, rgba(255, 245, 230, 0.24) 100%);
		pointer-events: none;
	}

	.hero-eyebrow,
	.hero-title,
	.hero-desc {
		display: block;
	}

	.hero-eyebrow {
		font-size: 26rpx;
		opacity: 0.9;
	}

	.hero-title {
		margin-top: 12rpx;
		font-size: 44rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.hero-desc {
		margin: 14rpx 0 22rpx;
		font-size: 24rpx;
		opacity: 0.92;
		max-width: 360rpx;
		line-height: 1.7;
	}

	.hero-mark {
		width: 156rpx;
		height: 156rpx;
		border-radius: 78rpx;
		background: linear-gradient(180deg, rgba(255, 255, 255, 0.18) 0%, rgba(255, 255, 255, 0.08) 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		border: 2rpx solid rgba(255, 255, 255, 0.16);
	}

	.service-grid {
		position: relative;
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 16rpx;
		margin-top: 24rpx;
		padding: 26rpx 16rpx 0;
		z-index: 2;
	}

	.service-grid::before {
		content: '';
		position: absolute;
		left: 0;
		right: 0;
		top: 0;
		height: 92rpx;
		border-radius: 28rpx 28rpx 0 0;
		background: linear-gradient(180deg, rgba(255, 252, 246, 0.94) 0%, rgba(255, 252, 246, 0) 100%);
		pointer-events: none;
		z-index: -1;
	}

	.service-card {
		padding: 20rpx;
		background: rgba(255, 255, 255, 0.92);
		border-radius: 28rpx;
		box-shadow: 0 12rpx 24rpx rgba(119, 95, 66, 0.05);
		border: 1px solid rgba(236, 224, 206, 0.9);
		backdrop-filter: blur(10rpx);
		transition: transform 0.2s ease, box-shadow 0.2s ease;
	}

	.service-card:active {
		transform: translateY(2rpx) scale(0.98);
		box-shadow: 0 6rpx 14rpx rgba(119, 95, 66, 0.08);
	}

	.service-top {
		display: flex;
		justify-content: center;
		align-items: center;
	}

	.service-body {
		margin-top: 18rpx;
	}

	.service-icon {
		width: 64rpx;
		height: 64rpx;
		border-radius: 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.55);
	}

	.service-title,
	.service-price,
	.service-desc {
		display: block;
	}

	.service-title {
		font-size: 28rpx;
		font-weight: 700;
		color: #5b4739;
		line-height: 1.3;
		text-align: center;
		padding-bottom: 15rpx;
	}

	.service-price {
		padding: 8rpx 16rpx;
		border-radius: 999rpx;
		background: #f5e6cd;
		color: #b88445;
		font-size: 22rpx;
		font-weight: 700;
		line-height: 1;
		width: max-content;
		margin: auto;
	}

	.service-desc {
		margin-top: 10rpx;
		font-size: 22rpx;
		line-height: 1.55;
		color: #958271;
		text-align: center;
	}

	.section-head {
		display: flex;
		justify-content: space-between;
		align-items: flex-end;
		margin: 20rpx 4rpx 26rpx;
		padding-top: 20rpx;
		position: relative;
	}

	// .section-head::before {
	// 	content: '';
	// 	position: absolute;
	// 	left: 0;
	// 	top: 0;
	// 	width: 132rpx;
	// 	height: 8rpx;
	// 	border-radius: 999rpx;
	// 	background: linear-gradient(90deg, rgba(210, 173, 119, 0.95) 0%, rgba(210, 173, 119, 0.18) 100%);
	// }

	.section-title {
		font-size: 32rpx;
		font-weight: 500;
		color: #5a4537;
		letter-spacing: 1rpx;
	}

	.section-meta {
		padding: 10rpx 18rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		color: #9d835f;
		background: rgba(255, 255, 255, 0.86);
		border: 1px solid rgba(225, 208, 183, 0.9);
		box-shadow: 0 8rpx 20rpx rgba(119, 95, 66, 0.05);
	}

	.empty-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 44rpx 32rpx;
		border-radius: 30rpx;
		background: rgba(255, 255, 255, 0.88);
		border: 1px solid rgba(236, 224, 206, 0.9);
		box-shadow: 0 14rpx 26rpx rgba(119, 95, 66, 0.06);
		text-align: center;
	}

	.empty-card-compact {
		grid-column: 1 / -1;
		margin-top: 8rpx;
	}

	.empty-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.empty-desc {
		margin-top: 12rpx;
		font-size: 22rpx;
		line-height: 1.6;
		color: #9a8674;
	}

	.case-card {
		position: relative;
		padding: 20rpx;
		margin-bottom: 28rpx;
		background: linear-gradient(180deg, #fffdf9 0%, #ffffff 100%);
		border-radius: 34rpx;
		box-shadow: 0 24rpx 40rpx rgba(119, 95, 66, 0.08);
		border: 1px solid rgba(239, 227, 210, 0.9);
		overflow: hidden;
		transition: transform 0.2s ease, box-shadow 0.2s ease;
	}

	.case-card:active {
		transform: translateY(2rpx) scale(0.99);
		box-shadow: 0 14rpx 24rpx rgba(119, 95, 66, 0.1);
	}

	.case-preview-hint {
		display: block;
		margin-top: 16rpx;
		font-size: 22rpx;
		color: #c09357;
		text-align: center;
	}

	.case-quote {
		display: block;
		margin-top: 20rpx;
		font-size: 26rpx;
		line-height: 1.6;
		color: #8f8070;
		font-style: italic;
		text-align: center;
	}

	.case-subtitle {
		display: block;
		margin-top: 12rpx;
		font-size: 23rpx;
		line-height: 1.6;
		color: #9f8a73;
		text-align: center;
	}

	.case-review-chip {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		min-width: 108rpx;
		padding: 10rpx 22rpx;
		margin: 18rpx auto 0;
		border-radius: 999rpx;
		font-size: 22rpx;
		font-weight: 600;
		color: #7d5a2d;
		background: #f7e5bf;
	}

	.case-review-chip.is-okay {
		color: #7d6544;
		background: #efe2cc;
	}

	.case-review-chip.is-unsatisfied {
		color: #9a5a45;
		background: #f5ddd4;
	}

	.case-card::before {
		content: '';
		position: absolute;
		right: -36rpx;
		top: -34rpx;
		width: 180rpx;
		height: 180rpx;
		border-radius: 90rpx;
		background: radial-gradient(circle, rgba(230, 207, 171, 0.32) 0%, rgba(230, 207, 171, 0) 72%);
		pointer-events: none;
	}

	.case-gallery {
		position: relative;
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 18rpx;
		// padding: 10rpx;
		// border-radius: 28rpx;
		// background: linear-gradient(135deg, #f5efe5 0%, #fbf7f1 100%);
	}

	.case-image-wrap {
		position: relative;
		overflow: hidden;
		border-radius: 24rpx;
		background: #f1ede6;
		box-shadow: 0 12rpx 22rpx rgba(112, 92, 66, 0.08);
		border: 1px solid rgba(255, 255, 255, 0.72);
	}

	.case-tag {
		position: absolute;
		top: 16rpx;
		left: 16rpx;
		padding: 8rpx 18rpx;
		border-radius: 999rpx;
		background: rgba(72, 60, 49, 0.72);
		color: #ffffff;
		font-size: 22rpx;
		backdrop-filter: blur(8rpx);
	}

	.case-tag-after {
		background: rgba(213, 176, 121, 0.92);
	}

	.case-copy {
		position: relative;
		margin-top: 18rpx;
		padding: 24rpx 24rpx 26rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #5d4b40 0%, #715d50 100%);
		box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.08);
	}

	.case-copy::before {
		content: '';
		position: absolute;
		left: 24rpx;
		top: 18rpx;
		width: 46rpx;
		height: 4rpx;
		border-radius: 4rpx;
		background: rgba(255, 236, 208, 0.9);
	}

	.case-copy-head {
		display: flex;
		flex-direction: column;
		gap: 12rpx;
	}

	.case-title-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.case-title {
		font-size: 30rpx;
		font-weight: 700;
		color: #fff8ee;
		letter-spacing: 0.5rpx;
	}

	.case-badge {
		padding: 6rpx 16rpx;
		border-radius: 999rpx;
		background: rgba(255, 236, 208, 0.18);
		color: #ffecd0;
		font-size: 20rpx;
		letter-spacing: 1rpx;
	}

	.case-meta {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
	}

	.case-meta-item {
		font-size: 20rpx;
		color: rgba(255, 248, 238, 0.72);
	}

	.case-quote {
		display: block;
		margin-top: 18rpx;
		font-size: 26rpx;
		line-height: 1.7;
		// color: rgba(255, 248, 238, 0.92);
		text-align: left;
		letter-spacing: 0.5rpx;
	}

	.case-stats {
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 12rpx;
		margin-top: 20rpx;
		padding-top: 20rpx;
		border-top: 1px solid rgba(255, 236, 208, 0.18);
	}

	.case-stat {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 4rpx;
	}

	.case-stat-value {
		font-size: 28rpx;
		font-weight: 700;
		color: #ffecd0;
	}

	.case-stat-label {
		font-size: 20rpx;
		color: rgba(255, 248, 238, 0.7);
	}

	.vip-banner {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 28rpx 30rpx;
		border-radius: 30rpx;
		background: linear-gradient(135deg, #d6b27a 0%, #c69d60 100%);
		box-shadow: 0 20rpx 40rpx rgba(187, 150, 98, 0.18);
		transition: transform 0.2s ease, box-shadow 0.2s ease;
	}

	.vip-banner:active {
		transform: translateY(2rpx) scale(0.99);
		box-shadow: 0 12rpx 24rpx rgba(187, 150, 98, 0.2);
	}

	.vip-left {
		display: flex;
		align-items: center;
		gap: 18rpx;
	}

	.vip-title,
	.vip-desc {
		display: block;
		color: #ffffff;
	}

	.vip-title {
		font-size: 30rpx;
		font-weight: 600;
	}

	.vip-desc {
		margin-top: 6rpx;
		font-size: 22rpx;
		opacity: 0.92;
	}

	@media screen and (max-width: 375px) {
		.page-shell {
			--vip-banner-side-gap: 20rpx;
			--vip-banner-reserve-height: 208rpx;
		}

		.vip-banner-wrap {
			padding-top: 12rpx;
		}

		.hero-card {
			padding: 30rpx 28rpx;
			border-radius: 30rpx;
		}

		.hero-title {
			font-size: 40rpx;
		}

		.hero-desc {
			max-width: 320rpx;
			font-size: 22rpx;
		}

		.hero-mark {
			width: 136rpx;
			height: 136rpx;
		}

		.service-grid {
			gap: 14rpx;
			margin-top: 20rpx;
			padding: 22rpx 12rpx 0;
		}

		.service-card {
			padding: 18rpx;
			border-radius: 24rpx;
		}

		.service-icon {
			width: 58rpx;
			height: 58rpx;
		}

		.service-title {
			font-size: 26rpx;
		}

		.service-desc,
		.service-price,
		.section-meta,
		.vip-desc {
			font-size: 20rpx;
		}

		.section-head {
			margin-top: 50rpx;
		}

		.section-title {
			font-size: 38rpx;
		}

		.case-card {
			padding: 18rpx;
			border-radius: 28rpx;
		}

		.case-gallery {
			gap: 14rpx;
			padding: 8rpx;
		}

		.case-image-wrap {
			border-radius: 20rpx;
		}

		.case-tag {
			top: 12rpx;
			left: 12rpx;
			padding: 6rpx 14rpx;
			font-size: 20rpx;
		}

		.case-copy {
			padding: 22rpx 20rpx 24rpx;
		}

		.case-copy::before {
			left: 20rpx;
		}

		.case-title {
			font-size: 28rpx;
		}

		.case-meta {
			gap: 12rpx;
		}

		.case-meta-item {
			font-size: 18rpx;
		}

		.case-quote {
			font-size: 24rpx;
			line-height: 1.65;
		}

		.case-stats {
			gap: 10rpx;
			margin-top: 16rpx;
			padding-top: 16rpx;
		}

		.case-stat-value {
			font-size: 26rpx;
		}

		.case-stat-label {
			font-size: 18rpx;
		}

		.vip-banner {
			padding: 24rpx 24rpx;
			border-radius: 26rpx;
		}

		.vip-title {
			font-size: 28rpx;
		}
	}
</style>
