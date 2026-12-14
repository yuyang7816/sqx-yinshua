export function displayOrderNo(orderNo) {
	const text = String(orderNo || '').trim()
	return text || '生成中'
}

export function hasOrderNo(orderNo) {
	return !!String(orderNo || '').trim()
}
