<template>
	<view class="customer-page">
		<!-- 顶部品牌区域 -->
		<view class="customer-header">
			<view class="logo-wrap">
				<image src="../../static/logo.png" mode="aspectFit" style="width:120rpx; height:120rpx;border-radius: 50%;"></image>
			</view>
			<text class="customer-title">{{ contactInfo.title }}</text>
			<text v-if="contactInfo.desc" class="customer-desc">{{ contactInfo.desc }}</text>
		</view>

		<!-- 服务卡片列表 -->
		<view class="service-list">
			<!-- 电话咨询 -->
			<view v-if="contactInfo.phoneEnabled && contactInfo.phone" class="service-item" @click="callPhone">
				<view class="service-icon-wrap phone-bg">
					<u-icon name="phone" color="#ffffff" size="32" />
				</view>
				<view class="service-body">
					<text class="service-title">电话咨询</text>
					<text class="service-value">{{ maskPhone(contactInfo.phone) }}</text>
				</view>
				<view class="service-arrow">
					<u-icon name="arrow-right" color="#d3ab72" size="20" />
				</view>
			</view>

			<!-- 添加微信 -->
			<view v-if="contactInfo.wechatEnabled" class="service-item" @click="showWechatPopup = true">
				<view class="service-icon-wrap wechat-bg">
					<u-icon name="weixin-fill" color="#ffffff" size="32" />
				</view>
				<view class="service-body">
					<text class="service-title">添加微信</text>
					<text v-if="contactInfo.wechatId" class="service-value">{{ contactInfo.wechatId }}</text>
				</view>
				<view class="service-arrow">
					<u-icon name="arrow-right" color="#d3ab72" size="20" />
				</view>
			</view>

			<!-- 在线客服 -->
			<view v-if="contactInfo.onlineEnabled" class="service-item" @click="openOnlineChat">
				<view class="service-icon-wrap chat-bg">
					<u-icon name="chat" color="#ffffff" size="32" />
				</view>
				<view class="service-body">
					<text class="service-title">在线客服</text>
					<text class="service-value">与客服实时沟通</text>
				</view>
				<view class="service-arrow">
					<u-icon name="arrow-right" color="#d3ab72" size="20" />
				</view>
			</view>
		</view>

		<!-- 帮助中心 -->
		<view class="help-section" @click="goHelp">
			<view class="help-content">
				<u-icon name="question-circle" color="#d3ab72" size="28" />
				<text class="help-text">查看帮助中心</text>
			</view>
			<u-icon name="arrow-right" color="#d3ab72" size="20" />
		</view>

		<!-- 微信二维码底部弹窗 -->
		<u-popup :show="showWechatPopup" mode="bottom" round="24" @close="showWechatPopup = false">
			<view class="popup-content">
				<view class="popup-header">
					<text class="popup-title">添加微信客服</text>
					<u-icon name="close" color="#c0b5aa" size="28" @click="showWechatPopup = false" />
				</view>
				<view v-if="contactInfo.wechatQrCode" class="popup-qr">
					<u-image :src="resolveImageUrl(contactInfo.wechatQrCode)" width="400rpx" height="400rpx" mode="aspectFit" />
				</view>
				<text v-if="contactInfo.wechatId" class="popup-wechat-id">微信号：{{ contactInfo.wechatId }}</text>
				<u-button v-if="contactInfo.wechatId" text="复制微信号" shape="circle" color="#d3ab72"
					customStyle="margin-top: 32rpx; width: 80%;" @click="copyWechatId" />
			</view>
		</u-popup>
	</view>
</template>

