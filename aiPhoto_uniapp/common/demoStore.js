import {
	defaultService,
	getServiceByTitle
} from '@/common/serviceCatalog.js'

const STORAGE_KEYS = {
	selectedService: 'demoSelectedService',
	settings: 'demoSettings',
	auth: 'demoAuthInfo',
	vip: 'demoVipInfo',
	invite: 'demoInviteInfo',
	repairDraft: 'demoRepairDraft',
	repairRecords: 'demoRepairRecords',
	orders: 'demoOrders',
	feedbacks: 'demoFeedbacks'
}

const SERVICE_TAG_MAP = {
	'老照片修复': [{
		text: '破损修复',
		bg: '#fff1e2',
		color: '#ff8a2b'
	}],
	'高清超清': [{
		text: '高清超清',
		bg: '#edf3ff',
		color: '#4d87ff'
	}],
	'黑白上色': [{
		text: '黑白上色',
		bg: '#eaf9ef',
		color: '#2eb85f'
	}],
	'无损放大': [{
		text: '无损放大',
		bg: '#f6ecff',
		color: '#b06eff'
	}]
}

const DEFAULT_SERVICE = defaultService.title

const clone = value => JSON.parse(JSON.stringify(value))

const pad = value => `${value}`.padStart(2, '0')

const formatDateTime = date => {
	const current = date || new Date()
	return `${current.getFullYear()}-${pad(current.getMonth() + 1)}-${pad(current.getDate())} ${pad(current.getHours())}:${pad(current.getMinutes())}`
}

const formatDate = date => formatDateTime(date).split(' ')[0]

const createId = prefix => `${prefix}-${Date.now()}`

const createDemoResultFilePath = filePath => filePath || '/static/logo.png'

const readStorage = (key, fallback) => {
	const value = uni.getStorageSync(key)
	if (value === '' || value === null || typeof value === 'undefined') {
		return clone(fallback)
	}
	return value
}

const writeStorage = (key, value) => {
	uni.setStorageSync(key, value)
	return value
}

const getDefaultSettings = () => ({
	notifyEnabled: true,
	cacheSize: '23.6MB'
})

const getDefaultVipInfo = () => ({
	active: false,
	planTitle: '',
	price: '',
	openedAt: '',
	level: '普通会员'
})

const getDefaultAuthInfo = () => ({
	phone: '',
	password: ''
})

const getDefaultInviteInfo = () => ({
	count: 0,
	rewardTimes: 0,
	friends: []
})

const INVITE_FRIEND_TEMPLATES = [{
	nickname: '林小满',
	avatar: '/static/logo.png',
	channel: '微信好友'
}, {
	nickname: '周予安',
	avatar: '/static/logo.png',
	channel: '朋友圈'
}, {
	nickname: '陈南栀',
	avatar: '/static/logo.png',
	channel: '微信好友'
}, {
	nickname: '许知夏',
	avatar: '/static/logo.png',
	channel: '海报分享'
}, {
	nickname: '宋景澄',
	avatar: '/static/logo.png',
	channel: '朋友圈'
}]

const normalizeInviteInfo = inviteInfo => {
	const fallback = getDefaultInviteInfo()
	const current = inviteInfo || fallback
	const friends = Array.isArray(current.friends) ? clone(current.friends) : []
	const count = typeof current.count === 'number' ? current.count : friends.length
	const rewardTimes = typeof current.rewardTimes === 'number' ? current.rewardTimes : 0
	while (friends.length < count) {
		friends.push(createInviteFriend(friends.length, {
			channel: '历史邀请'
		}))
	}
	return {
		count: Math.max(count, friends.length),
		rewardTimes,
		friends
	}
}

const createInviteFriend = (index, extra = {}) => {
	const template = INVITE_FRIEND_TEMPLATES[index % INVITE_FRIEND_TEMPLATES.length]
	return {
		id: createId('INV'),
		nickname: template.nickname,
		avatar: template.avatar,
		channel: extra.channel || template.channel,
		invitedAt: formatDateTime(),
		status: '已体验',
		rewardText: '奖励已到账'
	}
}

export const getRepairRecords = () => readStorage(STORAGE_KEYS.repairRecords, [])

