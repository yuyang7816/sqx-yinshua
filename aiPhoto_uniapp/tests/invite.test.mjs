import test from 'node:test'
import assert from 'node:assert/strict'
import {
	buildInviteLink,
	buildInviteRegisterPath,
	buildMiniProgramSharePath,
	buildShareContent,
	parseInviteCode,
	parseInviteCodeFromQuery,
	parseInviteCodeFromUrl,
	normalizeInviteCode
} from '../common/inviteCore.js'

test('buildInviteRegisterPath includes invite code', () => {
	assert.equal(
		buildInviteRegisterPath('ABC123'),
		'/package/auth/register?inviteCode=ABC123'
	)
	assert.equal(buildInviteRegisterPath(''), '/package/auth/register')
})

test('parseInviteCodeFromQuery supports multiple keys', () => {
	assert.equal(parseInviteCodeFromQuery({
		inviteCode: 'A1'
	}), 'A1')
	assert.equal(parseInviteCodeFromQuery({
		invitationCode: 'B2'
	}), 'B2')
	assert.equal(parseInviteCodeFromQuery({
		superiorInvitationCode: 'C3'
	}), 'C3')
})

test('parseInviteCodeFromUrl reads query and hash params', () => {
	assert.equal(
		parseInviteCodeFromUrl('https://demo.com/package/auth/register?inviteCode=XYZ9'),
		'XYZ9'
	)
	assert.equal(
		parseInviteCodeFromUrl('https://demo.com/#/package/auth/register?inviteCode=HASH1'),
		'HASH1'
	)
})

test('H5 invite link uses absolute url with invite code', () => {
	const link = buildInviteLink('H5CODE', {
		platform: 'h5',
		origin: 'https://demo.com'
	})
	assert.equal(link, 'https://demo.com/package/auth/register?inviteCode=H5CODE')
})

test('App invite link uses absolute url with invite code', () => {
	const link = buildInviteLink('APPCODE', {
		platform: 'app',
		origin: 'https://demo.com'
	})
	assert.equal(link, 'https://demo.com/package/auth/register?inviteCode=APPCODE')
})

test('Mini program invite link keeps register path with invite code', () => {
	const link = buildInviteLink('MPCODE', {
		platform: 'mp'
	})
	assert.equal(link, '/package/auth/register?inviteCode=MPCODE')
	assert.equal(buildMiniProgramSharePath('MPCODE'), '/package/auth/register?inviteCode=MPCODE')
})

test('buildShareContent always includes invite link and invite code', () => {
	const h5Share = buildShareContent({
		copywriting: '一起来修复老照片',
		inviteCode: 'H5CODE',
		platform: 'h5',
		origin: 'https://demo.com'
	})
	assert.match(h5Share.text, /一起来修复老照片/)
	assert.match(h5Share.text, /邀请链接：https:\/\/demo.com\/package\/auth\/register\?inviteCode=H5CODE/)
	assert.match(h5Share.text, /邀请码：H5CODE/)

	const mpShare = buildShareContent({
		copywriting: '小程序邀请',
		inviteCode: 'MPCODE',
		platform: 'mp'
	})
	assert.match(mpShare.text, /邀请链接：\/package\/auth\/register\?inviteCode=MPCODE/)
	assert.match(mpShare.text, /邀请码：MPCODE/)

	const appShare = buildShareContent({
		copywriting: 'App 邀请',
		inviteCode: 'APPCODE',
		platform: 'app',
		origin: 'https://demo.com'
	})
	assert.match(appShare.text, /邀请链接：https:\/\/demo.com\/package\/auth\/register\?inviteCode=APPCODE/)
	assert.match(appShare.text, /邀请码：APPCODE/)
})

	test('parseInviteCode resolves from query object', () => {
		assert.equal(parseInviteCode({ inviteCode: 'FROM_QUERY' }), 'FROM_QUERY')
		assert.equal(parseInviteCode('https://demo.com/register?inviteCode=FROM_URL'), 'FROM_URL')
	})

	test('normalizeInviteCode strips label text', () => {
		assert.equal(normalizeInviteCode('邀请码：ABC123'), 'ABC123')
		assert.equal(normalizeInviteCode('inviteCode:XYZ789'), 'XYZ789')
	})
