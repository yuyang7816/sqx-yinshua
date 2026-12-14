<template>
	<view class="invite-friends-page">
		<!-- 顶部概览卡片 -->
		<view class="summary-card">
			<view class="stats-section">
				<view class="stat-card">
					<view class="stat-info">
						<text class="stat-value">{{ inviteInfo.count }}</text>
						<text class="stat-label">累计邀请好友</text>
					</view>
				</view>
				<view class="stat-card">
					<view class="stat-info">
						<text class="stat-value">{{ inviteInfo.rewardTimes }}</text>
						<text class="stat-label">剩余奖励次数</text>
					</view>
				</view>
			</view>
			<!-- 底部操作 -->
			<view v-if="friends.length" class="invite-action">
				<u-button text="继续邀请好友" shape="circle" plain color="#d5b98d" @click="goInvite" />
			</view>
		</view>

		<!-- 列表头部 -->
		<view class="section-head">
			<view class="section-head-left">
				<view class="section-icon icon-list"></view>
				<text class="section-title">好友列表</text>
			</view>
			<text class="section-count">共 {{ friends.length }} 人</text>
		</view>

		<!-- 空状态 -->
		<view v-if="!friends.length" class="empty-card">
			<view class="empty-icon">
				<view class="empty-icon-inner"></view>
			</view>
			<text class="empty-title">还没有邀请好友</text>
			<text class="empty-desc">去发起一次分享邀请，好友完成体验后会出现在这里，同时你会获得免费提现保存次数。</text>
			<u-button text="去邀请好友" shape="circle" color="#d5b98d" customStyle="margin-top: 32rpx;" @click="goInvite" />
		</view>

		<!-- 好友列表 -->
		<view v-for="item in friends" :key="item.id" class="friend-card">
			<view class="friend-avatar-wrap">
				<image :src="item.avatar || '/static/logo.png'" mode="aspectFill" class="friend-avatar" />
			</view>
			<view class="friend-main">
				<view class="friend-top">
					<text class="friend-name">{{ item.nickname }}</text>
					<text class="friend-status">{{ item.status }}</text>
				</view>
				<view class="friend-meta-list">
					<text class="friend-meta">邀请来源：{{ item.channel }}</text>
					<text class="friend-meta">完成时间：{{ item.invitedAt }}</text>
				</view>
				<text class="friend-reward">{{ item.rewardText }}</text>
			</view>
		</view>

		
	</view>
</template>

