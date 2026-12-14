<template>
	<view class="invite-page">
		<!-- 累计邀请数据 -->
		<view class="invite-stats-section">
			<view class="invite-stat-card" @click="goInviteFriends">
				<view class="stat-main">
					<text class="stat-num">{{ inviteInfo.count }}</text>
					<text class="stat-unit">人</text>
				</view>
				<text class="stat-label">累计邀请</text>
				<view class="stat-arrow">
					<u-icon name="arrow-right" color="#d5b98d" size="14" />
				</view>
			</view>
		</view>
		<!-- 顶部邀请海报 - 接口返回的静态图片 -->
		<view class="poster-section">
			<view class="poster-image-wrap" @click="previewInvitePoster">
				<image class="poster-image" :src="invitePosterDisplayUrl" mode="widthFix" />
				<view v-if="!invitePosterUrl" class="poster-placeholder">
					<view class="poster-placeholder-icon"></view>
					<text class="poster-placeholder-text">邀请海报加载中</text>
				</view>
			</view>
		</view>


		<!-- 操作按钮 -->
		<view class="action-panel">
			<u-button text="分享给好友" shape="circle" color="#d5b98d" @click="openSharePopup" />
			<u-button text="生成分享海报" shape="circle" plain color="#d5b98d" @click="generatePoster" />
		</view>

		<!-- 邀请说明 -->
		<view class="rules-card">
			<view class="card-header">
				<view class="card-header-icon icon-rules"></view>
				<text class="card-header-title">邀请说明</text>
			</view>
			<view class="rules-body">
				<view v-for="item in inviteRules" :key="item" class="rule-row">
					<view class="rule-dot"></view>
					<text class="rule-text">{{ item }}</text>
				</view>
			</view>
		</view>

		<!-- 生成的分享海报预览 -->
		<!-- <view v-if="posterTempFilePath" class="share-poster-preview" @click="previewPoster">
			<view class="share-poster-head">
				<text class="share-poster-title">已生成分享海报</text>
				<text class="share-poster-tip">点击预览</text>
			</view>
			<image class="share-poster-image" :src="posterTempFilePath" mode="widthFix" />
		</view> -->

		<!-- 分享弹窗 -->
		<!-- #ifndef MP-WEIXIN -->
		<up-popup :show="sharePopupShow" mode="center" round="24" bgColor="#FFFFFF" :customStyle="sharePopupStyle"
			:safeAreaInsetBottom="false" :closeOnClickOverlay="true" @close="closeSharePopup">
		<!-- #endif -->
			<!-- #ifdef MP-WEIXIN -->
			<up-popup :show="sharePopupShow" mode="bottom" round="24" bgColor="#FFFFFF" :customStyle="sharePopupStyle"
				:safeAreaInsetBottom="false" :closeOnClickOverlay="true" @close="closeSharePopup">
			<!-- #endif -->
				<view class="share-popup">
					<text class="share-popup-title">分享给好友</text>
					<text class="share-popup-desc">{{ sharePopupDesc }}</text>
					<view class="share-popup-block">
						<text class="share-popup-label">邀请语</text>
						<text class="share-popup-content">{{ inviteCopywriting }}</text>
					</view>
					<view class="share-popup-block">
						<text class="share-popup-label">邀请码</text>
						<text class="share-popup-content">{{ userInfo.inviteCode || '加载中...' }}</text>
					</view>
					<view class="share-popup-actions">
						<u-button text="复制邀请内容" shape="circle" plain color="#d5b98d" @click="copyShareContent" />
						<!-- #ifdef MP-WEIXIN -->
						<button class="share-popup-mp-btn" open-type="share">转发给微信好友</button>
						<!-- #endif -->
					</view>
				</view>
			</up-popup>

			<!-- 海报弹窗 -->
			<up-popup :show="posterPopupShow" mode="center" round="24" bgColor="#FFFFFF" :customStyle="posterPopupStyle"
				:safeAreaInsetBottom="false" :closeOnClickOverlay="true" @close="closePosterPopup">
				<view class="poster-popup">
					<text class="poster-popup-title">{{ posterPopupTitle }}</text>
					<text class="poster-popup-desc">{{ posterPopupDesc }}</text>
					<image v-if="posterTempFilePath" class="poster-popup-image" :src="posterTempFilePath" mode="widthFix"
						@click="previewPoster" />
					<u-button text="我知道了" shape="circle" plain color="#d5b98d" customStyle="margin-top: 18rpx;"
						@click="closePosterPopup" />
				</view>
			</up-popup>

			<canvas canvas-id="invitePosterCanvas" class="poster-canvas" />
			<canvas canvas-id="inviteQrCanvas" class="poster-canvas" />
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
		onShareAppMessage,
		onShareTimeline,
		onShow
	} from '@dcloudio/uni-app'
	import {
		buildInviteLink,
		buildMiniProgramSharePath,
		buildShareContent
	} from '@/common/invite.js'
	import {
		downloadRemoteImage,
		toAbsoluteImageUrl
	} from '@/common/imageProxy.js'
	import {
		getRuntimePlatform
	} from '@/common/platform.js'
	import QRCode from '@/uni_modules/uview-plus/components/u-qrcode/qrcode.js'

	const {
		proxy
	} = getCurrentInstance()

	const defaultInviteRules = []
	const inviteRules = ref([])

	const inviteInfo = ref({
		count: 0,
		rewardTimes: 0,
		shareText: ''
	})
	const inviteConfig = ref({
		posterUrl: '',
		shareText: '',
		inviteRules: []
	})
	// 接口返回的邀请海报图片URL
	const invitePosterUrl = ref('')
	// 当前登录用户信息
	const userInfo = ref({
		avatar: '',
		nickname: '',
		inviteCode: ''
	})
	const resultId = ref('')
	const posterTempFilePath = ref('')
	const sharePopupShow = ref(false)
	const posterPopupShow = ref(false)
	const posterPopupTitle = ref('海报已生成')
	const posterPopupDesc = ref('')
	const sharePopupStyle = {
		width: '620rpx',
		maxWidth: '86vw',
		height: 'auto',
		maxHeight: '76vh',
		overflow: 'hidden',
		flex: 'none',
		alignSelf: 'center',
		backgroundColor: '#FFFFFF',
		boxSizing: 'border-box',
	}
	const posterPopupStyle = {
		width: '580rpx',
		maxWidth: '86vw',
		height: 'auto',
		maxHeight: '80vh',
		overflow: 'hidden',
		flex: 'none',
		alignSelf: 'center',
		backgroundColor: '#FFFFFF',
		boxSizing: 'border-box',
	}
	const generating = ref(false)
	const resultInfo = ref({
		title: '老照片修复作品',
		serviceTitle: '老照片修复'
	})

	const redirectUrl = computed(() => `/package/repair/invite?resultId=${resultId.value}`)

	const invitePosterDisplayUrl = computed(() => toAbsoluteImageUrl(invitePosterUrl.value) || '/static/logo.png')

	const inviteShareText = computed(() => {
		return inviteInfo.value.shareText || inviteConfig.value.shareText || ''
	})

	const inviteCopywriting = computed(() => {
		if (inviteShareText.value) {
			return inviteShareText.value
		}
		return '邀请你一起体验 AI 老照片修复'
	})
	const inviteShareContent = computed(() => buildShareContent({
		copywriting: inviteCopywriting.value,
		inviteCode: userInfo.value.inviteCode,
		platform: getRuntimePlatform()
	}))

	const inviteLink = computed(() => inviteShareContent.value.inviteLink)

	const sharePopupDesc = computed(() => {
		const firstRule = inviteRules.value.find(item => String(item || '').trim())
		return firstRule || '复制邀请内容后发送给好友，好友注册并填写邀请码即可。'
	})

	const sharePayload = computed(() => ({
		title: inviteShareText.value || 'AI 老照片修复，邀请你一起体验时光修复',
		path: buildMiniProgramSharePath(userInfo.value.inviteCode),
		query: `inviteCode=${encodeURIComponent(userInfo.value.inviteCode || '')}`,
		imageUrl: invitePosterDisplayUrl.value || '/static/logo.png'
	}))

	const goInviteFriends = () => {
		uni.navigateTo({
			url: '/package/user/invite-friends'
		})
	}

	// 获取用户信息（头像、昵称、邀请码）
	const syncUserInfo = async () => {
		try {
			// 优先从本地存储获取
			const localUser = uni.getStorageSync('userInfo') || {}
			if (localUser && Object.keys(localUser).length) {
				userInfo.value = {
					avatar: localUser.avatar || localUser.headImg || '',
					nickname: localUser.nickname || localUser.nickName || localUser.userName || localUser.name || '',
					inviteCode: localUser.inviteCode || localUser.invitationCode || ''
				}
			}
			// 从接口获取最新信息
			const res = await proxy.$http.get('/app/base/user/info', {})
			if (res.code === 0 && res.data) {
				userInfo.value = {
					avatar: res.data.avatar || userInfo.value.avatar,
					nickname: res.data.userName || res.data.nickname || res.data.nickName || userInfo.value.nickname,
					inviteCode: res.data.invitationCode || userInfo.value.inviteCode
				}
				// 更新本地存储
				uni.setStorageSync('userInfo', {
					...localUser,
					avatar: userInfo.value.avatar,
					userName: userInfo.value.nickname,
					nickname: userInfo.value.nickname,
					invitationCode: userInfo.value.inviteCode,
					inviteCode: userInfo.value.inviteCode
				})
			}
		} catch (error) {
			console.error('syncUserInfo failed', error)
		}
	}

	const applyInviteConfig = (data = {}) => {
		if (!data) {
			return
		}
		if (data.shareText) {
			inviteConfig.value.shareText = data.shareText
			inviteInfo.value.shareText = data.shareText
		}
		const posterUrl = data.posterUrl || data.invitePosterUrl
		if (posterUrl) {
			inviteConfig.value.posterUrl = posterUrl
			invitePosterUrl.value = posterUrl
		}
		if (Array.isArray(data.inviteRules) && data.inviteRules.length) {
			const rules = data.inviteRules.filter(item => String(item || '').trim())
			if (rules.length) {
				inviteConfig.value.inviteRules = rules
				inviteRules.value = rules
			}
		}
	}

	const loadInviteConfig = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/content/get', {
				configCode: 'invite_config'
			})
			if (res.code === 0 && res.data) {
				applyInviteConfig(res.data)
			}
		} catch (error) {
			console.error('loadInviteConfig failed', error)
		}
	}

	const syncInviteInfo = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/invite/info', {})
			if (res.code === 0 && res.data) {
				inviteInfo.value = {
					...inviteInfo.value,
					...res.data
				}
				applyInviteConfig(res.data)
				if (res.data.inviteCode) {
					userInfo.value.inviteCode = res.data.inviteCode
				}
			}
		} catch (error) {
			console.error('syncInviteInfo failed', error)
		}
	}

	const ensureLogin = () => {
		if (uni.getStorageSync('token')) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent(redirectUrl.value)}`
		})
		return false
	}

	const loadResultInfo = async () => {
		if (!resultId.value) {
			return
		}
		try {
			const res = await proxy.$http.postJson('/app/photo/repair/recordInfo', {
				id: Number(resultId.value)
			})
			if (res.code === 0 && res.data) {
				resultInfo.value = {
					title: res.data.title || '老照片修复作品',
					serviceTitle: res.data.serviceTitle || '老照片修复'
				}
			}
		} catch (error) {
			console.error('loadResultInfo failed', error)
		}
	}

	const openSharePopup = () => {
		if (!ensureLogin()) {
			return
		}
		if (!userInfo.value.inviteCode) {
			uni.showToast({
				title: '邀请码加载中，请稍后重试',
				icon: 'none'
			})
			return
		}
		sharePopupShow.value = true
	}

	const closeSharePopup = () => {
		sharePopupShow.value = false
	}

	const copyShareContent = () => {
		uni.setClipboardData({
			data: inviteShareContent.value.text,
			success: () => {
				uni.showToast({
					title: '邀请内容已复制，请发送给好友',
					icon: 'none'
				})
			}
		})
	}

	const createInviteQrImage = (text) => new Promise((resolve) => {
		if (!text) {
			resolve('')
			return
		}
		const qrCtx = uni.createCanvasContext('inviteQrCanvas')
		new QRCode({
			canvasId: 'inviteQrCanvas',
			ctx: qrCtx,
			vuectx: proxy,
			text,
			size: 120,
			usingComponents: false,
			showLoading: false,
			cbResult: tempFilePath => resolve(tempFilePath || '')
		})
	})

	const drawInviteQrOnPoster = (ctx, text, x, y, size) => new Promise((resolve) => {
		if (!text) {
			resolve(false)
			return
		}
		ctx.save()
		ctx.translate(x, y)
		new QRCode({
			canvasId: 'invitePosterCanvas',
			ctx,
			vuectx: proxy,
			text,
			size,
			usingComponents: false,
			showLoading: false,
			cbResult: () => {
				ctx.restore()
				resolve(true)
			}
		})
	})

	// 下载网络图片为本地路径（canvas绘制需要）
	const downloadImage = downloadRemoteImage

	const drawPoster = async () => {
		const canvasWidth = 600
		const canvasHeight = 960
		const ctx = uni.createCanvasContext('invitePosterCanvas')

		// 先绘制白色背景
		ctx.setFillStyle('#ffffff')
		ctx.fillRect(0, 0, canvasWidth, canvasHeight)

		// 绘制邀请海报背景图（接口返回的图片）
		if (invitePosterDisplayUrl.value) {
			try {
				const posterPath = await downloadImage(invitePosterDisplayUrl.value)
				if (posterPath) {
					ctx.drawImage(posterPath, 0, 0, canvasWidth, 700)
				}
			} catch (e) {
				console.error('绘制邀请海报背景失败', e)
			}
		}

		// 绘制底部用户信息区域
		ctx.setFillStyle('#f7f4ef')
		ctx.fillRect(0, 700, canvasWidth, 260)

		// 绘制用户名
		ctx.setFillStyle('#5a4638')
		ctx.setFontSize(28)
		ctx.fillText(userInfo.value.nickname || 'AI修复用户', 60, 790)

		// 绘制邀请码
		ctx.setFillStyle('#9a8d7d')
		ctx.setFontSize(22)
		ctx.fillText(`邀请码：${userInfo.value.inviteCode || '------'}`, 60, 830)

		// 绘制二维码（邀请链接）
		try {
			const inviteQrText = buildInviteLink(userInfo.value.inviteCode)
			// #ifdef H5
			await drawInviteQrOnPoster(ctx, inviteQrText, 440, 740, 120)
			// #endif
			// #ifndef H5
			const qrPath = await createInviteQrImage(inviteQrText)
			if (qrPath) {
				ctx.drawImage(qrPath, 440, 740, 120, 120)
			}
			// #endif
		} catch (e) {
			console.error('绘制二维码失败', e)
		}

		// 绘制底部提示文字
		ctx.setFillStyle('#d5b98d')
		ctx.setFontSize(18)
		ctx.fillText('扫码体验 AI 时光修复', 60, 920)

		return new Promise((resolve, reject) => {
			ctx.draw(false, () => {
				setTimeout(() => {
					uni.canvasToTempFilePath({
						canvasId: 'invitePosterCanvas',
						success: res => resolve(res.tempFilePath),
						fail: reject
					})
				}, 200)
			})
		})
	}

	// 预览顶部邀请海报
	const previewInvitePoster = () => {
		if (!invitePosterDisplayUrl.value) {
			return
		}
		uni.previewImage({
			urls: [invitePosterDisplayUrl.value],
			current: invitePosterDisplayUrl.value
		})
	}

	const previewPoster = () => {
		if (!posterTempFilePath.value) {
			return
		}
		posterPopupShow.value = false
		uni.previewImage({
			urls: [posterTempFilePath.value],
			current: posterTempFilePath.value
		})
	}

	const openPosterPopup = (title, desc) => {
		posterPopupTitle.value = title
		posterPopupDesc.value = desc
		posterPopupShow.value = true
	}

	const closePosterPopup = () => {
		posterPopupShow.value = false
	}

	const handlePosterSaveFail = async tempFilePath => {
		posterTempFilePath.value = tempFilePath
		openPosterPopup('海报已生成', '当前平台暂不支持直接保存，可预览海报并继续分享。好友扫码注册后邀请才会成功。')
	}

	const savePoster = tempFilePath => {
		uni.saveImageToPhotosAlbum({
			filePath: tempFilePath,
			success: async () => {
				posterTempFilePath.value = tempFilePath
				openPosterPopup('海报已保存到相册', '海报已经保存到系统相册，好友扫码注册并填写邀请码后邀请才会成功。')
			},
			fail: () => {
				handlePosterSaveFail(tempFilePath)
			}
		})
	}

	const generatePoster = async () => {
		if (!ensureLogin() || generating.value) {
			return
		}
		generating.value = true
		uni.showLoading({
			title: '海报生成中',
			mask: true
		})
		try {
			const tempFilePath = await drawPoster()
			savePoster(tempFilePath)
		} catch (error) {
			console.error('generatePoster failed', error)
			uni.showToast({
				title: '海报生成失败，请稍后重试',
				icon: 'none'
			})
		} finally {
			generating.value = false
			uni.hideLoading()
		}
	}

	onShareAppMessage(() => ({
		title: sharePayload.value.title,
		path: sharePayload.value.path,
		imageUrl: sharePayload.value.imageUrl
	}))
	onShareTimeline(() => ({
		title: sharePayload.value.title,
		query: sharePayload.value.query,
		imageUrl: sharePayload.value.imageUrl
	}))

	onLoad(option => {
		resultId.value = option.resultId || ''
		loadInviteConfig()
		if (!ensureLogin()) {
			return
		}
		loadResultInfo()
		syncUserInfo()
		syncInviteInfo()
	})

	onShow(() => {
		loadInviteConfig()
		if (!uni.getStorageSync('token')) {
			return
		}
		loadResultInfo()
		syncUserInfo()
		syncInviteInfo()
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
	$brown: #5a4638;
	$brown-light: #7a6b5d;
	$success: #7eb89a;

	// ==================== 页面容器 ====================
	.invite-page {
		// min-height: 100vh;
		background: $bg;
		padding: 24rpx 32rpx 52rpx;
		box-sizing: border-box;
	}

	// ==================== 顶部邀请海报 - 接口图片 ====================
	.poster-section {
		margin-bottom: 32rpx;
	}

	.poster-image-wrap {
		position: relative;
		width: 100%;
		border-radius: 24rpx;
		overflow: hidden;
		background: $white;
		box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.05);
	}

	.poster-image {
		width: 100%;
		display: block;
		border-radius: 24rpx;
	}

	.poster-placeholder {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 20rpx;
		background: linear-gradient(135deg, #f8f1e8 0%, #efe6d8 100%);
	}

	.poster-placeholder-icon {
		width: 80rpx;
		height: 80rpx;
		border-radius: 20rpx;
		background: rgba(213, 185, 141, 0.2);
		position: relative;

		&::after {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -55%);
			width: 32rpx;
			height: 24rpx;
			border: 3rpx solid $primary;
			border-radius: 4rpx;
		}

		&::before {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-30%, -70%);
			width: 10rpx;
			height: 10rpx;
			border-radius: 50%;
			background: $primary;
			z-index: 1;
		}
	}

	.poster-placeholder-text {
		font-size: 26rpx;
		color: $primary-dark;
	}

	// ==================== 累计邀请数据 ====================
	.invite-stats-section {
		margin-bottom: 32rpx;
	}

	.invite-stat-card {
		background: $white;
		border-radius: 20rpx;
		padding: 10rpx 32rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 8rpx;
		position: relative;
	}

	.stat-main {
		display: flex;
		align-items: baseline;
		gap: 6rpx;
	}

	.stat-num {
		font-size: 50rpx;
		font-weight: 700;
		color: $brown;
		line-height: 1;
	}

	.stat-unit {
		font-size: 28rpx;
		color: $text-sub;
	}

	.stat-label {
		font-size: 24rpx;
		color: $text-sub;
	}

	.stat-arrow {
		position: absolute;
		right: 28rpx;
		top: 50%;
		transform: translateY(-50%);
	}

	// ==================== 操作按钮 ====================
	.action-panel {
		display: flex;
		gap: 20rpx;
		margin-bottom: 32rpx;
	}

	// ==================== 邀请说明 ====================
	.rules-card {
		background: $white;
		border-radius: 20rpx;
		padding: 28rpx 32rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		margin-bottom: 24rpx;
	}

	.card-header {
		display: flex;
		align-items: center;
		gap: 14rpx;
		margin-bottom: 24rpx;
	}

	.card-header-icon {
		width: 36rpx;
		height: 36rpx;
		border-radius: 10rpx;
		position: relative;
		flex-shrink: 0;

		&.icon-rules {
			background: rgba(126, 184, 154, 0.15);

			&::after {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				width: 4rpx;
				height: 14rpx;
				background: $success;
				border-radius: 2rpx;
			}

			&::before {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%) rotate(90deg);
				width: 4rpx;
				height: 14rpx;
				background: $success;
				border-radius: 2rpx;
			}
		}
	}

	.card-header-title {
		font-size: 28rpx;
		font-weight: 600;
		color: $brown;
	}

	.rules-body {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.rule-row {
		display: flex;
		align-items: flex-start;
		gap: 14rpx;
	}

	.rule-dot {
		width: 8rpx;
		height: 8rpx;
		border-radius: 50%;
		background: $primary;
		margin-top: 10rpx;
		flex-shrink: 0;
	}

	.rule-text {
		font-size: 26rpx;
		color: $brown-light;
		line-height: 1.6;
		flex: 1;
	}

	// ==================== 生成的分享海报预览 ====================
	.share-poster-preview {
		background: $white;
		border-radius: 20rpx;
		padding: 28rpx 32rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
	}

	.share-poster-head {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 16rpx;
	}

	.share-poster-title {
		font-size: 28rpx;
		font-weight: 600;
		color: $brown;
	}

	.share-poster-tip {
		font-size: 22rpx;
		color: $primary-dark;
	}

	.share-poster-image {
		width: 100%;
		border-radius: 16rpx;
		overflow: hidden;
	}

	// ==================== 海报弹窗 ====================
	.poster-canvas {
		position: fixed;
		left: -2000px;
		top: -2000px;
		width: 600px;
		height: 960px;
		pointer-events: none;
	}

	.poster-popup {
		width: 100%;
		max-height: 80vh;
		padding: 42rpx 34rpx 34rpx;
		box-sizing: border-box;
		overflow-y: auto;
	}

	.poster-popup-title {
		display: block;
		text-align: center;
		font-size: 34rpx;
		font-weight: 700;
		color: $brown;
	}

	.poster-popup-desc {
		display: block;
		text-align: center;
		margin: 18rpx 0 30rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: $brown-light;
	}

	.poster-popup-image {
		width: 100%;
		max-height: 720rpx;
		border-radius: 20rpx;
		overflow: hidden;
		background: $bg;
	}

	.share-popup {
		width: 100%;
		max-height: 76vh;
		padding: 42rpx 34rpx 34rpx;
		box-sizing: border-box;
		overflow-y: auto;
	}

	.share-popup-title {
		display: block;
		text-align: center;
		font-size: 34rpx;
		font-weight: 700;
		color: $brown;
	}

	.share-popup-desc {
		display: block;
		text-align: center;
		margin: 18rpx 0 28rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: $brown-light;
	}

	.share-popup-block {
		margin-bottom: 22rpx;
		padding: 20rpx 22rpx;
		border-radius: 18rpx;
		background: $bg;
	}

	.share-popup-label {
		display: block;
		margin-bottom: 10rpx;
		font-size: 22rpx;
		color: $text-sub;
	}

	.share-popup-content {
		display: block;
		font-size: 26rpx;
		line-height: 1.7;
		color: $brown;
		word-break: break-all;
	}

	.share-popup-link {
		color: $primary-dark;
	}

	.share-popup-actions {
		display: flex;
		flex-direction: column;
		gap: 18rpx;
		margin-top: 10rpx;
	}

	.share-popup-mp-btn {
		width: 100%;
		height: 84rpx;
		line-height: 84rpx;
		border-radius: 999rpx;
		background: #36c66a;
		color: #ffffff;
		font-size: 28rpx;
		font-weight: 600;
		border: none;
	}

	.share-popup-mp-btn::after {
		border: none;
	}
</style>
