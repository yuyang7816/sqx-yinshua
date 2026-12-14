export const MY_TAB_INDEX = 2

const formatBadgeText = count => {
	const value = Number(count || 0)
	if (value <= 0) {
		return ''
	}
	return value > 99 ? '99+' : String(value)
}

export const applyTabBarBadge = count => {
	const text = formatBadgeText(count)
	if (text) {
		uni.setTabBarBadge({
			index: MY_TAB_INDEX,
			text,
			fail: () => {}
		})
		return
	}
	uni.removeTabBarBadge({
		index: MY_TAB_INDEX,
		fail: () => {}
	})
}

export const fetchUnreadSummary = async http => {
	if (!uni.getStorageSync('token')) {
		return {
			totalUnread: 0,
			messageUnread: 0,
			csUnread: 0
		}
	}
	try {
		const res = await http.get('/app/photo/notify/unread/count', {})
		if (res.code === 0 && res.data) {
			return {
				totalUnread: Number(res.data.totalUnread || 0),
				messageUnread: Number(res.data.messageUnread || 0),
				csUnread: Number(res.data.csUnread || 0)
			}
		}
	} catch (error) {
		console.error('fetchUnreadSummary failed', error)
	}
	return {
		totalUnread: 0,
		messageUnread: 0,
		csUnread: 0
	}
}

export const refreshNotifyBadge = async http => {
	const summary = await fetchUnreadSummary(http)
	applyTabBarBadge(summary.totalUnread)
	uni.$emit('notify-unread-changed', summary)
	return summary
}

export const markMessageRead = async (http, messageId) => {
	if (!messageId) {
		return
	}
	try {
		await http.postJson('/app/photo/notify/read', {
			messageId
		})
	} catch (error) {
		console.error('markMessageRead failed', error)
	}
}

export const requestNotifySubscribe = async http => {
	// #ifdef MP-WEIXIN
	try {
		const res = await http.get('/app/photo/notify/config', {})
		const tmplIds = res.code === 0 && Array.isArray(res.data?.subscribeTemplateIds) ?
			res.data.subscribeTemplateIds.filter(Boolean) :
			[]
		if (!tmplIds.length) {
			return
		}
		await uni.requestSubscribeMessage({
			tmplIds
		})
	} catch (error) {
		console.warn('requestNotifySubscribe skipped', error)
	}
	// #endif
}

export const bindNotifyRefresh = callback => {
	uni.$on('notify-unread-changed', callback)
}

export const unbindNotifyRefresh = callback => {
	uni.$off('notify-unread-changed', callback)
}
