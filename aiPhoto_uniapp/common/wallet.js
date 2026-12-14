import { fetchPlatformAuthConfig } from './auth.js'
import {
	canUseBalancePay,
	isBalancePayEnabled,
	isMpLoginEnabled,
	isUserWalletEnabled,
	setBalancePayEnabled,
	setUserWalletEnabled,
	setMpLoginEnabled
} from './platform.js'

function parseBooleanConfig(value) {
	if (value === true || value === 1 || value === '1') {
		return true
	}
	if (typeof value === 'string') {
		const normalized = value.trim().toLowerCase()
		return normalized === 'true' || normalized === 'yes'
	}
	return false
}

function parseBooleanConfigWithDefault(value, defaultValue = false) {
	if (value === undefined || value === null || value === '') {
		return defaultValue
	}
	return parseBooleanConfig(value)
}

export async function syncWalletConfig(http) {
	try {
		const config = await fetchPlatformAuthConfig(http)
		const balanceEnabled = parseBooleanConfig(config?.balancePayEnabled)
		const walletEnabled = parseBooleanConfig(config?.userWalletEnabled)
		const mpLogin = parseBooleanConfigWithDefault(config?.mpLoginEnabled, true)
		setBalancePayEnabled(balanceEnabled)
		setUserWalletEnabled(walletEnabled)
		setMpLoginEnabled(mpLogin)
		return {
			balancePayEnabled: balanceEnabled,
			userWalletEnabled: walletEnabled,
			mpLoginEnabled: mpLogin
		}
	} catch (error) {
		setBalancePayEnabled(false)
		setUserWalletEnabled(false)
		setMpLoginEnabled(true)
		return {
			balancePayEnabled: false,
			userWalletEnabled: false,
			mpLoginEnabled: true
		}
	}
}

export async function syncBalancePayConfig(http) {
	const config = await syncWalletConfig(http)
	return config.balancePayEnabled
}

export async function loadWalletBalance(http) {
	await syncWalletConfig(http)
	if (!canUseBalancePay()) {
		return 0
	}
	const token = uni.getStorageSync('token')
	if (!token) {
		return 0
	}
	try {
		const res = await http.get('/app/userWallet/wallet', {})
		if (res.code === 0 && res.data) {
			return Number(res.data.amount || 0)
		}
		return 0
	} catch (error) {
		console.error('loadWalletBalance failed', error)
		return 0
	}
}

export function validateBalancePay(walletBalance, payAmount) {
	if (!canUseBalancePay()) {
		return '余额支付未开启'
	}
	const balance = Number(walletBalance || 0)
	const amount = Number(payAmount || 0)
	if (balance <= 0) {
		return '账户暂无余额，无法使用余额支付'
	}
	if (amount > 0 && balance < amount) {
		return '余额不足，请选择其他支付方式'
	}
	return ''
}

export function parsePayAmount(price, fallback = 0) {
	if (price == null || price === '') {
		return Number(fallback || 0)
	}
	if (typeof price === 'number' && Number.isFinite(price)) {
		return price
	}
	const num = Number(String(price).replace(/[^\d.]/g, ''))
	return Number.isFinite(num) ? num : Number(fallback || 0)
}

const DEFAULT_WITHDRAW_CONFIG = {
	minAmount: 1,
	maxAmount: 10000,
	serviceFeeRate: 0
}

function parseAmountConfig(value, fallback) {
	const num = Number(value)
	return Number.isFinite(num) && num >= 0 ? num : fallback
}

export async function loadWithdrawConfig(http) {
	await syncWalletConfig(http)
	if (!isUserWalletEnabled()) {
		return {
			...DEFAULT_WITHDRAW_CONFIG
		}
	}
	try {
		const res = await http.get('/app/userWallet/withdrawConfig', {})
		if (res.code === 0 && res.data) {
			return {
				minAmount: parseAmountConfig(res.data.minAmount, DEFAULT_WITHDRAW_CONFIG.minAmount),
				maxAmount: parseAmountConfig(res.data.maxAmount, DEFAULT_WITHDRAW_CONFIG.maxAmount),
				serviceFeeRate: parseAmountConfig(res.data.serviceFeeRate, DEFAULT_WITHDRAW_CONFIG.serviceFeeRate)
			}
		}
	} catch (error) {
		console.error('loadWithdrawConfig failed', error)
	}
	return {
		...DEFAULT_WITHDRAW_CONFIG
	}
}

export function calcWithdrawServiceFee(amount, config = DEFAULT_WITHDRAW_CONFIG) {
	const value = Number(amount || 0)
	const rate = Number(config?.serviceFeeRate || 0)
	if (!Number.isFinite(value) || value <= 0 || !Number.isFinite(rate) || rate <= 0) {
		return 0
	}
	return Number((value * rate).toFixed(2))
}

export function calcWithdrawActualAmount(amount, config = DEFAULT_WITHDRAW_CONFIG) {
	const value = Number(amount || 0)
	if (!Number.isFinite(value) || value <= 0) {
		return 0
	}
	return Number((value - calcWithdrawServiceFee(value, config)).toFixed(2))
}

export function formatWithdrawFeeRate(rate) {
	const value = Number(rate || 0)
	if (!Number.isFinite(value) || value <= 0) {
		return '0%'
	}
	const percent = Number((value * 100).toFixed(2))
	return `${percent}%`
}

export function validateWithdrawAmount(amount, balance, config = DEFAULT_WITHDRAW_CONFIG) {
	const value = Number(amount || 0)
	if (!Number.isFinite(value) || value <= 0) {
		return '请输入有效提现金额'
	}
	const minAmount = Number(config?.minAmount ?? DEFAULT_WITHDRAW_CONFIG.minAmount)
	const maxAmount = Number(config?.maxAmount ?? DEFAULT_WITHDRAW_CONFIG.maxAmount)
	if (Number.isFinite(minAmount) && minAmount > 0 && value < minAmount) {
		return `最小提现金额为${minAmount}元`
	}
	if (Number.isFinite(maxAmount) && maxAmount > 0 && value > maxAmount) {
		return `最大提现金额为${maxAmount}元`
	}
	const walletBalance = Number(balance || 0)
	if (Number.isFinite(walletBalance) && value > walletBalance) {
		return '提现金额不能超过可提现余额'
	}
	const actualAmount = calcWithdrawActualAmount(value, config)
	if (actualAmount <= 0) {
		return '提现金额扣除手续费后必须大于0'
	}
	return ''
}

export default {
	syncWalletConfig,
	syncBalancePayConfig,
	loadWalletBalance,
	loadWithdrawConfig,
	validateBalancePay,
	validateWithdrawAmount,
	calcWithdrawServiceFee,
	calcWithdrawActualAmount,
	formatWithdrawFeeRate,
	parsePayAmount,
	isUserWalletEnabled,
	isBalancePayEnabled,
	isMpLoginEnabled,
	canUseBalancePay
}
