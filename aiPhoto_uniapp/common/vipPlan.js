export const formatVipPrice = value => {
	const num = Number(value || 0)
	if (Number.isNaN(num)) {
		return '0'
	}
	return Number.isInteger(num) ? String(num) : num.toFixed(2).replace(/\.?0+$/, '')
}

export const mapVipPlanItem = item => {
	const amount = Number(item.amount || 0)
	const originalAmount = Number(item.originalAmount || 0)
	const month = Number(item.month || 0)
	return {
		id: item.id,
		title: item.name || item.title || '会员套餐',
		desc: month ? `${month} 个月有效` : (item.desc || ''),
		price: item.price || `¥${formatVipPrice(amount)}`,
		originalPrice: originalAmount ? `¥${formatVipPrice(originalAmount)}` : '',
		amount,
		originalAmount,
		month
	}
}

export const findMonthlyVipPlan = plans => {
	if (!Array.isArray(plans) || !plans.length) {
		return null
	}
	const monthlyPlan = plans.find(item => item.month === 1 || /月卡|月度/.test(item.title || ''))
	return monthlyPlan || plans[0]
}

export const buildMonthlyVipBannerDesc = plan => {
	if (!plan) {
		return ''
	}
	return `新客特惠 ${formatVipPrice(plan.amount)} 元 / 月`
}
