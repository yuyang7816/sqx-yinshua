<template>
	<view class="profile-page">
		<view class="profile-top">
			<view class="avatar-wrap" @click="chooseAvatar">
				<u-avatar :src="profile.avatar || '/static/logo.png'" size="84" />
				<view class="avatar-edit">
					<u-icon name="camera-fill" color="#ffffff" size="14" />
				</view>
				<view v-if="uploading" class="avatar-loading">
					<u-loading-icon color="#ffffff" size="22" />
				</view>
			</view>
			<text class="avatar-tip">点击更换头像</text>
			<text class="nickname">{{ profile.nickname }}</text>
			<text class="phone">{{ profile.phone }}</text>
		</view>

		<u-cell-group customStyle="border-radius: 28rpx; overflow: hidden;background:#FFF;">
			<u-cell title="会员等级" :value="profile.level" />
			<u-cell title="加入时间" :value="profile.joinAt" />
		</u-cell-group>

		<view class="profile-note">
			<text>账号说明</text>
			<text>个人信息与会员状态已与账号系统同步，可在设置页修改密码或退出登录。</text>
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
	import config from '@/common/config.js'
	import {
		maskPhone
	} from '@/common/phone.js'

	const {
		proxy
	} = getCurrentInstance()

	const uploading = ref(false)
	const profile = ref({
		userId: null,
		id: '--',
		nickname: '未登录',
		phone: '登录后查看',
		email: '--',
		level: '普通会员',
		joinAt: '--',
		avatar: '/static/logo.png'
	})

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

	const refreshProfile = async () => {
		const token = uni.getStorageSync('token')
		if (!token) {
			profile.value = {
				userId: null,
				id: '--',
				nickname: '未登录',
				phone: '登录后查看',
				email: '--',
				level: '普通会员',
				joinAt: '--',
				avatar: '/static/logo.png'
			}
			return
		}
		try {
			const [userRes, dashboardRes] = await Promise.all([
				proxy.$http.get('/app/base/user/info', {}),
				proxy.$http.get('/app/photo/user/dashboard', {})
			])
			const level = dashboardRes.code === 0 && dashboardRes.data ? (dashboardRes.data.vipLevel || '普通会员') : '普通会员'
			if (userRes.code === 0 && userRes.data) {
				const user = userRes.data
				profile.value = {
					userId: user.userId || user.id || null,
					id: `${user.userId || user.id || '--'}`,
					nickname: user.userName || user.nickname || '用户',
					phone: maskPhone(user.phone || uni.getStorageSync('phone')),
					email: '未绑定',
					level,
					joinAt: user.createTime ? `${user.createTime}`.split(' ')[0] : '--',
					avatar: user.avatar || '/static/logo.png'
				}
			}
		} catch (error) {
			console.error('refreshProfile failed', error)
		}
	}

	const chooseAvatar = () => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Fprofile'
			})
			return
		}
		if (uploading.value) {
			return
		}
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: ['album', 'camera'],
			success: async res => {
				const filePath = res.tempFilePaths?.[0] || ''
				if (!filePath) {
					uni.showToast({
						title: '未获取到图片，请重试',
						icon: 'none'
					})
					return
				}
				uploading.value = true
				try {
					if (!profile.value.userId) {
						throw new Error('用户信息加载中，请稍后重试')
					}
					uni.showLoading({
						title: '上传中',
						mask: true
					})
					const avatarUrl = await uploadImage(filePath)
					const updateRes = await proxy.$http.postJson('/app/base/user/update', {
						userId: profile.value.userId,
						avatar: avatarUrl
					})
					if (updateRes.code !== 0) {
						throw new Error(updateRes.msg || '头像保存失败')
					}
					profile.value.avatar = avatarUrl
					uni.showToast({
						title: '头像已更新',
						icon: 'success'
					})
				} catch (error) {
					uni.showToast({
						title: error.message || '头像上传失败',
						icon: 'none'
					})
				} finally {
					uploading.value = false
					uni.hideLoading()
				}
			}
		})
	}

	onShow(() => {
		refreshProfile()
	})
</script>

<style lang="scss" scoped>
	.profile-page {
		// min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.profile-top {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 42rpx 28rpx;
		margin-bottom: 28rpx;
		background: #ffffff;
		border-radius: 32rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.avatar-wrap {
		position: relative;
		width: 168rpx;
		height: 168rpx;
	}

	.avatar-edit {
		position: absolute;
		right: 0;
		bottom: 0;
		width: 44rpx;
		height: 44rpx;
		border-radius: 50%;
		background: #d3ab72;
		border: 4rpx solid #ffffff;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8rpx 16rpx rgba(113, 88, 58, 0.18);
	}

	.avatar-loading {
		position: absolute;
		left: 0;
		top: 0;
		width: 100%;
		height: 100%;
		border-radius: 50%;
		background: rgba(0, 0, 0, 0.35);
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.avatar-tip {
		margin-top: 16rpx;
		font-size: 22rpx;
		color: #b0a08d;
	}

	.nickname,
	.phone {
		display: block;
	}

	.nickname {
		margin-top: 20rpx;
		font-size: 38rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.phone {
		margin-top: 10rpx;
		font-size: 26rpx;
		color: #978978;
	}

	.profile-note {
		padding: 28rpx;
		margin-top: 28rpx;
		background: rgba(255, 255, 255, 0.76);
		border-radius: 26rpx;
	}

	.profile-note text {
		display: block;
	}

	.profile-note text:first-child {
		font-size: 28rpx;
		font-weight: 600;
		color: #624f40;
	}

	.profile-note text:last-child {
		margin-top: 14rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: #958776;
	}
</style>
