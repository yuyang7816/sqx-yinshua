<template>
	<scroll-view class="my-page" scroll-y>
		<view class="profile-card">
			<view class="profile-header">
				<view class="profile-main" @click="openProfile">
					<view class="profile-avatar-wrap">
						<u-image :src="user ? user.avatar : '/static/logo.png'" width="88rpx" height="88rpx" radius="12rpx"
							mode="aspectFill" />
					</view>
					<view class="profile-info">
						<text class="profile-name">{{ user ? user.nickname : '立即登录' }}</text>
						<view class="profile-badges">
							<text v-if="!user" class="profile-id">登录后查看修复记录与订单</text>
							<text v-if="user" class="profile-level">{{ profileLevel }}</text>
						</view>
					</view>
				</view>
				<view class="profile-actions">
					<view class="profile-action-btn" @click="openPage('/package/service/chat-list')">
						<u-icon name="bell" color="#6d5847" size="22" />
						<u-badge v-if="user && notifyUnreadCount" :value="notifyUnreadCount" :max="99" absolute :offset="[-4, -4]"
							bgColor="#d9534f" color="#ffffff" />
					</view>
					<view class="profile-setting" @click="openPage('/package/user/settings')">
						<u-icon name="setting" color="#6d5847" size="22" />
					</view>
				</view>
			</view>
			<!-- <view class="stats-row">
				<view v-for="item in stats" :key="item.label" class="stat-item">
					<text class="stat-value">{{ item.value }}</text>
					<text class="stat-label">{{ item.label }}</text>
				</view>
			</view> -->
		</view>

		<view class="premium-card" @click="openVip">
			<view class="premium-content">
				<view class="premium-head">
					<u-icon name="coupon" color="#f4d9aa" size="20" />
					<text class="premium-title">时光修复馆·尊享会员</text>
				</view>
				<text class="premium-desc">解锁全部 AI 修复功能 & 高清无损导出</text>
				<view class="premium-footer">
					<view class="premium-avatars">
						<u-avatar-group :urls="premiumAvatars" size="28" gap="0.25" />
						<text class="premium-count">+10k</text>
					</view>
				</view>
			</view>
			<view class="premium-action">
				<u-button :text="vipInfo.active ? '续费会员' : '立即开通'" shape="circle" size="mini" color="#ddb676"
					customStyle="width: 136rpx; height: 64rpx;" @click="openVip" />
			</view>
		</view>

		<view class="menu-group">
			<view v-for="item in primaryMenus" :key="item.title" class="menu-item" @click="handleMenu(item)">
				<view class="menu-left">
					<view class="menu-icon" :style="{ background: item.bg }">
						<u-icon :name="item.icon" :color="item.color" size="18" />
					</view>
					<view class="menu-title-wrap">
						<text class="menu-title">{{ item.title }}</text>
						<u-badge v-if="item.badge" :value="item.badge" bgColor="#d9534f" color="#ffffff" :show="true" />
					</view>
				</view>
				<u-icon name="arrow-right" color="#d2c6b8" size="16" />
			</view>
		</view>

		<view class="menu-group second-group">
			<view v-for="item in secondaryMenus" :key="item.title" class="menu-item" @click="handleMenu(item)">
				<view class="menu-left">
					<view class="menu-icon" :style="{ background: item.bg }">
						<u-icon :name="item.icon" :color="item.color" size="18" />
					</view>
					<view class="menu-title-wrap">
						<text class="menu-title">{{ item.title }}</text>
						<u-badge v-if="item.badge" :value="item.badge" bgColor="#d9534f" color="#ffffff" :show="true" />
					</view>
				</view>
				<u-icon name="arrow-right" color="#d2c6b8" size="16" />
			</view>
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
		syncWalletConfig
	} from '@/common/wallet.js'
	import {
		bindNotifyRefresh,
		fetchUnreadSummary,
		refreshNotifyBadge,
		unbindNotifyRefresh
	} from '@/common/notify.js'
	import {
		ensureLogin
	} from '@/common/authGuard.js'
	import {
		onHide,
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const user = ref(null)
	const vipInfo = ref({
		active: false,
		level: '普通会员'
	})
	const inviteInfo = ref({
		rewardTimes: 0
	})
	const repairCount = ref(0)
	const savedCount = ref(0)
	const pendingOrderCount = ref(0)
	const printProgressCount = ref(0)
	const csUnreadCount = ref(0)
	const notifyUnreadCount = ref(0)
	const userWalletEnabled = ref(false)
	const premiumAvatars = [
		'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&h=100&fit=crop&crop=face',
		'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop&crop=face',
		'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&h=100&fit=crop&crop=face'
	]
	const primaryMenus = computed(() => {
		const menus = [{
			title: '我的订单',
			icon: 'file-text',
			color: '#d3ab72',
			bg: '#faf2e5',
			url: '/package/user/order',
			badge: user.value ? pendingOrderCount.value : 0
		}, {
			title: '修复记录',
			icon: 'reload',
			color: '#d3ab72',
			bg: '#faf2e5',
			url: '/package/user/history',
			badge: 0
		}, {
			title: '冲印进度',
			icon: 'grid',
			color: '#d3ab72',
			bg: '#faf2e5',
			url: '/package/user/print-progress',
			badge: user.value ? printProgressCount.value : 0
		}
		// , {
		// 	title: '地址管理',
		// 	icon: 'map',
		// 	color: '#d3ab72',
		// 	bg: '#faf2e5',
		// 	url: '/package/user/address',
		// 	badge: 0
		// },
		]
		if (userWalletEnabled.value) {
			menus.push({
				title: '我的钱包',
				icon: 'rmb-circle',
				color: '#d3ab72',
				bg: '#faf2e5',
				url: '/package/user/wallet',
				badge: 0
			})
		}
		menus.push({
			title: '邀请好友',
			icon: 'share-square',
			color: '#d3ab72',
			bg: '#faf2e5',
			url: '/package/repair/invite',
			badge: 0
		})
		return menus
	})
	const secondaryMenus = computed(() => {
		const menus = []
		if (!userWalletEnabled.value) {
			menus.push({
				title: '资金明细',
				icon: 'order',
				color: '#98a3b7',
				bg: '#f4f6fa',
				url: '/package/user/payment-records'
			})
		}
		menus.push({
			title: '在线客服',
			icon: 'kefu-ermai',
			color: '#98a3b7',
			bg: '#f4f6fa',
			url: '/package/service/customer',
			badge: user.value ? csUnreadCount.value : 0
		}, {
			title: '帮助中心',
			icon: 'question-circle',
			color: '#98a3b7',
			bg: '#f4f6fa',
			url: '/package/service/help'
		}, {
			title: '意见反馈',
			icon: 'edit-pen',
			color: '#98a3b7',
			bg: '#f4f6fa',
			url: '/package/service/feedback'
		})
		return menus
	})

	const loadNotifyUnreadCount = async () => {
		const summary = await fetchUnreadSummary(proxy.$http)
		notifyUnreadCount.value = summary.totalUnread
		csUnreadCount.value = summary.csUnread
	}

	const handleNotifyUnreadChanged = summary => {
		notifyUnreadCount.value = Number(summary?.totalUnread || 0)
		csUnreadCount.value = Number(summary?.csUnread || 0)
	}

	const refreshUser = async () => {
		const token = uni.getStorageSync('token')
		if (!token) {
			user.value = null
			return
		}
		try {
			const [userRes, dashboardRes, inviteRes] = await Promise.all([
				proxy.$http.get('/app/base/user/info', {}),
				proxy.$http.get('/app/photo/user/dashboard', {}),
				proxy.$http.get('/app/photo/invite/info', {})
			])
			if (userRes.code === 0 && userRes.data) {
				user.value = {
					id: userRes.data.userId || userRes.data.id,
					nickname: userRes.data.userName || userRes.data.nickname || '用户',
					phone: userRes.data.phone,
					avatar: userRes.data.avatar || '/static/logo.png'
				}
			}
			if (dashboardRes.code === 0 && dashboardRes.data) {
				repairCount.value = dashboardRes.data.repairedCount || 0
				savedCount.value = dashboardRes.data.savedCount || 0
				pendingOrderCount.value = dashboardRes.data.pendingPayCount || 0
				printProgressCount.value = dashboardRes.data.printPendingCount || 0
				vipInfo.value = {
					active: !!dashboardRes.data.vipActive,
					level: dashboardRes.data.vipLevel || '普通会员'
				}
			}
			if (inviteRes.code === 0 && inviteRes.data) {
				inviteInfo.value = inviteRes.data
			}
		} catch (error) {
			console.error('refreshUser failed', error)
		}
	}

	onShow(async () => {
		const config = await syncWalletConfig(proxy.$http)
		userWalletEnabled.value = config.userWalletEnabled
		refreshUser()
		loadNotifyUnreadCount()
		refreshNotifyBadge(proxy.$http)
		bindNotifyRefresh(handleNotifyUnreadChanged)
	})

	onHide(() => {
		unbindNotifyRefresh(handleNotifyUnreadChanged)
	})

	const stats = computed(() => [{
		label: '已修复',
		value: user.value ? repairCount.value : 0
	}, {
		label: '待支付',
		value: user.value ? pendingOrderCount.value : 0
	}, {
		label: '剩余次数',
		value: user.value ? (vipInfo.value.active ? '无限' : inviteInfo.value.rewardTimes) : 0
	}, {
		label: '收藏夹',
		value: user.value ? savedCount.value : 0
	}])

	const profileLevel = computed(() => user.value ? (vipInfo.value.level || '普通会员') : '访客')

	const openPage = url => {
		if (!ensureLogin(url)) {
			return
		}
		uni.navigateTo({
			url
		})
	}

	const openProfile = () => {
		if (!ensureLogin('/pages/my/my')) {
			return
		}
		uni.navigateTo({
			url: '/package/user/profile'
		})
	}

	const openVip = () => {
		openPage('/package/user/vip')
	}

	const handleMenu = item => {
		openPage(item.url)
	}
</script>

<style lang="scss" scoped>
	.my-page {
		// height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.profile-card {
		padding: 34rpx 28rpx 26rpx;
		border-radius: 32rpx;
		background: linear-gradient(180deg, #f6ead8 0%, #f8f3ea 100%);
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.profile-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}

	.profile-main {
		display: flex;
		align-items: center;
		flex: 1;
	}

	.profile-avatar-wrap {
		width: 88rpx;
		height: 88rpx;
		border-radius: 12rpx;
		overflow: hidden;
		box-shadow: 0 8rpx 20rpx rgba(113, 88, 58, 0.14);
		flex-shrink: 0;
	}

	.profile-info {
		margin-left: 18rpx;
		flex: 1;
	}

	.profile-badges {
		display: flex;
		align-items: center;
		gap: 10rpx;
		margin-top: 12rpx;
		flex-wrap: wrap;
	}

	.profile-name,
	.profile-id,
	.profile-level {
		display: block;
	}

	.profile-name {
		font-size: 40rpx;
		font-weight: 700;
		color: #5b4739;
		line-height: 1.1;
	}

	.profile-id {
		padding: 7rpx 16rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		color: #8d8173;
		background: rgba(255, 255, 255, 0.9);
	}

	.profile-level {
		padding: 7rpx 16rpx;
		border-radius: 999rpx;
		font-size: 22rpx;
		color: #d1ab72;
		background: #f9eedc;
		border: 1px solid rgba(211, 171, 114, 0.22);
	}

	.profile-actions {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex-shrink: 0;
	}

	.profile-action-btn {
		position: relative;
		width: 72rpx;
		height: 72rpx;
		border-radius: 36rpx;
		background: rgba(255, 255, 255, 0.92);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 10rpx 24rpx rgba(119, 95, 66, 0.08);
	}

	.profile-setting {
		width: 72rpx;
		height: 72rpx;
		border-radius: 36rpx;
		background: rgba(255, 255, 255, 0.92);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 10rpx 24rpx rgba(119, 95, 66, 0.08);
	}

	.stats-row {
		display: grid;
		grid-template-columns: repeat(4, minmax(0, 1fr));
		gap: 12rpx;
		margin-top: 30rpx;
	}

	.stat-item {
		text-align: center;
		position: relative;
	}

	.stat-item:not(:last-child)::after {
		content: '';
		position: absolute;
		right: 0;
		top: 6rpx;
		width: 2rpx;
		height: 70rpx;
		background: #e8dcc9;
	}

	.menu-title-wrap {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.stat-value,
	.stat-label {
		display: block;
	}

	.stat-value {
		font-size: 42rpx;
		font-weight: 700;
		color: #5a4537;
	}

	.stat-label {
		margin-top: 10rpx;
		font-size: 22rpx;
		color: #9b8d7d;
	}

	.premium-card {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		padding: 28rpx 26rpx 24rpx;
		margin-top: 28rpx;
		border-radius: 32rpx;
		background: linear-gradient(135deg, #5b493f 0%, #756052 100%);
		box-shadow: 0 18rpx 36rpx rgba(85, 64, 50, 0.14);
		position: relative;
		overflow: hidden;
	}

	.premium-card::after {
		content: '';
		position: absolute;
		right: -6rpx;
		bottom: -4rpx;
		width: 170rpx;
		height: 150rpx;
		border: 14rpx solid rgba(255, 255, 255, 0.08);
		border-bottom: 0;
		border-radius: 24rpx 24rpx 0 0;
	}

	.premium-card::before {
		content: '';
		position: absolute;
		right: 52rpx;
		bottom: 0;
		width: 18rpx;
		height: 68rpx;
		background: rgba(255, 255, 255, 0.08);
		box-shadow: -38rpx 0 0 rgba(255, 255, 255, 0.08), 38rpx 0 0 rgba(255, 255, 255, 0.08);
	}

	.premium-content {
		position: relative;
		z-index: 1;
		flex: 1;
		padding-right: 148rpx;
	}

	.premium-action {
		position: absolute;
		right: 24rpx;
		top: 24rpx;
		z-index: 2;
	}

	.premium-head {
		display: flex;
		align-items: center;
		gap: 10rpx;
	}

	.premium-title,
	.premium-desc {
		display: block;
		color: #ffffff;
	}

	.premium-title {
		font-size: 32rpx;
		font-weight: 700;
	}

	.premium-desc {
		margin-top: 12rpx;
		font-size: 24rpx;
		opacity: 0.85;
		line-height: 1.45;
	}

	.premium-footer {
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		margin-top: 28rpx;
		gap: 12rpx;
	}

	.premium-avatars {
		display: flex;
		align-items: center;
		gap: 10rpx;
	}

	.premium-count {
		padding: 4rpx 12rpx;
		border-radius: 999rpx;
		font-size: 20rpx;
		color: #ffffff;
		background: rgba(111, 141, 187, 0.82);
	}

	.premium-brand {
		font-size: 20rpx;
		color: rgba(255, 255, 255, 0.34);
		white-space: nowrap;
	}

	.menu-group {
		margin-top: 28rpx;
		background: #ffffff;
		border-radius: 28rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
		overflow: hidden;
	}

	.second-group {
		margin-top: 24rpx;
	}

	.menu-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx 26rpx;
	}

	.menu-item:not(:last-child) {
		border-bottom: 2rpx solid #f4eee6;
	}

	.menu-left {
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	.menu-icon {
		width: 44rpx;
		height: 44rpx;
		border-radius: 12rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.menu-title {
		font-size: 28rpx;
		font-weight: 500;
		color: #5e4a3c;
	}
</style>
