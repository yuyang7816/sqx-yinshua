import {
	getCurrentRedirectUri,
	getRuntimePlatform
} from './platform.js'

const PAY_SESSION_KEY = 'aiphoto_pending_pay'

export function shouldUsePayResultPage(platform = getRuntimePlatform()) {
	// #ifdef H5
	return platform === 'h5'
	// #endif
	return false
}

export function buildH5PayReturnUri({
	bizType,
	orderNo = '',
	orderId = '',
	returnPath = ''
} = {}) {
	// #ifdef H5
	const params = new URLSearchParams()
	params.set('bizType', bizType)
	if (orderNo) {
		params.set('orderNo', orderNo)
	}
	if (orderId) {
		params.set('orderId', String(orderId))
	}
	if (returnPath) {
		params.set('returnPath', returnPath)
	}
	return `${window.location.origin}/package/pay/result?${params.toString()}`
	// #endif
	return ''
}

export function resolvePayRedirectUri({
	bizType,
	orderNo = '',
	orderId = '',
	returnPath = '',
	platform = getRuntimePlatform(),
	fallback = getCurrentRedirectUri()
} = {}) {
	if (shouldUsePayResultPage(platform)) {
		return buildH5PayReturnUri({
			bizType,
			orderNo,
			orderId,
			returnPath
		})
	}
	return fallback
}

export function savePendingPaySession(session = {}) {
	// #ifdef H5
	try {
		sessionStorage.setItem(PAY_SESSION_KEY, JSON.stringify({
			...session,
			createdAt: Date.now()
		}))
	} catch (error) {
		// ignore storage errors
	}
	// #endif
}

export function getPendingPaySession() {
	// #ifdef H5
	try {
		const raw = sessionStorage.getItem(PAY_SESSION_KEY)
		return raw ? JSON.parse(raw) : null
	} catch (error) {
		return null
	}
	// #endif
	return null
}

export function clearPendingPaySession() {
	// #ifdef H5
	try {
		sessionStorage.removeItem(PAY_SESSION_KEY)
	} catch (error) {
		// ignore storage errors
	}
	// #endif
}

export async function queryPayStatus(http, {
	bizType,
	orderNo,
	orderId
}) {
	const res = await http.postJson('/app/pay/queryStatus', {
		bizType,
		orderNo,
		orderId
	})
	if (res.code !== 0) {
		throw new Error(res.msg || '查询支付结果失败')
	}
	return res.data || {}
}

export function mapPayStatusMeta(status) {
	const map = {
		pending: {
			title: '支付确认中',
			desc: '正在确认支付结果，请稍候',
			icon: 'clock',
			color: '#d3ab72'
		},
		paid: {
			title: '支付成功',
			desc: '支付已完成',
			icon: 'checkmark-circle-fill',
			color: '#36c66a'
		},
		failed: {
			title: '支付失败',
			desc: '支付未完成，请重试',
			icon: 'close-circle-fill',
			color: '#e85d5d'
		},
		canceled: {
			title: '已取消',
			desc: '订单或充值已取消',
			icon: 'info-circle-fill',
			color: '#9a8f82'
		},
		refunded: {
			title: '已退款',
			desc: '该笔交易已退款',
			icon: 'info-circle-fill',
			color: '#9a8f82'
		}
	}
	return map[status] || map.pending
}

export default {
	shouldUsePayResultPage,
	buildH5PayReturnUri,
	resolvePayRedirectUri,
	savePendingPaySession,
	getPendingPaySession,
	clearPendingPaySession,
	queryPayStatus,
	mapPayStatusMeta
}
