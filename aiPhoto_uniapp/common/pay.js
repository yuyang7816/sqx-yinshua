import {
	getRuntimePlatform,
	getCurrentRedirectUri,
	getDefaultPayChannel
} from './platform.js'
import {
	resolvePayRedirectUri,
	savePendingPaySession,
	clearPendingPaySession
} from './payResult.js'

function parsePayPayload(payload) {
	if (!payload) {
		return null
	}
	if (typeof payload === 'object') {
		return payload
	}
	try {
		return JSON.parse(payload)
	} catch (error) {
		return {
			raw: payload
		}
	}
}

function mapWxPayParams(payload) {
	return {
		timeStamp: payload.timeStamp || payload.timestamp || '',
		nonceStr: payload.nonceStr || payload.noncestr || '',
		package: payload.packageValue || payload.package || payload.prepayId || '',
		signType: payload.signType || payload.sign_type || 'MD5',
		paySign: payload.paySign || payload.sign || ''
	}
}

function submitAlipayForm(html) {
	// #ifdef H5
	const wrapper = document.createElement('div')
	wrapper.style.display = 'none'
	wrapper.innerHTML = html
	document.body.appendChild(wrapper)
	const form = wrapper.querySelector('form')
	if (form) {
		form.submit()
		return
	}
	document.body.removeChild(wrapper)
	throw new Error('支付宝支付表单无效')
	// #endif
	throw new Error('当前平台不支持支付宝网页支付')
}

function invokeWeixinJsApiPay(params) {
	// #ifdef H5
	return new Promise((resolve, reject) => {
		const payRequest = () => {
			window.WeixinJSBridge.invoke('getBrandWCPayRequest', {
				appId: params.appId,
				timeStamp: params.timeStamp || params.timestamp,
				nonceStr: params.nonceStr || params.noncestr,
				package: params.packageValue || params.package,
				signType: params.signType || params.sign_type || 'MD5',
				paySign: params.paySign || params.sign
			}, res => {
				if (res.err_msg === 'get_brand_wcpay_request:ok') {
					resolve(res)
					return
				}
				reject(new Error(res.err_msg || '微信支付失败'))
			})
		}
		if (typeof window.WeixinJSBridge === 'undefined') {
			document.addEventListener('WeixinJSBridgeReady', payRequest, false)
			return
		}
		payRequest()
	})
	// #endif
	return Promise.reject(new Error('当前环境不支持公众号支付'))
}

export async function launchThirdPartyPay(payChannel, payPayload, platform = getRuntimePlatform()) {
	const payload = parsePayPayload(payPayload)
	if (payChannel === 'wechat') {
		if (platform === 'mp-account') {
			await invokeWeixinJsApiPay(payload)
			return {
				redirected: false
			}
		}
		if (platform === 'h5' && (payload.mwebUrl || payload.mweb_url)) {
			// #ifdef H5
			window.location.href = payload.mwebUrl || payload.mweb_url
			return {
				redirected: true
			}
			// #endif
		}
		const wxParams = mapWxPayParams(payload)
		await new Promise((resolve, reject) => {
			uni.requestPayment({
				provider: 'wxpay',
				...wxParams,
				success: resolve,
				fail: reject
			})
		})
		return {
			redirected: false
		}
	}
	if (payChannel === 'alipay') {
		if (platform === 'h5') {
			submitAlipayForm(payload.raw || payPayload)
			return {
				redirected: true
			}
		}
		await new Promise((resolve, reject) => {
			uni.requestPayment({
				provider: 'alipay',
				orderInfo: payload.orderInfo || payload.raw || payPayload,
				success: resolve,
				fail: reject
			})
		})
		return {
			redirected: false
		}
	}
	return {
		redirected: false
	}
}

export async function requestOrderPay(http, {
	orderId,
	payChannel,
	platform = getRuntimePlatform(),
	redirectUri,
	returnPath = ''
}) {
	const resolvedRedirectUri = redirectUri || resolvePayRedirectUri({
		bizType: 'order',
		orderId,
		returnPath: returnPath || (orderId ? `/package/user/order-detail?id=${orderId}` : '/package/user/order'),
		platform
	})
	const res = await http.postJson('/app/photo/order/pay', {
		orderId,
		payChannel,
		platform,
		redirectUri: resolvedRedirectUri
	})
	if (res.code !== 0) {
		throw new Error(res.msg || '支付失败')
	}
	const data = res.data || {}
	if (data.needLaunchPay && data.payPayload) {
		savePendingPaySession({
			bizType: 'order',
			orderId,
			orderNo: data.orderNo,
			payChannel,
			returnPath: returnPath || (orderId ? `/package/user/order-detail?id=${orderId}` : '/package/user/order')
		})
		const launchResult = await launchThirdPartyPay(payChannel, data.payPayload, platform)
		if (launchResult?.redirected) {
			return {
				...data,
				redirected: true
			}
		}
		clearPendingPaySession()
	}
	return data
}

export function getPayLabelMap() {
	return {
		wechat: '微信支付',
		alipay: '支付宝支付',
		balance: '余额支付'
	}
}

export default {
	launchThirdPartyPay,
	requestOrderPay,
	getPayLabelMap,
	getDefaultPayChannel
}
