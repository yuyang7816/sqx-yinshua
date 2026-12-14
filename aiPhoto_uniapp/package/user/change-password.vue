<template>
	<view class="change-password-page">
		<view class="tip-card">
			<text class="tip-title">修改登录密码</text>
			<text class="tip-desc">请先获取手机验证码，验证通过后即可设置新密码。</text>
		</view>

		<view class="form-card">
			<view class="field-block">
				<text class="field-label">验证码</text>
				<view class="code-row">
					<u-input v-model="form.code" placeholder="请输入短信验证码" border="surround" maxlength="6" />
					<u-button :text="codeButtonText" size="small" shape="circle" plain color="#d3ab72"
						:disabled="sendingCode || countdown > 0" @click="sendCode" style="width: 30%;" />
				</view>
			</view>
			<view class="field-block">
				<text class="field-label">新密码</text>
				<u-input v-model="form.newPassword" placeholder="请输入 6 位以上新密码" border="surround" type="password" />
			</view>
			<view class="field-block">
				<text class="field-label">确认新密码</text>
				<u-input v-model="form.confirmPassword" placeholder="请再次输入新密码" border="surround" type="password" />
			</view>
		</view>

		<u-button text="确认修改" shape="circle" color="#d3ab72" :loading="submitting" @click="submit" />
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		reactive,
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const form = reactive({
		code: '',
		newPassword: '',
		confirmPassword: ''
	})
	const submitting = ref(false)
	const sendingCode = ref(false)
	const countdown = ref(0)
	const userPhone = ref('')

	const codeButtonText = computed(() => countdown.value > 0 ? `${countdown.value}s` : '获取验证码')

	const startCountdown = () => {
		countdown.value = 60
		const timer = setInterval(() => {
			countdown.value -= 1
			if (countdown.value <= 0) {
				clearInterval(timer)
			}
		}, 1000)
	}

	const ensureLogin = () => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Fchange-password'
			})
			return false
		}
		return true
	}

	const loadUserPhone = async () => {
		if (!ensureLogin()) {
			return
		}
		try {
			const res = await proxy.$http.get('/app/base/user/info', {})
			if (res.code === 0 && res.data?.phone) {
				userPhone.value = res.data.phone
			}
		} catch (error) {
			console.error('loadUserPhone failed', error)
		}
	}

	const sendCode = async () => {
		if (!ensureLogin() || sendingCode.value || countdown.value > 0) {
			return
		}
		if (!userPhone.value) {
			await loadUserPhone()
		}
		if (!userPhone.value) {
			uni.showToast({
				title: '未获取到绑定手机号',
				icon: 'none'
			})
			return
		}
		sendingCode.value = true
		try {
			const res = await proxy.$http.postJson('/app/base/verifyCode/sendPhoneCode', {
				phone: userPhone.value,
				bizCode: 'common'
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '验证码发送失败')
			}
			startCountdown()
			uni.showToast({
				title: '验证码已发送',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '验证码发送失败',
				icon: 'none'
			})
		} finally {
			sendingCode.value = false
		}
	}

	const resetForm = () => {
		form.code = ''
		form.newPassword = ''
		form.confirmPassword = ''
	}

	const clearAuthStorage = () => {
		uni.removeStorageSync('token')
		uni.removeStorageSync('userId')
		uni.removeStorageSync('phone')
		uni.removeStorageSync('openId')
	}

	const logoutAndGoLogin = () => {
		clearAuthStorage()
		uni.showToast({
			title: '密码修改成功，请重新登录',
			icon: 'none'
		})
		setTimeout(() => {
			uni.reLaunch({
				url: '/package/auth/login'
			})
		}, 300)
	}

	const submit = async () => {
		if (!ensureLogin()) {
			return
		}
		if (!form.code || !form.newPassword || !form.confirmPassword) {
			uni.showToast({
				title: '请完整填写信息',
				icon: 'none'
			})
			return
		}
		if (form.newPassword.length < 6) {
			uni.showToast({
				title: '新密码至少 6 位',
				icon: 'none'
			})
			return
		}
		if (form.newPassword !== form.confirmPassword) {
			uni.showToast({
				title: '两次输入的新密码不一致',
				icon: 'none'
			})
			return
		}
		submitting.value = true
		try {
			const res = await proxy.$http.postJson('/app/base/user/forgetPassword', {
				code: form.code,
				password: form.newPassword
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '修改失败')
			}
			resetForm()
			logoutAndGoLogin()
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '修改失败',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	onShow(() => {
		loadUserPhone()
	})
</script>

<style lang="scss" scoped>
	.change-password-page {
		min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.tip-card,
	.form-card {
		background: #ffffff;
		border-radius: 28rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.tip-card {
		padding: 30rpx;
		background: linear-gradient(180deg, #f6ead8 0%, #f8f3ea 100%);
	}

	.tip-title,
	.tip-desc,
	.field-label {
		display: block;
	}

	.tip-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.tip-desc {
		margin-top: 14rpx;
		font-size: 24rpx;
		line-height: 1.8;
		color: #8f8172;
	}

	.form-card {
		padding: 30rpx;
		margin: 24rpx 0 30rpx;
	}

	.field-block+.field-block {
		margin-top: 24rpx;
	}

	.field-label {
		margin-bottom: 14rpx;
		font-size: 26rpx;
		color: #7f7060;
	}

	.code-row {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}
</style>