<template>
	<view class="auth-page">
		<view class="auth-hero">
			<image src="/static/logo.png" mode="aspectFit" style="border-radius: 12rpx;width:120rpx;height:120rpx" />
			<text class="auth-title">创建新账号</text>
			<text class="auth-subtitle">使用手机号即可完成注册，马上开始修复珍贵照片</text>
		</view>

		<view class="auth-card">
			<view class="field-wrap">
				<text class="field-label">手机号</text>
				<u-input v-model="form.phone" placeholder="请输入手机号" border="none" maxlength="11" />
			</view>
			<view class="field-wrap code-field-wrap">
				<text class="field-label">验证码</text>
				<view class="code-row">
					<u-input v-model="form.code" placeholder="请输入短信验证码" border="none" maxlength="6"  />
					<u-button :text="codeButtonText" size="small" shape="circle" plain color="#d3ab72"
						:disabled="sendingCode || countdown > 0" @click="sendCode" style="width: 30%;" />
				</view>
			</view>
			<view class="field-wrap">
				<text class="field-label">密码</text>
				<u-input v-model="form.password" placeholder="请设置密码" border="none" type="password" />
			</view>
			<view class="field-wrap">
				<text class="field-label">确认密码</text>
				<u-input v-model="form.confirmPassword" placeholder="请再次输入密码" border="none" type="password" />
			</view>
			<view v-if="form.inviteCode" class="field-wrap invite-code-wrap">
				<text class="field-label">好友邀请码</text>
				<text class="invite-code-tip">已通过好友邀请链接自动填入</text>
				<u-input v-model="form.inviteCode" border="none" maxlength="32" readonly />
			</view>
			<u-button text="注册并登录" shape="circle" color="#d3ab72" :loading="submitting" @click="submit" />
			<view class="auth-foot">
				<text class="auth-link secondary" @click="goForgotPassword">忘记密码？</text>
				<text class="auth-link" @click="goLogin">已有账号？去登录</text>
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
	import {
		saveLoginResult
	} from '@/common/auth.js'
	import {
		finishAuthRedirect
	} from '@/common/authGuard.js'
	import {
		clearPendingInviteCode,
		normalizeInviteCode,
		resolveInviteCode
	} from '@/common/invite.js'
	import {
		getRuntimePlatform
	} from '@/common/platform.js'

	const {
		proxy
	} = getCurrentInstance()

	const form = reactive({
		phone: '',
		code: '',
		password: '',
		confirmPassword: '',
		inviteCode: ''
	})
	const redirectUrl = ref('')
	const submitting = ref(false)
	const sendingCode = ref(false)
	const countdown = ref(0)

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
		if (!form.password) {
			uni.showToast({
				title: '请设置密码',
				icon: 'none'
			})
			return
		}
		if (form.password !== form.confirmPassword) {
			uni.showToast({
				title: '两次密码不一致',
				icon: 'none'
			})
			return
		}
		submitting.value = true
		try {
			const payload = {
				phoneNo: form.phone,
				code: form.code,
				password: form.password,
				platform: getRuntimePlatform()
			}
			const inviteCode = normalizeInviteCode(form.inviteCode)
			if (inviteCode) {
				payload.inviteCode = inviteCode
			}
			const res = await proxy.$http.postJson('/app/base/auth/phoneRegister', payload)
			if (res.code !== 0 || !res.data?.token) {
				throw new Error(res.msg || '注册失败')
			}
			saveLoginResult(res.data)
			clearPendingInviteCode()
			finishAuthRedirect(redirectUrl.value)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '注册失败',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	const goLogin = () => {
		const inviteQuery = form.inviteCode ?
			`&inviteCode=${encodeURIComponent(normalizeInviteCode(form.inviteCode))}` : ''
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent(redirectUrl.value)}${inviteQuery}`
		})
	}

	const goForgotPassword = () => {
		uni.navigateTo({
			url: `/package/auth/forgot-password?redirect=${encodeURIComponent(redirectUrl.value)}`
		})
	}

	onLoad(option => {
		redirectUrl.value = option.redirect ? decodeURIComponent(option.redirect) : ''
		const inviteCode = resolveInviteCode(option)
		if (inviteCode) {
			form.inviteCode = inviteCode
		}
	})
</script>

<style lang="scss" scoped>
	.auth-page {
		min-height: 100vh;
		padding: 56rpx 32rpx;
		box-sizing: border-box;
	}

	.auth-hero {
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
		margin-top: 24rpx;
	}

	.auth-title,
	.auth-subtitle {
		display: block;
	}

	.auth-title {
		margin-top: 24rpx;
		font-size: 46rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.auth-subtitle {
		margin-top: 14rpx;
		font-size: 28rpx;
		line-height: 1.6;
		color: #918273;
	}

	.auth-card {
		padding: 34rpx 28rpx;
		margin-top: 42rpx;
		background: #ffffff;
		border-radius: 30rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.field-wrap {
		padding: 18rpx 24rpx;
		margin-bottom: 24rpx;
		background: #fbf7f1;
		border-radius: 24rpx;
		border: 2rpx solid #f1e5d2;
	}

	.field-label {
		display: block;
		margin-bottom: 8rpx;
		font-size: 24rpx;
		color: #9a8a7a;
	}

	.code-field-wrap .code-row {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.code-field-wrap .code-row .u-input {
		flex: 1;
		min-width: 0;
	}

	.code-field-wrap .code-row .u-button {
		flex-shrink: 0;
	}

	.auth-foot {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-top: 28rpx;
	}

	.auth-link {
		font-size: 26rpx;
		color: #c59d63;
	}

	.auth-link.secondary {
		color: #9a8a7a;
	}

	.invite-code-wrap {
		text-align: left;
	}

	.invite-code-tip {
		display: block;
		margin: 8rpx 0 12rpx;
		font-size: 22rpx;
		color: #9a8a7a;
		line-height: 1.5;
	}
</style>