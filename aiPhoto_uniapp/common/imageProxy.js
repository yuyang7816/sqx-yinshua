import config from './config.js'

const ABSOLUTE_URL_PATTERN = /^https?:\/\//i

export const toAbsoluteImageUrl = (url = '', apiHost = config.APIHOST) => {
	if (!url) {
		return ''
	}
	if (ABSOLUTE_URL_PATTERN.test(url) || url.startsWith('/static/') || url.startsWith('blob:') || url.startsWith('data:')) {
		return url
	}
	if (url.startsWith('/')) {
		return `${apiHost}${url}`
	}
	return url
}

export const isCrossOriginImageUrl = (url = '', apiHost = config.APIHOST) => {
	if (!url || url.startsWith('/static/') || url.startsWith('blob:') || url.startsWith('data:')) {
		return false
	}
	// #ifdef H5
	if (typeof window === 'undefined' || !window.location?.origin) {
		return ABSOLUTE_URL_PATTERN.test(url)
	}
	try {
		const absoluteUrl = toAbsoluteImageUrl(url, apiHost)
		return new URL(absoluteUrl).origin !== window.location.origin
	} catch (error) {
		return false
	}
	// #endif
	// #ifndef H5
	return ABSOLUTE_URL_PATTERN.test(url)
	// #endif
}

export const buildImageProxyUrl = (url = '', apiHost = config.APIHOST) => {
	const absoluteUrl = toAbsoluteImageUrl(url, apiHost)
	if (!absoluteUrl || !isCrossOriginImageUrl(absoluteUrl, apiHost)) {
		return absoluteUrl
	}
	return `${apiHost}/app/base/file/proxy?url=${encodeURIComponent(absoluteUrl)}`
}

export const downloadRemoteImage = (url = '', apiHost = config.APIHOST) => new Promise((resolve, reject) => {
	if (!url) {
		resolve('')
		return
	}
	const requestUrl = buildImageProxyUrl(url, apiHost)
	uni.downloadFile({
		url: requestUrl,
		success: res => {
			if ((res.statusCode === 200 || res.statusCode === 304) && res.tempFilePath) {
				resolve(res.tempFilePath)
				return
			}
			reject(new Error(`download failed: ${res.statusCode || 'unknown'}`))
		},
		fail: reject
	})
})

export default {
	toAbsoluteImageUrl,
	isCrossOriginImageUrl,
	buildImageProxyUrl,
	downloadRemoteImage
}
