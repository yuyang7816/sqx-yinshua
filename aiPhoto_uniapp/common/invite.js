import {
	getRuntimePlatform
} from '@/common/platform.js'
import {
	buildInviteLink as buildInviteLinkCore,
	buildInviteRegisterPath,
	buildMiniProgramSharePath,
	buildShareContent as buildShareContentCore,
	getInviteLinkOrigin as getInviteLinkOriginCore,
	parseInviteCode,
	parseInviteCodeFromQuery,
	parseInviteCodeFromUrl,
	INVITE_CODE_QUERY_KEYS,
	normalizeInviteCode
} from '@/common/inviteCore.js'

export {
	INVITE_CODE_QUERY_KEYS,
	parseInviteCode,
	parseInviteCodeFromQuery,
	parseInviteCodeFromUrl,
	buildInviteRegisterPath,
	buildMiniProgramSharePath,
	normalizeInviteCode
}

export const PENDING_INVITE_CODE_KEY = 'pendingInviteCode'

export const getInviteLinkOrigin = (origin = '') => {
	const resolved = getInviteLinkOriginCore(origin)
	if (resolved) {
		return resolved
	}
	// #ifdef H5
	if (typeof window !== 'undefined' && window.location?.origin) {
		return window.location.origin
	}
	// #endif
	return ''
}

export const buildInviteLink = (inviteCode = '', options = {}) => buildInviteLinkCore(inviteCode, {
	...options,
	platform: options.platform || getRuntimePlatform(),
	origin: getInviteLinkOrigin(options.origin)
})

export const buildShareContent = (options = {}) => buildShareContentCore({
	...options,
	platform: options.platform || getRuntimePlatform(),
	origin: getInviteLinkOrigin(options.origin)
})

export const rememberPendingInviteCode = (inviteCode = '') => {
	const code = normalizeInviteCode(inviteCode)
	if (!code) {
		return ''
	}
	uni.setStorageSync(PENDING_INVITE_CODE_KEY, code)
	return code
}

export const readPendingInviteCode = () => {
	try {
		return String(uni.getStorageSync(PENDING_INVITE_CODE_KEY) || '').trim()
	} catch (error) {
		return ''
	}
}

export const clearPendingInviteCode = () => {
	try {
		uni.removeStorageSync(PENDING_INVITE_CODE_KEY)
	} catch (error) {
		// ignore
	}
}

export const resolveInviteCode = (options = {}) => {
	const fromOptions = normalizeInviteCode(parseInviteCode(options))
	if (fromOptions) {
		rememberPendingInviteCode(fromOptions)
		return fromOptions
	}
	return normalizeInviteCode(readPendingInviteCode())
}

export default {
	INVITE_CODE_QUERY_KEYS,
	PENDING_INVITE_CODE_KEY,
	parseInviteCode,
	parseInviteCodeFromQuery,
	parseInviteCodeFromUrl,
	buildInviteRegisterPath,
	buildInviteLink,
	buildMiniProgramSharePath,
	buildShareContent,
	rememberPendingInviteCode,
	readPendingInviteCode,
	clearPendingInviteCode,
	resolveInviteCode,
	getInviteLinkOrigin,
	normalizeInviteCode
}
