import {
	getRuntimePlatform,
	getWechatLoginMode,
	isWechatBrowser,
	getCurrentRedirectUri
} from './platform.js'

export function saveLoginResult(data) {
	if (!data?.token) {
		return
	}
	uni.setStorageSync('token', data.token)
	if (data.user?.userId) {
		uni.setStorageSync('userId', data.user.userId)
	}
	if (data.user?.phone) {
		uni.setStorageSync('phone', data.user.phone)
	}
	if (data.user?.maOpenId) {
		uni.setStorageSync('maOpenId', data.user.maOpenId)
	}
	if (data.user?.mpOpenId) {
		uni.setStorageSync('mpOpenId', data.user.mpOpenId)
	}
}

export function clearAuthStorage() {
	uni.removeStorageSync('token')
	uni.removeStorageSync('userId')
	uni.removeStorageSync('phone')
	uni.removeStorageSync('openId')
	uni.removeStorageSync('maOpenId')
	uni.removeStorageSync('mpOpenId')
	uni.removeStorageSync('wxSessionKey')
}

export function getStoredOpenId(platform = getRuntimePlatform()) {
	if (platform === 'mp-account') {
		return uni.getStorageSync('mpOpenId') || uni.getStorageSync('openId') || ''
	}
	return uni.getStorageSync('maOpenId') || uni.getStorageSync('openId') || ''
}

export async function fetchPlatformAuthConfig(http) {
	const res = await http.get('/app/base/auth/platformConfig', {})
	if (res.code === 0 && res.data) {
		return res.data
	}
	return {}
}

export async function loginByWechatCode(http, code, platform = getRuntimePlatform()) {
	const mode = getWechatLoginMode(platform)
	const apiMap = {
		ma: '/app/base/auth/wxLogin',
		mp: '/app/base/auth/wxMpLogin',
		app: '/app/base/auth/wxAppLogin'
	}
	const api = apiMap[mode]
	if (!api) {
		throw new Error('当前平台不支持微信登录')
	}
	const res = await http.get(api, {
		code
	})
	if (res.code !== 0) {
		throw new Error(res.msg || '微信登录失败')
	}
	return res.data
}

export async function registerWechatAccount(http, payload, platform = getRuntimePlatform()) {
	const api = platform === 'mp-account' ? '/app/base/auth/wxMpRegister' : '/app/base/auth/wxJsRegister'
	const res = await http.postJson(api, payload)
	if (res.code !== 0 || !res.data?.token) {
		throw new Error(res.msg || '绑定手机号失败')
	}
	saveLoginResult(res.data)
	return res.data
}

export async function getWechatPhone(http, code, openId) {
	const res = await http.get('/app/base/auth/getWxUserPhoneNumber', {
		code,
		openId
	})
	if (res.code !== 0 || !res.data?.phoneNumber) {
		throw new Error(res.msg || '获取手机号失败')
	}
	return res.data.phoneNumber
}

export function buildMpOAuthUrl(appId, redirectUri, state = 'login') {
	const uri = encodeURIComponent(redirectUri || getCurrentRedirectUri())
	return `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${appId}&redirect_uri=${uri}&response_type=code&scope=snsapi_userinfo&state=${state}#wechat_redirect`
}

export async function ensureMpAccountOAuth(http) {
	if (!isWechatBrowser()) {
		return null
	}
	const pages = getCurrentPages()
	const currentPage = pages[pages.length - 1]
	const options = currentPage?.options || {}
	if (options.code) {
		return options.code
	}
	const config = await fetchPlatformAuthConfig(http)
	if (!config.mpAppId) {
		throw new Error('未配置公众号AppId')
	}
	if (config.mpLoginEnabled === false || config.mpLoginEnabled === 0 || config.mpLoginEnabled === '0') {
		throw new Error('公众号登录未开启')
	}
	// #ifdef H5
	window.location.href = buildMpOAuthUrl(config.mpAppId, getCurrentRedirectUri())
	// #endif
	return null
}

export async function uniWeixinLogin() {
	return new Promise((resolve, reject) => {
		uni.login({
			provider: 'weixin',
			success: resolve,
			fail: reject
		})
	})
}

export default {
	saveLoginResult,
	clearAuthStorage,
	getStoredOpenId,
	fetchPlatformAuthConfig,
	loginByWechatCode,
	registerWechatAccount,
	getWechatPhone,
	buildMpOAuthUrl,
	ensureMpAccountOAuth,
	uniWeixinLogin
}
