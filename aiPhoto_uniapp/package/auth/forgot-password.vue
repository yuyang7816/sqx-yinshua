<template>
	<view class="forgot-page">
		<view class="hero-card">
			<u-image src="/static/logo.png" width="120rpx" height="120rpx" mode="aspectFit" />
			<text class="hero-title">找回登录密码</text>
			<text class="hero-desc">请输入注册手机号并完成短信验证后，设置新的登录密码。</text>
		</view>

		<view class="form-card">
			<view class="field-wrap">
				<text class="field-label">手机号</text>
				<u-input v-model="form.phone" placeholder="请输入注册手机号" border="none" maxlength="11" />
			</view>
			<view class="field-wrap">
				<text class="field-label">验证码</text>
				<view class="code-row">
					<u-input v-model="form.code" placeholder="请输入短信验证码" border="none" maxlength="6" />
					<u-button :text="codeButtonText" size="small" shape="circle" plain color="#d3ab72"
						:disabled="sendingCode || countdown > 0" @click="sendCode" style="width: 30%;"/>
				</view>
			</view>
			<view class="field-wrap">
				<text class="field-label">新密码</text>
				<u-input v-model="form.newPassword" placeholder="请输入 6 位以上新密码" border="none" type="password" />
			</view>
			<view class="field-wrap">
				<text class="field-label">确认新密码</text>
				<u-input v-model="form.confirmPassword" placeholder="请再次输入新密码" border="none" type="password" />
			</view>
			<u-button text="确认重置" shape="circle" color="#d3ab72" :loading="submitting" @click="submit" />
			<view class="foot-row">
				<text class="foot-link secondary" @click="goRegister">去注册</text>
				<text class="foot-link" @click="goLogin">返回登录</text>
			</view>
		</view>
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
		onLoad
	} from '@dcloudio/uni-app'

	const { proxy } = getCurrentInstance()

	const redirectUrl = ref('')
	const submitting = ref(false)
	const sendingCode = ref(false)
	const countdown = ref(0)
	const form = reactive({
		phone: '',
		code: '',
		newPassword: '',
		confirmPassword: ''
	})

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

	const sendCode = async () => {
		if (!/^1\d{10}$/.test(form.phone)) {
			uni.showToast({
				title: '请输入正确手机号',
				icon: 'none'
			})
			return
		}
		if (sendingCode.value || countdown.value > 0) {
			return
		}
		sendingCode.value = true
		try {
			const res = await proxy.$http.postJson('/app/base/verifyCode/sendPhoneCode', {
				phone: form.phone,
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

	const submit = async () => {
		if (!/^1\d{10}$/.test(form.phone)) {
			uni.showToast({
				title: '请输入正确手机号',
				icon: 'none'
			})
			return
		}
		if (!form.code) {
			uni.showToast({
				title: '请输入验证码',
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
			const res = await proxy.$http.postJson('/app/base/auth/resetPassword', {
				phone: form.phone,
				code: form.code,
				password: form.newPassword
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '重置失败')
			}
			uni.showToast({
				title: '密码已重置，请重新登录',
				icon: 'none'
			})
			setTimeout(() => {
				goLogin()
			}, 350)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '重置失败',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	const goLogin = () => {
		uni.redirectTo({
			url: `/package/auth/login?redirect=${encodeURIComponent(redirectUrl.value)}`
		})
	}

	const goRegister = () => {
		uni.navigateTo({
			url: `/package/auth/register?redirect=${encodeURIComponent(redirectUrl.value)}`
		})
	}

	onLoad(option => {
		redirectUrl.value = option.redirect ? decodeURIComponent(option.redirect) : ''
	})
</script>

<style lang="scss" scoped>
	.forgot-page {
		min-height: 100vh;
		padding: 56rpx 32rpx;
		box-sizing: border-box;
	}

	.hero-card,
	.form-card {
		background: #ffffff;
		border-radius: 30rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.hero-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
		padding: 36rpx 28rpx;
		background: linear-gradient(180deg, #f6ead8 0%, #f8f3ea 100%);
	}

	.hero-title,
	.hero-desc,
	.field-label,
	.foot-link {
		display: block;
	}

	.hero-title {
		margin-top: 20rpx;
		font-size: 42rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.hero-desc {
		margin-top: 14rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: #918273;
	}

	.form-card {
		padding: 34rpx 28rpx;
		margin-top: 28rpx;
	}

	.field-wrap {
		padding: 18rpx 24rpx;
		margin-bottom: 24rpx;
		background: #fbf7f1;
		border-radius: 24rpx;
		border: 2rpx solid #f1e5d2;
	}

	.field-label {
		margin-bottom: 8rpx;
		font-size: 24rpx;
		color: #9a8a7a;
	}

	.code-row {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.foot-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 16rpx;
		margin-top: 28rpx;
	}

	.foot-link {
		font-size: 26rpx;
		color: #c59d63;
	}

	.foot-link.secondary {
		color: #9a8a7a;
	}
</style>
