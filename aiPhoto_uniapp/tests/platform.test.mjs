import test from 'node:test'
import assert from 'node:assert/strict'
import {
	getSupportedPayChannels,
	setMpLoginEnabled,
	supportsWechatPay
} from '../common/platform.js'

test('supportsWechatPay hides mp-account wechat when mp login disabled', () => {
	setMpLoginEnabled(false)
	assert.equal(supportsWechatPay('mp-account'), false)
	assert.equal(supportsWechatPay('mp'), true)
	assert.equal(supportsWechatPay('app'), true)
	assert.deepEqual(getSupportedPayChannels('mp-account'), [])
})

test('supportsWechatPay keeps mp-account wechat when mp login enabled', () => {
	setMpLoginEnabled(true)
	assert.equal(supportsWechatPay('mp-account'), true)
	assert.deepEqual(getSupportedPayChannels('mp-account'), ['wechat'])
})
