export function normalizePhone(phone) {
	if (phone == null || phone === '') {
		return ''
	}
	return String(phone).replace(/\s/g, '')
}

export function maskPhone(phone) {
	const text = normalizePhone(phone)
	if (!text) {
		return '--'
	}
	if (/^1\d{10}$/.test(text)) {
		return `${text.slice(0, 3)}****${text.slice(-4)}`
	}
	if (text.length >= 7) {
		return `${text.slice(0, 3)}****${text.slice(-4)}`
	}
	return text
}

export function getStoredUserPhone() {
	return normalizePhone(uni.getStorageSync('phone') || '')
}

export function isOwnPhone(phone) {
	const userPhone = getStoredUserPhone()
	const targetPhone = normalizePhone(phone)
	if (!userPhone || !targetPhone) {
		return false
	}
	return userPhone === targetPhone
}

export function canCallPhone(phone) {
	const targetPhone = normalizePhone(phone)
	if (!targetPhone) {
		return false
	}
	return !isOwnPhone(targetPhone)
}

export function callPhone(phone) {
	const raw = normalizePhone(phone)
	if (!raw || !canCallPhone(raw)) {
		return
	}
	uni.makePhoneCall({
		phoneNumber: raw
	})
}

export default {
	normalizePhone,
	maskPhone,
	getStoredUserPhone,
	isOwnPhone,
	canCallPhone,
	callPhone
}
