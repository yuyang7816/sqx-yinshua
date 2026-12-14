<template>
	<view class="settings-page">
		<u-cell-group customStyle="border-radius: 28rpx; overflow: hidden;">
			<u-cell title="消息通知">
				<template #value>
					<u-switch v-model="notifyEnabled" activeColor="#d3ab72" size="24" />
				</template>
			</u-cell>
			<u-cell title="清理缓存" :value="cacheSize" isLink @click="clearCache" />
			<u-cell title="修改密码" isLink @click="go('/package/user/change-password')" />
			<u-cell title="关于我们" isLink @click="go('/package/user/about')" />
			<u-cell title="帮助中心" isLink @click="go('/package/service/help')" />
			<u-cell title="隐私与协议" isLink @click="go('/package/service/agreement')" />
		</u-cell-group>

		<text class="settings-note">消息通知仅保存在本机，用于记录您的提醒偏好。</text>

		<u-button :text="user ? '退出登录' : '去登录'" shape="circle" plain color="#d3ab72" customStyle="margin-top: 34rpx;"
			@click="logout" />
	</view>
</template>

<script setup>
	import {
		ref,
		watch
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'

	const SETTINGS_KEY = 'appSettings'
	const PROTECTED_STORAGE_KEYS = new Set(['token', 'userId', 'phone', 'openId', 'userInfo', SETTINGS_KEY])
	const notifyEnabled = ref(true)
	const cacheSize = ref('--')
	const user = ref(null)

	const formatCacheSize = bytes => {
		if (!bytes || bytes <= 0) {
			return '0KB'
		}
		if (bytes >= 1024 * 1024) {
			return `${(bytes / 1024 / 1024).toFixed(1)}MB`
		}
		if (bytes >= 1024) {
			return `${Math.max(1, Math.round(bytes / 1024))}KB`
		}
		return `${bytes}B`
	}

	const measureCacheSize = () => {
		try {
			const info = uni.getStorageInfoSync()
			const keys = (info.keys || []).filter(key => !PROTECTED_STORAGE_KEYS.has(key))
			const totalBytes = keys.reduce((sum, key) => {
				const value = uni.getStorageSync(key)
				if (value === undefined || value === null || value === '') {
					return sum
				}
				const serialized = typeof value === 'string' ? value : JSON.stringify(value)
				return sum + serialized.length
			}, 0)
			cacheSize.value = formatCacheSize(totalBytes)
		} catch (error) {
			cacheSize.value = '--'
		}
	}

	const readSettings = () => {
		const settings = uni.getStorageSync(SETTINGS_KEY)
		if (settings && typeof settings === 'object') {
			notifyEnabled.value = settings.notifyEnabled !== false
		}
		measureCacheSize()
	}

	const saveSettings = () => {
		uni.setStorageSync(SETTINGS_KEY, {
			notifyEnabled: notifyEnabled.value
		})
	}

	const refreshSettings = () => {
		readSettings()
		user.value = uni.getStorageSync('token') ? {
			id: uni.getStorageSync('userId')
		} : null
	}

	watch(notifyEnabled, () => {
		saveSettings()
	})

	const clearCache = () => {
		try {
			const info = uni.getStorageInfoSync()
			;(info.keys || []).forEach(key => {
				if (!PROTECTED_STORAGE_KEYS.has(key)) {
					uni.removeStorageSync(key)
				}
			})
		} catch (error) {
			// ignore clear errors
		}
		measureCacheSize()
		uni.showToast({
			title: '缓存已清理',
			icon: 'none'
		})
	}

	const clearAuthStorage = () => {
		uni.removeStorageSync('token')
		uni.removeStorageSync('userId')
		uni.removeStorageSync('phone')
		uni.removeStorageSync('openId')
	}

	const logout = () => {
		if (!user.value) {
			uni.navigateTo({
				url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Fsettings'
			})
			return
		}
		clearAuthStorage()
		user.value = null
		uni.showToast({
			title: '已退出登录',
			icon: 'none'
		})
		setTimeout(() => {
			uni.switchTab({
				url: '/pages/my/my'
			})
		}, 300)
	}

	const go = url => {
		uni.navigateTo({
			url
		})
	}

	onShow(() => {
		refreshSettings()
	})
</script>

<style lang="scss" scoped>
	.settings-page {
		min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.settings-note {
		display: block;
		margin-top: 20rpx;
		padding: 0 8rpx;
		font-size: 22rpx;
		line-height: 1.6;
		color: #9a8a7a;
	}

	:deep(.u-cell-group) {
		background-color: #FFFFFF !important;
	}
</style>
