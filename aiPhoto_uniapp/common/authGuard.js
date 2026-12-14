const TABBAR_PAGES = [
	'/pages/index/index',
	'/pages/msg/msg',
	'/pages/my/my'
]

export function isLoggedIn() {
	return !!uni.getStorageSync('token')
}

export function isTabbarPage(url = '') {
	const path = String(url || '').split('?')[0]
	return TABBAR_PAGES.includes(path)
}

export function normalizeLoginRedirect(url = '') {
	const value = String(url || '').trim()
	if (!value || value.includes('/package/user/profile')) {
		return ''
	}
	return value
}

export function navigateToLogin(redirectUrl = '') {
	const redirect = normalizeLoginRedirect(redirectUrl)
	const query = redirect ? `?redirect=${encodeURIComponent(redirect)}` : ''
	uni.navigateTo({
		url: `/package/auth/login${query}`
	})
}

export function ensureLogin(redirectUrl = '') {
	if (isLoggedIn()) {
		return true
	}
	navigateToLogin(redirectUrl)
	return false
}

export function finishAuthRedirect(redirectUrl = '') {
	const redirect = normalizeLoginRedirect(redirectUrl)
	if (!redirect) {
		uni.switchTab({
			url: '/pages/my/my'
		})
		return
	}
	if (isTabbarPage(redirect)) {
		uni.switchTab({
			url: redirect.split('?')[0]
		})
		return
	}
	uni.redirectTo({
		url: redirect
	})
}
