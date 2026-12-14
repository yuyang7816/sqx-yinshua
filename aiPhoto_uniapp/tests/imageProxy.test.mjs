import test from 'node:test'
import assert from 'node:assert/strict'
import {
	buildImageProxyUrl,
	isCrossOriginImageUrl,
	toAbsoluteImageUrl
} from '../common/imageProxy.js'

const API_HOST = 'https://aixiangce.xianmaxiong.com/sqx_fast'

test('toAbsoluteImageUrl resolves relative api paths', () => {
	assert.equal(
		toAbsoluteImageUrl('/file/uploadPath/demo.jpg', API_HOST),
		'https://aixiangce.xianmaxiong.com/sqx_fast/file/uploadPath/demo.jpg'
	)
	assert.equal(
		toAbsoluteImageUrl('https://tu.mianyuuiju.com/demo.png', API_HOST),
		'https://tu.mianyuuiju.com/demo.png'
	)
})

test('buildImageProxyUrl proxies cross-origin images on H5', () => {
	const originalWindow = globalThis.window
	globalThis.window = {
		location: {
			origin: 'https://aixiangce.xianmaxiong.com'
		}
	}
	try {
		const remoteUrl = 'https://tu.mianyuuiju.com/2026/07/08/demo.png'
		assert.equal(isCrossOriginImageUrl(remoteUrl, API_HOST), true)
		assert.equal(
			buildImageProxyUrl(remoteUrl, API_HOST),
			`${API_HOST}/app/base/file/proxy?url=${encodeURIComponent(remoteUrl)}`
		)
		const sameOriginUrl = `${API_HOST}/file/uploadPath/demo.jpg`
		assert.equal(isCrossOriginImageUrl(sameOriginUrl, API_HOST), false)
		assert.equal(buildImageProxyUrl(sameOriginUrl, API_HOST), sameOriginUrl)
	} finally {
		globalThis.window = originalWindow
	}
})
