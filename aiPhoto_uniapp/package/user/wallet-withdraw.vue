<template>
	<view class="withdraw-page">
		<view class="balance-card">
			<text class="balance-label">可提现余额（元）</text>
			<text class="balance-value">{{ balanceText }}</text>
		</view>

		<view class="section-card">
			<view class="section-head-row">
				<text class="section-title">提现方式</text>
				<text v-if="hasSavedAccount && !editingAccount" class="section-action" @click="startEditAccount">修改</text>
			</view>
			<view class="type-tabs">
				<view v-for="item in accountTypes" :key="item.value" class="type-tab"
					:class="{ active: accountType === item.value }" @click="switchAccountType(item.value)">
					<text class="type-tab-text">{{ item.label }}</text>
				</view>
			</view>

			<view v-if="hasSavedAccount && !editingAccount" class="saved-account-block">
				<view v-if="accountType === 1" class="saved-account-info">
					<text class="saved-label">支付宝姓名</text>
					<text class="saved-value">{{ alipayForm.accountName }}</text>
					<text class="saved-label">支付宝账号</text>
					<text class="saved-value">{{ maskAccountNumber(alipayForm.accountNumber) }}</text>
				</view>
				<view v-else class="saved-account-info">
					<u-image :src="resolveImageUrl(wechatForm.accountNumber)" width="240rpx" height="240rpx"
						mode="aspectFit" />
					<text v-if="wechatForm.accountName" class="saved-value">{{ wechatForm.accountName }}</text>
				</view>
			</view>

			<template v-else>
				<view v-if="accountType === 1" class="form-block">
					<view class="form-item">
						<text class="form-label">支付宝姓名</text>
						<input v-model="alipayForm.accountName" class="form-input" placeholder="请输入支付宝实名姓名"
							placeholder-class="form-placeholder" />
					</view>
					<view class="form-item">
						<text class="form-label">支付宝账号</text>
						<input v-model="alipayForm.accountNumber" class="form-input" placeholder="请输入支付宝账号"
							placeholder-class="form-placeholder" />
					</view>
				</view>

				<view v-else class="form-block">
					<view class="form-item">
						<text class="form-label">微信收款码</text>
						<view class="qr-upload" @click="chooseWechatQr">
							<u-image v-if="wechatForm.accountNumber" :src="resolveImageUrl(wechatForm.accountNumber)"
								width="320rpx" height="320rpx" mode="aspectFit" />
							<view v-else class="qr-upload-placeholder">
								<u-icon name="camera-fill" color="#d3ab72" size="28" />
								<text class="qr-upload-text">点击上传微信收款码</text>
							</view>
							<view v-if="uploading" class="qr-upload-loading">
								<u-loading-icon color="#ffffff" size="24" />
							</view>
						</view>
					</view>
					<view class="form-item">
						<text class="form-label">备注名称（选填）</text>
						<input v-model="wechatForm.accountName" class="form-input" placeholder="便于识别您的收款码"
							placeholder-class="form-placeholder" />
					</view>
				</view>

				<view class="save-account-wrap">
					<u-button :text="hasSavedAccount ? '保存修改' : '保存收款账户'" shape="circle" plain color="#d3ab72"
						:loading="savingAccount" customStyle="width: 100%; height: 72rpx;" @click="saveAccount" />
				</view>
			</template>
		</view>

		<view class="section-card">
			<text class="section-title">提现金额</text>
			<view class="amount-input-wrap">
				<text class="amount-prefix">¥</text>
				<input v-model="amountInput" class="amount-input" type="digit" placeholder="请输入提现金额"
					placeholder-class="amount-placeholder" />
				<text v-if="effectiveMaxAmount > 0" class="amount-all-btn" @click="fillMaxAmount">全部</text>
			</view>
			<text class="withdraw-tip">{{ withdrawRuleText }}</text>
			<view v-if="previewAmount > 0" class="withdraw-preview">
				<text class="preview-item">手续费：¥{{ serviceFeeText }}</text>
				<text class="preview-item">预计到账：¥{{ actualAmountText }}</text>
			</view>
		</view>

		<view class="submit-wrap">
			<u-button text="提交提现申请" shape="circle" color="#d3ab72" :loading="submitting"
				customStyle="width: 100%; height: 88rpx; font-size: 30rpx;" @click="submitWithdraw" />
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		reactive,
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'
	import {
		loadWalletBalance,
		loadWithdrawConfig,
		syncWalletConfig,
		validateWithdrawAmount,
		calcWithdrawServiceFee,
		calcWithdrawActualAmount,
		formatWithdrawFeeRate
	} from '@/common/wallet.js'
	import {
		isUserWalletEnabled
	} from '@/common/platform.js'

	const {
		proxy
	} = getCurrentInstance()

	const balance = ref(0)
	const amountInput = ref('')
	const withdrawConfig = ref({
		minAmount: 1,
		maxAmount: 10000,
		serviceFeeRate: 0
	})
	const accountType = ref(1)
	const submitting = ref(false)
	const savingAccount = ref(false)
	const uploading = ref(false)
	const editingAccount = ref(false)
	const accountSaved = reactive({
		1: false,
		2: false
	})

	const alipayForm = reactive({
		accountName: '',
		accountNumber: ''
	})
	const wechatForm = reactive({
		accountName: '',
		accountNumber: ''
	})

	const accountTypes = [{
		label: '支付宝',
		value: 1
	}, {
		label: '微信收款码',
		value: 2
	}]

	const balanceText = computed(() => Number(balance.value || 0).toFixed(2))
	const hasSavedAccount = computed(() => accountSaved[accountType.value])
	const effectiveMaxAmount = computed(() => {
		const walletBalance = Number(balance.value || 0)
		const configMax = Number(withdrawConfig.value.maxAmount || 0)
		if (configMax <= 0) {
			return walletBalance
		}
		return Math.min(walletBalance, configMax)
	})
	const previewAmount = computed(() => Number(amountInput.value || 0))
	const serviceFeeText = computed(() => calcWithdrawServiceFee(previewAmount.value, withdrawConfig.value).toFixed(2))
	const actualAmountText = computed(() => calcWithdrawActualAmount(previewAmount.value, withdrawConfig.value).toFixed(2))
	const withdrawRuleText = computed(() => {
		const minAmount = Number(withdrawConfig.value.minAmount || 0)
		const maxAmount = Number(withdrawConfig.value.maxAmount || 0)
		const feeRateText = formatWithdrawFeeRate(withdrawConfig.value.serviceFeeRate)
		const rangeText = minAmount > 0 && maxAmount > 0
			? `单次提现 ¥${minAmount} ~ ¥${maxAmount}`
			: '请输入提现金额'
		return `${rangeText}，手续费 ${feeRateText}。提现申请提交后将进入审核，审核通过后到账`
	})

	const resolveImageUrl = url => {
		if (!url) {
			return ''
		}
		if (/^https?:\/\//i.test(url)) {
			return url
		}
		return `${config.APIHOST}${url.startsWith('/') ? '' : '/'}${url}`
	}

	const maskAccountNumber = value => {
		const text = String(value || '')
		if (text.length <= 7) {
			return text
		}
		return `${text.slice(0, 3)}****${text.slice(-4)}`
	}

	const getCurrentForm = () => (accountType.value === 1 ? alipayForm : wechatForm)

	const ensureWalletEnabled = async () => {
		await syncWalletConfig(proxy.$http)
		if (!isUserWalletEnabled()) {
			uni.showToast({
				title: '钱包功能未开启',
				icon: 'none'
			})
			setTimeout(() => uni.navigateBack(), 800)
			return false
		}
		return true
	}

	const loadBalance = async () => {
		balance.value = await loadWalletBalance(proxy.$http)
	}

	const loadWithdrawRules = async () => {
		withdrawConfig.value = await loadWithdrawConfig(proxy.$http)
	}

	const fillMaxAmount = () => {
		if (effectiveMaxAmount.value <= 0) {
			return
		}
		amountInput.value = effectiveMaxAmount.value.toFixed(2)
	}

	const loadAccount = async type => {
		try {
			const res = await proxy.$http.get('/app/withdrawalAccount/getUserWithdrawalAccount', {
				type
			})
			if (res.code === 0 && res.data && res.data.accountNumber) {
				if (type === 1) {
					alipayForm.accountName = res.data.accountName || ''
					alipayForm.accountNumber = res.data.accountNumber || ''
				} else {
					wechatForm.accountName = res.data.accountName || ''
					wechatForm.accountNumber = res.data.accountNumber || ''
				}
				accountSaved[type] = true
			} else {
				if (type === 1) {
					alipayForm.accountName = ''
					alipayForm.accountNumber = ''
				} else {
					wechatForm.accountName = ''
					wechatForm.accountNumber = ''
				}
				accountSaved[type] = false
			}
		} catch (error) {
			console.error('loadAccount failed', error)
			accountSaved[type] = false
		}
	}

	const switchAccountType = async type => {
		accountType.value = type
		await loadAccount(type)
		editingAccount.value = !accountSaved[type]
	}

	const startEditAccount = () => {
		editingAccount.value = true
	}

	const uploadImage = filePath => new Promise((resolve, reject) => {
		uni.uploadFile({
			url: `${config.APIHOST}/file/upload`,
			filePath,
			name: 'file',
			header: {
				token: uni.getStorageSync('token') || ''
			},
			success: res => {
				try {
					const data = JSON.parse(res.data || '{}')
					if (data.code === 0 && data.data?.path) {
						resolve(data.data.path)
						return
					}
					reject(new Error(data.msg || '上传失败'))
				} catch (error) {
					reject(error)
				}
			},
			fail: reject
		})
	})

	const chooseWechatQr = () => {
		if (uploading.value) {
			return
		}
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: ['album', 'camera'],
			success: async res => {
				const filePath = res.tempFilePaths?.[0]
				if (!filePath) {
					return
				}
				uploading.value = true
				try {
					wechatForm.accountNumber = await uploadImage(filePath)
				} catch (error) {
					uni.showToast({
						title: error?.message || '上传失败',
						icon: 'none'
					})
				} finally {
					uploading.value = false
				}
			}
		})
	}

	const saveAccount = async () => {
		if (savingAccount.value) {
			return
		}
		const form = getCurrentForm()
		if (accountType.value === 1) {
			if (!form.accountName.trim() || !form.accountNumber.trim()) {
				uni.showToast({
					title: '请填写支付宝姓名和账号',
					icon: 'none'
				})
				return
			}
		} else if (!form.accountNumber) {
			uni.showToast({
				title: '请上传微信收款码',
				icon: 'none'
			})
			return
		}
		savingAccount.value = true
		try {
			const res = await proxy.$http.postJson('/app/userWallet/saveWithdrawAccount', {
				type: accountType.value,
				accountName: form.accountName.trim(),
				accountNumber: form.accountNumber.trim()
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '保存失败')
			}
			accountSaved[accountType.value] = true
			editingAccount.value = false
			uni.showToast({
				title: '收款账户已保存',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '保存失败',
				icon: 'none'
			})
		} finally {
			savingAccount.value = false
		}
	}

	const submitWithdraw = async () => {
		if (submitting.value) {
			return
		}
		if (!accountSaved[accountType.value]) {
			uni.showToast({
				title: '请先保存收款账户',
				icon: 'none'
			})
			return
		}
		const amount = Number(amountInput.value)
		const validateMessage = validateWithdrawAmount(amount, balance.value, withdrawConfig.value)
		if (validateMessage) {
			uni.showToast({
				title: validateMessage,
				icon: 'none'
			})
			return
		}
		submitting.value = true
		try {
			const res = await proxy.$http.postJson('/app/userWallet/withdraw', {
				amount,
				accountType: accountType.value
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '提现失败')
			}
			uni.showToast({
				title: '提现申请已提交',
				icon: 'none'
			})
			setTimeout(() => uni.navigateBack(), 800)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '提现失败',
				icon: 'none'
			})
		} finally {
			submitting.value = false
		}
	}

	onShow(async () => {
		if (!(await ensureWalletEnabled())) {
			return
		}
		await loadBalance()
		await loadWithdrawRules()
		await loadAccount(accountType.value)
		editingAccount.value = !accountSaved[accountType.value]
	})