const saveRepairRecords = records => writeStorage(STORAGE_KEYS.repairRecords, records)

export const getOrders = () => readStorage(STORAGE_KEYS.orders, [])

const saveOrders = orders => writeStorage(STORAGE_KEYS.orders, orders)

export const getOrderById = orderId => getOrders().find(item => item.id === orderId) || null

export const getPendingOrderByRecord = (recordId, type) => getOrders().find(item => item.recordId === recordId && item.type === type && item.statusType === 'pending') || null

export const getDemoUser = () => uni.getStorageSync('demoUser') || null

export const setDemoUser = user => writeStorage('demoUser', user)

export const getDemoAuthInfo = () => readStorage(STORAGE_KEYS.auth, getDefaultAuthInfo())

export const saveDemoAuthInfo = authInfo => writeStorage(STORAGE_KEYS.auth, {
	...getDefaultAuthInfo(),
	...(authInfo || {})
})

export const registerDemoAccount = ({
	phone,
	password,
	nickname = '时光用户'
}) => {
	saveDemoAuthInfo({
		phone,
		password
	})
	const user = {
		id: '823791',
		nickname,
		phone
	}
	setDemoUser(user)
	return user
}

export const loginDemoAccount = ({
	phone,
	password
}) => {
	const authInfo = getDemoAuthInfo()
	if (!authInfo.phone) {
		return registerDemoAccount({
			phone,
			password,
			nickname: '时光用户'
		})
	}
	if (authInfo.phone !== phone || authInfo.password !== password) {
		return null
	}
	const currentUser = getDemoUser()
	const user = {
		id: currentUser?.id || '823791',
		nickname: currentUser?.nickname || '时光用户',
		phone
	}
	setDemoUser(user)
	return user
}

export const changeDemoPassword = ({
	oldPassword,
	newPassword
}) => {
	const authInfo = getDemoAuthInfo()
	if (!authInfo.phone || authInfo.password !== oldPassword) {
		return false
	}
	saveDemoAuthInfo({
		...authInfo,
		password: newPassword
	})
	return true
}

export const resetDemoPasswordByPhone = ({
	phone,
	newPassword
}) => {
	const authInfo = getDemoAuthInfo()
	if (!authInfo.phone || authInfo.phone !== phone) {
		return false
	}
	saveDemoAuthInfo({
		...authInfo,
		password: newPassword
	})
	return true
}

export const getFeedbackRecords = () => readStorage(STORAGE_KEYS.feedbacks, [])

export const getReviewRecords = () => getFeedbackRecords().filter(item => item.kind === 'repair-review')

export const getReviewByOrderId = orderId => getReviewRecords().find(item => item.orderId === orderId) || null

export const getFeedbackByOrderId = orderId => getFeedbackRecords().find(item => item.orderId === orderId) || null

export const getFeedbackById = feedbackId => getFeedbackRecords().find(item => item.id === feedbackId) || null

export const saveFeedbackRecord = feedback => {
	const records = getFeedbackRecords()
	records.unshift({
		id: createId('FDB'),
		createdAt: formatDateTime(),
		...(feedback || {})
	})
	writeStorage(STORAGE_KEYS.feedbacks, records)
	return records[0]
}

export const clearDemoUser = () => {
	uni.removeStorageSync('demoUser')
}

export {
	getSelectedServiceInfo,
	getSelectedService,
	setSelectedService
} from '@/common/serviceSelection.js'

export const getDemoSettings = () => readStorage(STORAGE_KEYS.settings, getDefaultSettings())

export const saveDemoSettings = settings => writeStorage(STORAGE_KEYS.settings, settings)

export const getVipInfo = () => readStorage(STORAGE_KEYS.vip, getDefaultVipInfo())

export const activateVip = plan => {
	const vipInfo = {
		active: true,
		planTitle: plan.title,
		price: plan.price,
		openedAt: formatDateTime(),
		level: '尊享会员'
	}
	return writeStorage(STORAGE_KEYS.vip, vipInfo)
}

export const getInviteInfo = () => normalizeInviteInfo(readStorage(STORAGE_KEYS.invite, getDefaultInviteInfo()))

export const saveInviteInfo = inviteInfo => writeStorage(STORAGE_KEYS.invite, normalizeInviteInfo(inviteInfo))

