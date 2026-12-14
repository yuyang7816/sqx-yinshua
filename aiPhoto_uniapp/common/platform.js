const CLIENT_TYPE = '1'
let balancePayEnabled = false
let userWalletEnabled = false
let mpLoginEnabled = true

export function setBalancePayEnabled(value) {
	balancePayEnabled = !!value
}

export function isBalancePayEnabled() {
	return balancePayEnabled
}

export function setUserWalletEnabled(value) {
	userWalletEnabled = !!value
}

export function isUserWalletEnabled() {
	return userWalletEnabled
}

export function setMpLoginEnabled(value) {
	mpLoginEnabled = !!value
}

export function isMpLoginEnabled() {
	return mpLoginEnabled
}

export function canUseBalancePay() {
	return userWalletEnabled && balancePayEnabled
}

export function getClientType() {
	return CLIENT_TYPE
}

export function getRuntimePlatform() {
	// #ifdef MP-WEIXIN
	return 'mp'
	// #endif
	// #ifdef APP-PLUS
	return 'app'
	// #endif
	// #ifdef H5
	if (isWechatBrowser()) {
		return 'mp-account'
	}
	return 'h5'
	// #endif
	return 'h5'
}

export function isWechatBrowser() {
	// #ifdef H5
	return /MicroMessenger/i.test(window.navigator.userAgent || '')
	// #endif
	return false
}

export function getPlatformLabel(platform = getRuntimePlatform()) {
	const map = {
		mp: '微信小程序',
		'mp-account': '微信公众号',
		h5: 'H5',
		app: 'App'
	}
	return map[platform] || platform
}

export function supportsWechatPay(platform = getRuntimePlatform()) {
	if (platform === 'mp-account' && !mpLoginEnabled) {
		return false
	}
	return platform === 'mp' || platform === 'mp-account' || platform === 'app'
}

export function getSupportedPayChannels(platform = getRuntimePlatform()) {
	const channels = []
	if (canUseBalancePay()) {
		channels.push('balance')
	}
	if (supportsWechatPay(platform)) {
		channels.unshift('wechat')
	}
	if (platform === 'h5' || platform === 'app') {
		channels.push('alipay')
	}
	return Array.from(new Set(channels))
}

export function getDefaultPayChannel(platform = getRuntimePlatform()) {
	const channels = getSupportedPayChannels(platform)
	return channels.includes('wechat') ? 'wechat' : channels[0]
}

export function supportsWechatLogin(platform = getRuntimePlatform()) {
	if (platform === 'mp-account' && !mpLoginEnabled) {
		return false
	}
	return platform === 'mp' || platform === 'mp-account' || platform === 'app'
}

export function getWechatLoginMode(platform = getRuntimePlatform()) {
	if (platform === 'mp') {
		return 'ma'
	}
	if (platform === 'mp-account') {
		return 'mp'
	}
	if (platform === 'app') {
		return 'app'
	}
	return ''
}

export function getCurrentRedirectUri() {
	// #ifdef H5
	return window.location.href.split('#')[0]
	// #endif
	return ''
}

export default {
	getClientType,
	getRuntimePlatform,
	isWechatBrowser,
	getPlatformLabel,
	setBalancePayEnabled,
	isBalancePayEnabled,
	setUserWalletEnabled,
	isUserWalletEnabled,
	setMpLoginEnabled,
	isMpLoginEnabled,
	canUseBalancePay,
	getSupportedPayChannels,
	getDefaultPayChannel,
	supportsWechatPay,
	supportsWechatLogin,
	getWechatLoginMode,
	getCurrentRedirectUri
}