</script>

<style lang="scss" scoped>
	.withdraw-page {
		min-height: 100vh;
		padding: 24rpx;
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.balance-card {
		padding: 32rpx 28rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #f3e3c8 0%, #e8d2ad 100%);
	}

	.balance-label {
		display: block;
		font-size: 26rpx;
		color: #8a7358;
	}

	.balance-value {
		display: block;
		margin-top: 12rpx;
		font-size: 56rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.section-card {
		margin-top: 24rpx;
		padding: 32rpx 28rpx;
		border-radius: 24rpx;
		background: #ffffff;
	}

	.section-head-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.section-title {
		display: block;
		font-size: 28rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.section-action {
		font-size: 24rpx;
		color: #d3ab72;
		font-weight: 600;
	}

	.type-tabs {
		display: flex;
		gap: 16rpx;
		margin-top: 24rpx;
	}

	.type-tab {
		padding: 12rpx 28rpx;
		border-radius: 999rpx;
		background: #faf5ed;
		border: 1rpx solid #efe4d4;
	}

	.type-tab.active {
		background: #fff8ed;
		border-color: #d3ab72;
	}

	.type-tab-text {
		font-size: 24rpx;
		color: #8f8070;
		font-weight: 600;
	}

	.type-tab.active .type-tab-text {
		color: #5b4739;
	}

	.saved-account-block {
		margin-top: 24rpx;
		padding: 24rpx;
		border-radius: 16rpx;
		background: #faf8f5;
	}

	.saved-account-info {
		display: flex;
		flex-direction: column;
		gap: 12rpx;
	}

	.saved-label {
		font-size: 22rpx;
		color: #9e9080;
	}

	.saved-value {
		font-size: 28rpx;
		color: #5b4739;
		font-weight: 600;
		word-break: break-all;
	}

	.form-block {
		margin-top: 24rpx;
	}

	.form-item + .form-item {
		margin-top: 24rpx;
	}

	.form-label {
		display: block;
		margin-bottom: 12rpx;
		font-size: 24rpx;
		color: #9e9080;
	}

	.form-input {
		width: 100%;
		height: 80rpx;
		padding: 0 24rpx;
		border-radius: 16rpx;
		background: #faf8f5;
		font-size: 28rpx;
		color: #5b4739;
		box-sizing: border-box;
	}

	.form-placeholder {
		color: #c4b8a8;
	}

	.qr-upload {
		position: relative;
		width: 320rpx;
		height: 320rpx;
		border-radius: 20rpx;
		background: #faf8f5;
		border: 1rpx dashed #e8dfd2;
		overflow: hidden;
	}

	.qr-upload-placeholder {
		width: 100%;
		height: 100%;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 16rpx;
	}

	.qr-upload-text {
		font-size: 24rpx;
		color: #b8a898;
	}

	.qr-upload-loading {
		position: absolute;
		inset: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		background: rgba(0, 0, 0, 0.35);
	}

	.save-account-wrap {
		margin-top: 28rpx;
	}

	.amount-input-wrap {
		display: flex;
		align-items: center;
		margin-top: 24rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #efe4d4;
	}

	.amount-prefix {
		font-size: 40rpx;
		font-weight: 700;
		color: #5b4739;
		margin-right: 12rpx;
	}

	.amount-input {
		flex: 1;
		font-size: 48rpx;
		font-weight: 700;
		color: #5b4739;
		height: 64rpx;
	}

	.amount-all-btn {
		font-size: 24rpx;
		color: #d3ab72;
		font-weight: 600;
		padding-left: 16rpx;
		flex-shrink: 0;
	}

	.amount-placeholder {
		color: #c4b8a8;
		font-size: 28rpx;
		font-weight: 500;
	}

	.withdraw-tip {
		display: block;
		margin-top: 16rpx;
		font-size: 24rpx;
		color: #9e9080;
		line-height: 1.5;
	}

	.withdraw-preview {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
		margin-top: 16rpx;
		padding: 20rpx 24rpx;
		border-radius: 16rpx;
		background: #faf8f5;
	}

	.preview-item {
		font-size: 24rpx;
		color: #8a7358;
	}

	.submit-wrap {
		margin-top: 48rpx;
		padding: 0 8rpx 24rpx;
	}
</style>