export const getInviteFriends = () => getInviteInfo().friends

export const grantInviteReward = extra => {
	const inviteInfo = getInviteInfo()
	inviteInfo.friends.unshift(createInviteFriend(inviteInfo.count, extra))
	inviteInfo.count += 1
	inviteInfo.rewardTimes += 1
	return saveInviteInfo(inviteInfo)
}

export const consumeInviteReward = () => {
	const inviteInfo = getInviteInfo()
	if (inviteInfo.rewardTimes < 1) {
		return false
	}
	inviteInfo.rewardTimes -= 1
	saveInviteInfo(inviteInfo)
	return true
}

export const ensureDemoAssets = () => {
	if (!getDemoUser()) {
		return
	}

	if (!getRepairRecords().length) {
		saveRepairRecords([{ 
			id: 'REP-20260115-01',
			title: '爷爷奶奶结婚照',
			time: '2026-01-15',
			createdAt: '2026-01-15 14:32',
			serviceTitle: '老照片修复',
			source: 'album',
			filePath: '/static/logo.png',
			resultFilePath: '/static/logo.png',
			tags: [{
				text: '破损修复',
				bg: '#fff1e2',
				color: '#ff8a2b'
			}, {
				text: '高清超清',
				bg: '#edf3ff',
				color: '#4d87ff'
			}],
			saved: true,
			savedText: '已永久保存'
		}, {
			id: 'REP-20260228-02',
			title: '小时候的全家福',
			time: '2026-02-28',
			createdAt: '2026-02-28 09:18',
			serviceTitle: '无损放大',
			source: 'album',
			filePath: '/static/logo.png',
			resultFilePath: '/static/logo.png',
			tags: [{
				text: '无损放大',
				bg: '#f6ecff',
				color: '#b06eff'
			}],
			saved: false,
			savedText: '未保存原图'
		}, {
			id: 'REP-20260310-03',
			title: '毕业照',
			time: '2026-03-10',
			createdAt: '2026-03-10 16:45',
			serviceTitle: '黑白上色',
			source: 'camera',
			filePath: '/static/logo.png',
			resultFilePath: '/static/logo.png',
			tags: [{
				text: '高清超清',
				bg: '#edf3ff',
				color: '#4d87ff'
			}, {
				text: '黑白上色',
				bg: '#eaf9ef',
				color: '#2eb85f'
			}],
			saved: false,
			savedText: '未保存原图'
		}])
	}

	if (!getOrders().length) {
		saveOrders([{ 
			id: 'ORD-20260115001',
			name: '老照片基础修复 × 1',
			time: '2026-01-15 14:32',
			price: '¥9.90',
			status: '已完成',
			statusType: 'done',
			type: 'repair',
			typeText: '修复订单'
		}, {
			id: 'ORD-20260128002',
			name: '老照片高清修复 × 1',
			time: '2026-01-28 09:18',
			price: '¥19.90',
			status: '已完成',
			statusType: 'done',
			type: 'repair',
			typeText: '修复订单'
		}, {
			id: 'ORD-20260210003',
			name: '6寸相纸冲印 × 2',
			time: '2026-02-10 16:45',
			price: '¥19.80',
			status: '处理中',
			statusType: 'doing',
			type: 'print',
			typeText: '冲印订单'
		}, {
			id: 'ORD-20260318004',
			name: '老照片修复 × 1',
			recordId: 'REP-20260310-03',
			time: '2026-03-18 11:26',
			price: '¥24.90',
			status: '待支付',
			statusType: 'pending',
			type: 'repair',
			typeText: '修复订单'
		}])
	}

	if (!uni.getStorageSync(STORAGE_KEYS.settings)) {
		saveDemoSettings(getDefaultSettings())
	}

	if (!uni.getStorageSync(STORAGE_KEYS.vip)) {
		writeStorage(STORAGE_KEYS.vip, getDefaultVipInfo())
	}

	if (!uni.getStorageSync(STORAGE_KEYS.invite)) {
		saveInviteInfo(getDefaultInviteInfo())
		return
	}

	saveInviteInfo(getInviteInfo())
}