<script setup>
	import {
		getCurrentInstance,
		ref
	} from 'vue'
	import config from '@/common/config.js'
	import {
		maskPhone,
		callPhone as dialPhone
	} from '@/common/phone.js'
	import {
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()
	const contactInfo = ref({
		title: '',
		desc: '',
		phoneEnabled: false,
		phone: '',
		wechatEnabled: false,
		wechatId: '',
		wechatQrCode: '',
		onlineEnabled: false
	})
	const showWechatPopup = ref(false)

	const resolveImageUrl = url => {
		if (!url) return ''
		if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/static/')) {
			return url
		}
		if (url.startsWith('/')) {
			return `${config.APIHOST}${url}`
		}
		return url
	}

	const loadContactInfo = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/content/get', {
				configCode: 'customer_service'
			})
			if (res.code === 0 && res.data) {
				contactInfo.value = {
					title: res.data.title || '在线客服',
					desc: res.data.desc || '',
					phoneEnabled: !!res.data.phoneEnabled,
					phone: res.data.phone || '',
					wechatEnabled: !!res.data.wechatEnabled,
					wechatId: res.data.wechatId || '',
					wechatQrCode: res.data.wechatQrCode || '',
					onlineEnabled: !!res.data.onlineEnabled
				}
			}
		} catch (error) {
			console.error('loadContactInfo failed', error)
		}
	}

	const ensureLogin = () => {
		if (uni.getStorageSync('token')) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent('/package/service/customer')}`
		})
		return false
	}

	const callPhone = () => {
		dialPhone(contactInfo.value.phone)
	}

	const copyWechatId = () => {
		if (!contactInfo.value.wechatId) {
			return
		}
		uni.setClipboardData({
			data: contactInfo.value.wechatId,
			success: () => {
				uni.showToast({
					title: '微信号已复制',
					icon: 'none'
				})
			}
		})
	}

	const openOnlineChat = () => {
		if (!ensureLogin()) {
			return
		}
		uni.navigateTo({
			url: '/package/service/chat'
		})
	}

	const goHelp = () => {
		uni.navigateTo({
			url: '/package/service/help'
		})
	}

	onShow(() => {
		loadContactInfo()
	})
</script>

<style lang="scss" scoped>
	.customer-page {
		// min-height: 100vh;
		background: #faf8f5;
		padding: 32rpx;
		box-sizing: border-box;
	}

	/* 顶部品牌区域 */
	.customer-header {
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
		padding: 48rpx 32rpx 40rpx;
		background: #ffffff;
		border-radius: 24rpx;
		margin-bottom: 24rpx;
	}

	.logo-wrap {
		width: 140rpx;
		height: 140rpx;
		background: linear-gradient(135deg, #fdf6ec, #f5e6d3);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 24rpx;
	}

	.customer-title {
		font-size: 40rpx;
		font-weight: 700;
		color: #5c483a;
		letter-spacing: 2rpx;
	}

	.customer-desc {
		margin-top: 16rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: #a09080;
		max-width: 560rpx;
	}

	/* 服务列表 */
	.service-list {
		margin-bottom: 24rpx;
	}

	.service-item {
		display: flex;
		align-items: center;
		background: #ffffff;
		border-radius: 20rpx;
		padding: 28rpx;
		margin-bottom: 16rpx;
		transition: transform 0.2s ease;
	}

	.service-item:active {
		transform: scale(0.98);
	}

	.service-icon-wrap {
		width: 72rpx;
		height: 72rpx;
		border-radius: 18rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		margin-right: 24rpx;
	}

	.phone-bg {
		background: linear-gradient(135deg, #d3ab72, #c49a60);
	}

	.wechat-bg {
		background: linear-gradient(135deg, #07c160, #06ad56);
	}

	.chat-bg {
		background: linear-gradient(135deg, #d3ab72, #c49a60);
	}

	.service-body {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}

	.service-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #5c483a;
		margin-bottom: 6rpx;
	}

	.service-value {
		font-size: 26rpx;
		color: #a09080;
	}

	.service-arrow {
		flex-shrink: 0;
		margin-left: 16rpx;
	}

	/* 帮助中心 */
	.help-section {
		display: flex;
		align-items: center;
		justify-content: space-between;
		background: #ffffff;
		border-radius: 20rpx;
		padding: 28rpx;
	}

	.help-content {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.help-text {
		font-size: 30rpx;
		font-weight: 600;
		color: #5c483a;
	}

	/* 微信弹窗 */
	.popup-content {
		padding: 32rpx 40rpx 48rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.popup-header {
		width: 100%;
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 32rpx;
	}

	.popup-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #5c483a;
	}

	.popup-qr {
		width: 400rpx;
		height: 400rpx;
		background: #faf8f5;
		border-radius: 20rpx;
		padding: 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.popup-wechat-id {
		margin-top: 24rpx;
		font-size: 28rpx;
		color: #a09080;
	}
</style>