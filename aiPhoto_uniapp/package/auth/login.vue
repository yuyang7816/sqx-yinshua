<template>
	<view class="auth-page">
		<view class="auth-hero">
			<image src="/static/logo.png" mode="aspectFit" style="border-radius: 12rpx;width:120rpx;height:120rpx" />
			<text class="auth-title">欢迎回来</text>
			<text class="auth-subtitle">登录后可查看修复记录、订单和会员权益</text>
			<!-- <text v-if="!isMiniProgram" class="platform-tag">当前环境：{{ platformLabel }}</text> -->
		</view>

		<view v-if="isMiniProgram" class="auth-card mp-login-card">
			<text class="mp-login-tip">使用微信授权手机号，即可快速登录</text>
			<button class="mp-login-btn" open-type="getPhoneNumber" :loading="wxLoading" :disabled="wxLoading"
				@getphonenumber="handleMpOneClickLogin">微信一键登录</button>
		</view>

		<template v-else>
			<view class="auth-card">
				<view class="field-wrap">
					<text class="field-label">手机号</text>
					<u-input v-model="form.phone" placeholder="请输入手机号" border="none" maxlength="11" />
				</view>
				<view class="field-wrap">
					<text class="field-label">密码</text>
					<u-input v-model="form.password" placeholder="请输入密码" border="none" type="password" />
				</view>
				<u-button text="登录" shape="circle" color="#d3ab72" :loading="submitting" @click="submit" />
				<view class="auth-foot">
					<text class="auth-link secondary" @click="goForgotPassword">忘记密码？</text>
					<text class="auth-link" @click="goRegister">还没有账号？去注册</text>
				</view>
			</view>
			<view v-if="showWechatLogin" class="auth-card wechat-card">
				<u-button text="微信一键登录" shape="circle" color="#36c66a" :loading="wxLoading" @click="handleWechatLogin" />
				<button v-if="needPhoneBind" class="wx-phone-btn" open-type="getPhoneNumber"
					@getphonenumber="handleGetPhoneNumber">授权手机号完成登录</button>
			</view>
		</template>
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
		getRuntimePlatform,
		getPlatformLabel,
		supportsWechatLogin,
		isMpLoginEnabled
	} from '@/common/platform.js'
	import {
		saveLoginResult,
		loginByWechatCode,
		getWechatPhone,
		ensureMpAccountOAuth,
		uniWeixinLogin
	} from '@/common/auth.js'
	import {
		syncWalletConfig
	} from '@/common/wallet.js'
	import {
		finishAuthRedirect
	} from '@/common/authGuard.js'
	import {
		clearPendingInviteCode,
		normalizeInviteCode,
		readPendingInviteCode,
		resolveInviteCode
	} from '@/common/invite.js'

	const {
		proxy
	} = getCurrentInstance()

	const form = reactive({
		phone: '',
		password: ''
	})
	const redirectUrl = ref('')
	const submitting = ref(false)
	const wxLoading = ref(false)
	const needPhoneBind = ref(false)
	const pendingWxSession = ref(null)
	const pendingInviteCode = ref('')
	const runtimePlatform = ref(getRuntimePlatform())

	const platformLabel = computed(() => getPlatformLabel(runtimePlatform.value))
	const isMiniProgram = computed(() => runtimePlatform.value === 'mp')
	const showWechatLogin = computed(() => supportsWechatLogin(runtimePlatform.value))

	const buildRegisterPayload = (openId, phone) => {
		const payload = {
			openId,
			phone,
			username: `用户${phone.slice(-4)}`
		}
		const inviteCode = normalizeInviteCode(pendingInviteCode.value || readPendingInviteCode())
		if (inviteCode) {
			payload.inviteCode = inviteCode
		}
		return payload
	}

	const finishLogin = () => {
		finishAuthRedirect(redirectUrl.value)
	}

	const handleWxLoginResult = async wxData => {
		if (wxData?.bindPhone && wxData?.loginVO?.token) {
			saveLoginResult(wxData.loginVO)
			if (wxData.openid) {
				const key = runtimePlatform.value === 'mp-account' ? 'mpOpenId' : 'maOpenId'
				uni.setStorageSync(key, wxData.openid)
			}
			finishLogin()
			return false
		}
		needPhoneBind.value = true
		pendingWxSession.value = wxData
		if (wxData?.openid) {
			uni.setStorageSync('openId', wxData.openid)
		}
		if (wxData?.sessionKey) {
			uni.setStorageSync('wxSessionKey', wxData.sessionKey)
		}
		uni.showToast({
			title: '请授权手机号完成登录',
			icon: 'none'
		})
		return true
	}

	const handleMpOneClickLogin = async event => {
		const detail = event?.detail || {}
		if (detail.errMsg && !detail.errMsg.includes('ok')) {
			uni.showToast({
				title: '需要授权手机号才能登录',
				icon: 'none'
			})
			return
		}
		if (wxLoading.value) {
			return
		}
		wxLoading.value = true
		try {
			const loginRes = await uniWeixinLogin()
			const wxData = await loginByWechatCode(proxy.$http, loginRes.code, 'mp')
			if (wxData?.bindPhone && wxData?.loginVO?.token) {
				saveLoginResult(wxData.loginVO)
				if (wxData.openid) {
					uni.setStorageSync('maOpenId', wxData.openid)
				}
				finishLogin()
				return
			}
			if (!wxData?.openid) {
				throw new Error('微信登录失败')
			}
			const phone = await getWechatPhone(proxy.$http, detail.code, wxData.openid)
			const res = await proxy.$http.postJson('/app/base/auth/wxJsRegister', buildRegisterPayload(wxData.openid,
				phone))
			if (res.code !== 0 || !res.data?.token) {
				throw new Error(res.msg || '登录失败')
			}
			saveLoginResult(res.data)
			clearPendingInviteCode()
			if (wxData.openid) {
				uni.setStorageSync('maOpenId', wxData.openid)
			}
			finishLogin()
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '登录失败',
				icon: 'none'
			})
		} finally {
			wxLoading.value = false
		}
	}

	const handleWechatLogin = async () => {
		if (wxLoading.value) {
			return
		}
		wxLoading.value = true
		try {
			if (runtimePlatform.value === 'mp-account') {
				const code = await ensureMpAccountOAuth(proxy.$http)
				if (!code) {
					return
				}
				const wxData = await loginByWechatCode(proxy.$http, code, runtimePlatform.value)
				await handleWxLoginResult(wxData)
				return
			}
			const loginRes = await uniWeixinLogin()
			const wxData = await loginByWechatCode(proxy.$http, loginRes.code, runtimePlatform.value)
			await handleWxLoginResult(wxData)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '微信登录失败',
				icon: 'none'
			})
		} finally {
			wxLoading.value = false
		}
	}

	const handleGetPhoneNumber = async event => {
		if (!pendingWxSession.value?.openid) {
			return
		}
		const detail = event?.detail || {}
		if (detail.errMsg && !detail.errMsg.includes('ok')) {
			uni.showToast({
				title: '需要授权手机号才能登录',
				icon: 'none'
			})
			return
		}
		wxLoading.value = true
		try {
			const phone = await getWechatPhone(proxy.$http, detail.code, pendingWxSession.value.openid)
			const registerApi = runtimePlatform.value === 'mp-account' ? 'wxMpRegister' : 'wxJsRegister'
			const res = await proxy.$http.postJson(`/app/base/auth/${registerApi}`, buildRegisterPayload(pendingWxSession
				.value.openid, phone))
			if (res.code !== 0 || !res.data?.token) {
				throw new Error(res.msg || '绑定手机号失败')
			}
			saveLoginResult(res.data)
			clearPendingInviteCode()
			needPhoneBind.value = false
			pendingWxSession.value = null
			finishLogin()
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '绑定手机号失败',
				icon: 'none'
			})
		} finally {
			wxLoading.value = false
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
		if (!form.password) {
			uni.showToast({
				title: '请输入密码',
				icon: 'none'
			})
			return
		}
		submitting.value = true
		try {
			const res = await proxy.$http.postJson('/app/base/auth/phonePasswordLogin', {
				phoneNo: form.phone,
				password: form.password
			})
			if (res.code !== 0 || !res.data?.token) {
				throw new Error(res.msg || '登录失败')
			}
			saveLoginResult(res.data)
			finishLogin()
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '手机号或密码错误',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	const goRegister = () => {
		const inviteQuery = pendingInviteCode.value ?
			`&inviteCode=${encodeURIComponent(pendingInviteCode.value)}` : ''
		uni.navigateTo({
			url: `/package/auth/register?redirect=${encodeURIComponent(redirectUrl.value)}${inviteQuery}`
		})
	}

	const goForgotPassword = () => {
		uni.navigateTo({
			url: `/package/auth/forgot-password?redirect=${encodeURIComponent(redirectUrl.value)}`
		})
	}

	const tryMpAccountAutoLogin = async () => {
		if (runtimePlatform.value !== 'mp-account' || !isMpLoginEnabled()) {
			return
		}
		const pages = getCurrentPages()
		const currentPage = pages[pages.length - 1]
		const code = currentPage?.options?.code
		if (!code) {
			return
		}
		wxLoading.value = true
		try {
			const wxData = await loginByWechatCode(proxy.$http, code, runtimePlatform.value)
			await handleWxLoginResult(wxData)
		} catch (error) {
			console.error('mp account auto login failed', error)
		} finally {
			wxLoading.value = false
		}
	}

	onLoad(async option => {
		redirectUrl.value = option.redirect ? decodeURIComponent(option.redirect) : ''
		runtimePlatform.value = getRuntimePlatform()
		pendingInviteCode.value = resolveInviteCode(option)
		await syncWalletConfig(proxy.$http)
		tryMpAccountAutoLogin()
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
		margin-top: 36rpx;
	}

	.auth-title,
	.auth-subtitle,
	.platform-tag,
	.mp-login-tip {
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

	.platform-tag {
		margin-top: 12rpx;
		font-size: 22rpx;
		color: #b8aa9a;
	}

	.auth-card {
		padding: 34rpx 28rpx;
		margin-top: 42rpx;
		background: #ffffff;
		border-radius: 30rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.mp-login-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 48rpx 36rpx;
	}

	.mp-login-tip {
		margin-bottom: 36rpx;
		font-size: 26rpx;
		line-height: 1.7;
		color: #918273;
		text-align: center;
	}

	.mp-login-btn {
		width: 100%;
		height: 88rpx;
		line-height: 88rpx;
		border-radius: 999rpx;
		background: #36c66a;
		color: #ffffff;
		font-size: 30rpx;
		font-weight: 600;
		border: none;
	}

	.mp-login-btn::after {
		border: none;
	}

	.wechat-card {
		margin-top: 24rpx;
	}

	.wx-phone-btn {
		margin-top: 20rpx;
		height: 84rpx;
		line-height: 84rpx;
		border-radius: 999rpx;
		background: #ffffff;
		color: #36c66a;
		font-size: 28rpx;
		border: 2rpx solid #36c66a;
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
</style>