export const createRepairDraft = ({
	source,
	serviceTitle,
	filePath = '',
	fileName = ''
}) => {
	const serviceInfo = getServiceByTitle(serviceTitle)
	const draft = {
		id: createId('REP'),
		title: `${serviceInfo.title}作品`,
		serviceTitle: serviceInfo.title,
		servicePrice: serviceInfo.price,
		source,
		filePath,
		resultFilePath: createDemoResultFilePath(filePath),
		fileName,
		createdAt: formatDateTime(),
		time: formatDate(),
		tags: clone(SERVICE_TAG_MAP[serviceInfo.title] || SERVICE_TAG_MAP[DEFAULT_SERVICE]),
		saved: false,
		savedText: '未保存原图'
	}
	writeStorage(STORAGE_KEYS.repairDraft, draft)
	return draft
}

export const getRepairDraft = () => readStorage(STORAGE_KEYS.repairDraft, null)

export const completeRepairDraft = () => {
	const draft = getRepairDraft()
	if (!draft) {
		return null
	}
	const records = getRepairRecords()
	const record = {
		...draft,
		title: draft.source === 'camera' ? `${draft.serviceTitle}拍照修复` : `${draft.serviceTitle}相册修复`
	}
	records.unshift(record)
	saveRepairRecords(records)

	const orders = getOrders()
	const vipInfo = getVipInfo()
	const inviteInfo = getInviteInfo()
	const shouldCreateRepairOrder = !vipInfo.active && inviteInfo.rewardTimes < 1
	const existingOrder = orders.find(item => item.type === 'repair' && item.recordId === record.id && item.statusType === 'pending')
	if (shouldCreateRepairOrder && !existingOrder) {
		orders.unshift({
			id: createId('ORD'),
			name: `${draft.serviceTitle} × 1`,
			recordId: record.id,
			time: draft.createdAt,
			price: draft.servicePrice || getServiceByTitle(draft.serviceTitle).price,
			status: '待支付',
			statusType: 'pending',
			type: 'repair',
			typeText: '修复订单'
		})
	}
	saveOrders(orders)
	writeStorage(STORAGE_KEYS.repairDraft, record)
	return record
}

export const getRepairResultById = id => {
	if (!id) {
		return getRepairDraft() || getRepairRecords()[0] || null
	}
	return getRepairRecords().find(item => item.id === id) || getRepairDraft() || null
}

export const markRepairSaved = id => {
	const records = getRepairRecords()
	const index = records.findIndex(item => item.id === id)
	if (index === -1) {
		return null
	}
	records[index].saved = true
	records[index].savedText = '已永久保存'
	saveRepairRecords(records)
	writeStorage(STORAGE_KEYS.repairDraft, records[index])
	return records[index]
}

export const settleRepairOrderByRecord = recordId => {
	if (!recordId) {
		return null
	}
	const orders = getOrders()
	const index = orders.findIndex(item => item.recordId === recordId && item.type === 'repair' && item.statusType === 'pending')
	if (index === -1) {
		return null
	}
	orders[index] = {
		...orders[index],
		status: '已完成',
		statusType: 'done',
		time: formatDateTime()
	}
	saveOrders(orders)
	return orders[index]
}

export const createPrintOrder = recordId => {
	const record = getRepairResultById(recordId)
	if (!record) {
		return null
	}
	const orders = getOrders()
	const existingOrder = orders.find(item => item.type === 'print' && item.recordId === recordId && item.statusType === 'pending')
	if (existingOrder) {
		return existingOrder
	}
	const printOrder = {
		id: createId('ORD'),
		name: `${record.title} 冲印 × 1`,
		recordId,
		time: formatDateTime(),
		price: '¥29.90',
		status: '待支付',
		statusType: 'pending',
		type: 'print',
		typeText: '冲印订单'
	}
	orders.unshift(printOrder)
	saveOrders(orders)
	return printOrder
}

export const payOrderById = orderId => {
	const orders = getOrders()
	const index = orders.findIndex(item => item.id === orderId)
	if (index === -1) {
		return null
	}
	orders[index] = {
		...orders[index],
		status: '处理中',
		statusType: 'doing',
		time: formatDateTime()
	}
	saveOrders(orders)
	return orders[index]
}