<script setup>
	import {
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const inviteInfo = ref({
		count: 0,
		rewardTimes: 0,
		friends: []
	})
	const friends = ref([])

	const refreshInviteData = async () => {
		const token = uni.getStorageSync('token')
		if (!token) {
			inviteInfo.value = {
				count: 0,
				rewardTimes: 0,
				friends: []
			}
			friends.value = []
			return
		}
		try {
			const res = await proxy.$http.get('/app/photo/invite/info', {})
			if (res.code === 0 && res.data) {
				inviteInfo.value = res.data
				friends.value = res.data.friends || []
			}
		} catch (error) {
			console.error('refreshInviteData failed', error)
		}
	}

	const goInvite = () => {
		uni.navigateTo({
			url: '/package/repair/invite'
		})
	}

	onShow(() => {
		refreshInviteData()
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
	$success-light: #e9f5ef;

	// ==================== 页面容器 ====================
	.invite-friends-page {
		min-height: 100vh;
		background: $bg;
		padding: 24rpx 32rpx 52rpx;
		box-sizing: border-box;
	}

	// ==================== 顶部概览卡片 ====================
	.summary-card {
		background: linear-gradient(145deg, #5e4a3a 0%, #86684d 58%, #d5b98d 100%);
		border-radius: 32rpx;
		padding: 26rpx;
		position: relative;
		overflow: hidden;
		box-shadow: 0 18rpx 36rpx rgba(118, 88, 55, 0.18);
		margin-bottom: 24rpx;

		&::before {
			content: '';
			position: absolute;
			right: -80rpx;
			top: -90rpx;
			width: 240rpx;
			height: 240rpx;
			border-radius: 50%;
			background: rgba(255, 255, 255, 0.12);
		}

		&::after {
			content: '';
			position: absolute;
			left: -40rpx;
			bottom: -70rpx;
			width: 180rpx;
			height: 180rpx;
			border-radius: 50%;
			background: rgba(255, 255, 255, 0.08);
		}
	}

	// ==================== 数据统计 ====================
	.stats-section {
		display: flex;
		gap: 18rpx;
		position: relative;
		z-index: 1;
	}

	.stat-card {
		flex: 1;
		background: rgba(255, 255, 255, 0.96);
		border-radius: 24rpx;
		padding: 30rpx 22rpx 26rpx;
		box-shadow: 0 10rpx 20rpx rgba(68, 48, 31, 0.08);
		display: flex;
		align-items: center;
		justify-content: center;
		min-height: 148rpx;
		border: 1rpx solid rgba(255, 255, 255, 0.55);
	}

	.stat-info {
		display: flex;
		flex-direction: column;
		gap: 10rpx;
		flex: 1;
		align-items: center;
		text-align: center;
	}

	.stat-value {
		font-size: 42rpx;
		font-weight: 700;
		color: $brown;
		line-height: 1;
		position: relative;

		&::after {
			content: '';
			display: block;
			width: 36rpx;
			height: 4rpx;
			border-radius: 999rpx;
			background: linear-gradient(90deg, $primary-light 0%, $primary 100%);
			margin: 12rpx auto 0;
		}
	}

	.stat-label {
		font-size: 22rpx;
		color: $brown-light;
		line-height: 1.4;
	}

	// ==================== 列表头部 ====================
	.section-head {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
		padding: 0 4rpx;
	}

	.section-head-left {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.section-icon {
		width: 32rpx;
		height: 32rpx;
		border-radius: 8rpx;
		background: rgba(213, 185, 141, 0.15);
		position: relative;
		flex-shrink: 0;

		&.icon-list {
			&::after {
				content: '';
				position: absolute;
				top: 50%;
				left: 50%;
				transform: translate(-50%, -50%);
				width: 16rpx;
				height: 2rpx;
				background: $primary;
				border-radius: 1rpx;
				box-shadow: 0 -5rpx 0 $primary, 0 5rpx 0 $primary;
			}
		}
	}

	.section-title {
		font-size: 28rpx;
		font-weight: 600;
		color: $brown;
	}

	.section-count {
		font-size: 22rpx;
		color: $text-sub;
	}

	// ==================== 空状态 ====================
	.empty-card {
		background: $white;
		border-radius: 20rpx;
		padding: 60rpx 40rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
	}

	.empty-icon {
		width: 120rpx;
		height: 120rpx;
		border-radius: 50%;
		background: rgba(213, 185, 141, 0.1);
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 28rpx;
	}

	.empty-icon-inner {
		width: 48rpx;
		height: 48rpx;
		border: 3rpx solid $primary-light;
		border-radius: 50%;
		position: relative;

		&::after {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -50%);
			width: 4rpx;
			height: 20rpx;
			background: $primary-light;
		}

		&::before {
			content: '';
			position: absolute;
			top: 50%;
			left: 50%;
			transform: translate(-50%, -50%) rotate(90deg);
			width: 4rpx;
			height: 20rpx;
			background: $primary-light;
		}
	}

	.empty-title {
		font-size: 32rpx;
		font-weight: 600;
		color: $brown;
		margin-bottom: 12rpx;
	}

	.empty-desc {
		font-size: 24rpx;
		color: $text-sub;
		line-height: 1.7;
	}

	// ==================== 好友卡片 ====================
	.friend-card {
		background: $white;
		border-radius: 20rpx;
		padding: 24rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		display: flex;
		align-items: flex-start;
		gap: 20rpx;
		margin-bottom: 20rpx;
	}

	.friend-avatar-wrap {
		width: 96rpx;
		height: 96rpx;
		border-radius: 20rpx;
		overflow: hidden;
		flex-shrink: 0;
		background: $bg;
	}

	.friend-avatar {
		width: 100%;
		height: 100%;
		display: block;
	}

	.friend-main {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 8rpx;
		min-width: 0;
	}

	.friend-top {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 12rpx;
	}

	.friend-name {
		font-size: 30rpx;
		font-weight: 600;
		color: $brown;
		flex: 1;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.friend-status {
		font-size: 20rpx;
		color: $success;
		background: $success-light;
		padding: 4rpx 14rpx;
		border-radius: 8rpx;
		flex-shrink: 0;
	}

	.friend-meta-list {
		display: flex;
		flex-direction: column;
		gap: 4rpx;
	}

	.friend-meta {
		font-size: 22rpx;
		color: $text-sub;
		line-height: 1.5;
	}

	.friend-reward {
		font-size: 22rpx;
		color: $primary-dark;
		margin-top: 4rpx;
		padding-top: 8rpx;
		border-top: 1rpx solid $border;
	}

	// ==================== 底部操作 ====================
	.invite-action {
		margin-top: 8rpx;
		padding: 24rpx 0;
	}
</style>
