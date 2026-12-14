export const INVITE_CODE_QUERY_KEYS = ['inviteCode', 'invitationCode', 'superiorInvitationCode']

export const normalizeInviteCode = (value = '') => {
	let code = String(value || '').trim()
	if (!code) {
		return ''
	}
	code = code.replace(/^邀请码[:：]\s*/i, '')
	code = code.replace(/^inviteCode[:：]\s*/i, '')
	code = code.replace(/^invitationCode[:：]\s*/i, '')
	code = code.replace(/\s/g, '')
	const matched = code.match(/[A-Z0-9]{4,32}/i)
	if (matched) {
		return matched[0].toUpperCase()
	}
	return code.toUpperCase()
}

const pickInviteCode = (source = {}) => {
	if (!source || typeof source !== 'object') {
		return ''
	}
	for (const key of INVITE_CODE_QUERY_KEYS) {
		const value = source[key]
		if (value !== undefined && value !== null && String(value).trim()) {
			return normalizeInviteCode(value)
		}
	}
	return ''
}

export const parseInviteCodeFromQuery = (query = {}) => pickInviteCode(query)

export const parseInviteCodeFromUrl = (url = '') => {
	if (!url) {
		return ''
	}
	try {
		const normalized = url.includes('://') ? url : `https://placeholder.local${url.startsWith('/') ? url : `/${url}`}`
		const parsed = new URL(normalized)
		const fromSearch = pickInviteCode(Object.fromEntries(parsed.searchParams.entries()))
		if (fromSearch) {
			return fromSearch
		}
		const hashQuery = parsed.hash.includes('?') ? parsed.hash.split('?')[1] : ''
		if (!hashQuery) {
			return ''
		}
		return pickInviteCode(Object.fromEntries(new URLSearchParams(hashQuery).entries()))
	} catch (error) {
		const match = url.match(/(?:inviteCode|invitationCode|superiorInvitationCode)=([^&#]+)/i)
		return match ? decodeURIComponent(match[1]).trim() : ''
	}
}

export const parseInviteCode = (source = {}) => {
	const direct = parseInviteCodeFromQuery(source)
	if (direct) {
		return direct
	}
	if (typeof source === 'string') {
		return parseInviteCodeFromUrl(source)
	}
	if (source.url) {
		return parseInviteCodeFromUrl(source.url)
	}
	return ''
}

export const buildInviteRegisterPath = (inviteCode = '') => {
	const code = normalizeInviteCode(inviteCode)
	if (!code) {
		return '/package/auth/register'
	}
	return `/package/auth/register?inviteCode=${encodeURIComponent(code)}`
}

export const getInviteLinkOrigin = (origin = '') => {
	if (origin) {
		return String(origin).replace(/\/$/, '')
	}
	return ''
}

export const buildInviteLink = (inviteCode = '', options = {}) => {
	const code = String(inviteCode || '').trim()
	const platform = options.platform || 'h5'
	const path = buildInviteRegisterPath(code)
	if (platform === 'mp') {
		return path
	}
	const resolvedOrigin = getInviteLinkOrigin(options.origin)
	return resolvedOrigin ? `${resolvedOrigin}${path}` : path
}

export const buildMiniProgramSharePath = (inviteCode = '') => buildInviteRegisterPath(inviteCode)

export const buildShareContent = ({
	copywriting = '',
	inviteCode = '',
	origin = '',
	platform = 'h5'
} = {}) => {
	const code = String(inviteCode || '').trim()
	const text = String(copywriting || '').trim()
	const inviteLink = buildInviteLink(code, {
		origin,
		platform
	})
	const lines = []
	if (text) {
		lines.push(text)
	}
	if (inviteLink) {
		lines.push(`邀请链接：${inviteLink}`)
	}
	if (code) {
		lines.push(`邀请码：${code}`)
	}
	return {
		text: lines.join('\n'),
		inviteLink,
		inviteCode: code
	}
}
