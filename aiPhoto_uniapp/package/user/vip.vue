<template>
	<view class="vip-page">
		<view class="vip-hero">
			<text class="vip-hero-title">{{ heroTitle }}</text>
			<text class="vip-hero-desc">{{ heroDesc }}</text>
		</view>

		<text class="section-title">会员权益</text>
		<view v-if="pageLoading" class="empty-block">加载中...</view>
		<view v-else-if="!benefits.length" class="empty-block">暂无会员权益</view>
		<view v-else class="benefit-grid">
			<view v-for="item in benefits" :key="item.id || item.title" class="benefit-card">
				<u-image v-if="item.icon" :src="resolveBenefitImage(item.icon)" width="58rpx" height="58rpx" mode="aspectFit" />
				<u-icon v-else name="gift" color="#d5b98d" size="26" />
				<text class="benefit-title">{{ item.title }}</text>
			</view>
		</view>

		<text class="section-title">选择套餐</text>
		<view v-if="pageLoading" class="empty-block">加载中...</view>
		<view v-else-if="!plans.length" class="empty-block">暂无可用套餐</view>
		<view v-else class="plans-section">
			<view v-for="(item, index) in plans" :key="item.id" class="plan-card"
				:class="{ active: selectedPlanId === item.id, recommend: index === 1 }" @click="selectedPlanId = item.id">
				<view v-if="index === 1" class="plan-recommend-tag">推荐</view>
				<view class="plan-left">
					<view class="plan-name-row">
						<text class="plan-title">{{ item.title }}</text>
						<text v-if="item.desc" class="plan-desc">{{ item.desc }}</text>
					</view>
				</view>
				<view class="plan-right">
					<view class="plan-price-wrap">
						<text v-if="showOriginalPrice(item)" class="plan-original-price">{{ item.originalPrice }}</text>
						<text class="plan-price">{{ item.price }}</text>
					</view>
					<view class="plan-check">
						<view v-if="selectedPlanId === item.id" class="plan-check-inner"></view>
					</view>
				</view>
			</view>
		</view>

		<view class="pay-section">
			<u-button :text="payButtonText" shape="circle" color="#d5b98d" :disabled="!currentPlan" @click="startVipPay" />
			<u-button text="我的开通记录" shape="circle" plain color="#d5b98d" customStyle="margin-top: 20rpx;"
				@click="openVipRecords" />
			<text class="vip-tip">{{ vipTip }}</text>
		</view>

		<payment-popup v-model:show="payPopupShow" title="选择会员支付方式" :desc="`当前将开通 ${currentPlan?.title || '会员套餐'}，支付后立即生效`"
			:amount="currentPrice" :loading="isPaying" :pay-amount="currentPayAmount" :wallet-balance="walletBalance"
			@confirm="confirmVipPay" />
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import PaymentPopup from '@/components/payment-popup/payment-popup.vue'
	import {
		requestOrderPay,
		getPayLabelMap
	} from '@/common/pay.js'
	import {
		loadWalletBalance,
		validateBalancePay
	} from '@/common/wallet.js'
	import config from '@/common/config.js'
	import {
		mapVipPlanItem
	} from '@/common/vipPlan.js'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const benefits = ref([])
	const plans = ref([])
	const selectedPlanId = ref(null)
	const pageLoading = ref(false)
	const homeConfig = ref({})
	const redirectUrl = ref('')
	const vipInfo = ref({
		active: false,
		level: '普通会员',
		expireTime: ''
	})
	const payPopupShow = ref(false)
	const isPaying = ref(false)
	const walletBalance = ref(null)

	const currentPlan = computed(() => plans.value.find(item => item.id === selectedPlanId.value) || null)
	const currentPrice = computed(() => currentPlan.value?.price || '¥0')
	const currentPayAmount = computed(() => Number(currentPlan.value?.amount || 0))
	const heroTitle = computed(() => vipInfo.value.active ?
		'尊享会员已开通' :
		(homeConfig.value.vipTitle || homeConfig.value.title || '开通会员享无限修复'))
	const heroDesc = computed(() => vipInfo.value.active ?
		`当前已开通${vipInfo.value.level || '尊享会员'}${vipInfo.value.expireTime ? `，到期时间 ${vipInfo.value.expireTime}` : ''}` :
		(homeConfig.value.vipDesc || homeConfig.value.desc || ''))
	const payButtonText = computed(() => currentPlan.value ? `立即开通 ${currentPrice.value}` : '暂无可开通套餐')
	const vipTip = computed(() => vipInfo.value.active ?
		`当前已开通 ${vipInfo.value.level}${vipInfo.value.expireTime ? `，到期时间 ${vipInfo.value.expireTime}` : ''}` :
		'支付成功后会员权益立即生效')

	const showOriginalPrice = item => Number(item.originalAmount || 0) > Number(item.amount || 0)

	const resolveBenefitImage = url => {
		if (!url) {
			return '/static/logo.png'
		}
		if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/static/')) {
			return url
		}
		if (url.startsWith('/')) {
			return `${config.APIHOST}${url}`
		}
		return url
	}

	const isLoggedIn = () => !!uni.getStorageSync('token')

	const ensureLogin = () => {
		if (isLoggedIn()) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent(`/package/user/vip?redirect=${encodeURIComponent(redirectUrl.value)}`)}`
		})
		return false
	}

	const loadWalletBalanceInfo = async () => {
		walletBalance.value = await loadWalletBalance(proxy.$http)
	}

	const loadVipData = async () => {
		pageLoading.value = true
		try {
			const [planRes, rightsRes, configRes] = await Promise.all([
				proxy.$http.postJson('/app/vipPlan/list', {}),
				proxy.$http.postJson('/app/vipRights/list', {}),
				proxy.$http.get('/app/photo/home/config', {})
			])
			if (planRes.code === 0 && Array.isArray(planRes.data)) {
				plans.value = planRes.data.map(mapVipPlanItem)
				selectedPlanId.value = plans.value[1]?.id || plans.value[0]?.id || null
			} else {
				plans.value = []
				selectedPlanId.value = null
			}
			if (rightsRes.code === 0 && Array.isArray(rightsRes.data)) {
				benefits.value = rightsRes.data.map(item => ({
					id: item.id,
					title: item.name || item.title,
					icon: item.img || ''
				}))
			} else {
				benefits.value = []
			}
			if (configRes.code === 0 && configRes.data) {
				homeConfig.value = configRes.data
			}
		} catch (error) {
			plans.value = []
			benefits.value = []
			selectedPlanId.value = null
			console.error('loadVipData failed', error)
		} finally {
			pageLoading.value = false
		}
	}

	const syncVipInfo = async () => {
		if (!isLoggedIn()) {
			vipInfo.value = {
				active: false,
				level: '普通会员',
				expireTime: ''
			}
			return
		}
		try {
			const res = await proxy.$http.get('/app/photo/user/dashboard', {})
			if (res.code === 0 && res.data) {
				vipInfo.value = {
					active: !!res.data.vipActive,
					level: res.data.vipLevel || '普通会员',
					expireTime: res.data.vipExpireTime || ''
				}
			}
		} catch (error) {
			console.error('syncVipInfo failed', error)
		}
	}

	const trySaveResultAfterVip = async () => {
		if (!redirectUrl.value.includes('/package/repair/result?id=')) {
			return
		}
		const resultId = decodeURIComponent(redirectUrl.value).split('id=')[1]?.split('&')[0] || ''
		if (!resultId) {
			return
		}
		try {
			await proxy.$http.postJson('/app/photo/repair/saveOrigin', {
				id: Number(resultId)
			})
		} catch (error) {
			console.error('saveOrigin after vip failed', error)
		}
	}

	const confirmVipPay = async payType => {
		if (isPaying.value || !currentPlan.value?.id) {
			return
		}
		if (payType === 'balance') {
			const message = validateBalancePay(walletBalance.value, currentPayAmount.value)
			if (message) {
				uni.showToast({
					title: message,
					icon: 'none'
				})
				return
			}
		}
		isPaying.value = true
		try {
			const createRes = await proxy.$http.postJson('/app/photo/order/createVip', {
				vipPlanId: currentPlan.value.id
			})
			if (createRes.code !== 0 || !createRes.data?.id) {
				throw new Error(createRes.msg || '创建会员订单失败')
			}
			const payRes = await requestOrderPay(proxy.$http, {
				orderId: createRes.data.id,
				payChannel: payType
			})
			if (payRes?.redirected) {
				return
			}
			await syncVipInfo()
			await trySaveResultAfterVip()
			payPopupShow.value = false
			const payLabelMap = getPayLabelMap()
			uni.showToast({
				title: `${payLabelMap[payType] || '支付'}成功，会员已开通`,
				icon: 'none'
			})
			setTimeout(() => {
				if (redirectUrl.value) {
					uni.redirectTo({
						url: redirectUrl.value
					})
					return
				}
				uni.switchTab({
					url: '/pages/my/my'
				})
			}, 350)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '开通失败',
				icon: 'none'
			})
		} finally {
			isPaying.value = false
		}
	}

	const startVipPay = async () => {
		if (!currentPlan.value) {
			uni.showToast({
				title: '暂无可开通套餐',
				icon: 'none'
			})
			return
		}
		if (!ensureLogin()) {
			return
		}
		await loadWalletBalanceInfo()
		payPopupShow.value = true
	}

	const openVipRecords = () => {
		if (!ensureLogin()) {
			return
		}
		uni.navigateTo({
			url: '/package/user/vip-records'
		})
	}

	onLoad(option => {
		redirectUrl.value = option.redirect ? decodeURIComponent(option.redirect) : ''
	})

	onShow(() => {
		loadVipData()
		syncVipInfo()
	})
</script>

<style lang="scss" scoped>
	// ==================== 基础变量 ====================
	$primary: #d5b98d;
	$primary-light: #e8dcc4;
	$primary-dark: #b89a6e;
	$bg: #f7f4ef;
	$white: #ffffff;
	$text-main: #2c2c2c;
	$text-sub: #8a8a8a;
	$text-light: #b0b0b0;
	$border: #ede8df;
	$brown: #5a4638;
	$brown-light: #7a6b5d;
	$success: #7eb89a;
	$warning: #e8b87d;
	$danger: #d4847a;

	// ==================== 页面容器 ====================
	.vip-page {
		min-height: 100vh;
		background: $bg;
		padding: 24rpx 32rpx 52rpx;
		box-sizing: border-box;
	}

	// ==================== 顶部英雄区 ====================
	.vip-hero {
		padding: 40rpx 32rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
		box-shadow: 0 4rpx 20rpx rgba(213, 185, 141, 0.25);
		margin-bottom: 8rpx;
	}

	.vip-hero-title {
		display: block;
		font-size: 40rpx;
		font-weight: 700;
		color: $white;
		line-height: 1.3;
	}

	.vip-hero-desc {
		display: block;
		margin-top: 12rpx;
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.8);
		line-height: 1.6;
	}

	// ==================== 区块标题 ====================
	.section-title {
		display: block;
		margin: 32rpx 0 20rpx;
		font-size: 28rpx;
		font-weight: 600;
		color: $brown;
	}

	// ==================== 空状态 ====================
	.empty-block {
		padding: 48rpx 0;
		text-align: center;
		font-size: 26rpx;
		color: $text-sub;
	}

	// ==================== 权益网格 ====================
	.benefit-grid {
		display: grid;
		grid-template-columns: repeat(4, minmax(0, 1fr));
		gap: 16rpx;
	}

	.benefit-card {
		background: $white;
		border-radius: 20rpx;
		padding: 24rpx 12rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		gap: 12rpx;
	}

	.benefit-title {
		font-size: 22rpx;
		color: $brown-light;
		text-align: center;
		line-height: 1.4;
	}

	// ==================== 套餐区域 ====================
	.plans-section {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
		margin-bottom: 8rpx;
	}

	.plan-card {
		position: relative;
		background: $white;
		border-radius: 20rpx;
		padding: 28rpx 24rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
		border: 2rpx solid transparent;
		transition: all 0.2s ease;

		&.active {
			border-color: $primary;
			background: linear-gradient(135deg, #fdfbf7 0%, #f9f5ee 100%);
			box-shadow: 0 4rpx 16rpx rgba(213, 185, 141, 0.15);
		}

		&.recommend {
			padding-top: 44rpx;
		}
	}

	.plan-recommend-tag {
		position: absolute;
		top: 0;
		right: 24rpx;
		padding: 6rpx 16rpx;
		background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
		color: $white;
		font-size: 20rpx;
		font-weight: 600;
		border-bottom-left-radius: 12rpx;
		border-bottom-right-radius: 12rpx;
	}

	.plan-left {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
		flex: 1;
		min-width: 0;
	}

	.plan-name-row {
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}

	.plan-title {
		font-size: 32rpx;
		font-weight: 700;
		color: $brown;
	}

	.plan-desc {
		font-size: 22rpx;
		color: $text-sub;
		line-height: 1.4;
	}

	.plan-right {
		display: flex;
		align-items: center;
		gap: 20rpx;
		flex-shrink: 0;
	}

	.plan-price-wrap {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
		gap: 4rpx;
	}

	.plan-original-price {
		font-size: 22rpx;
		color: $text-light;
		text-decoration: line-through;
	}

	.plan-price {
		font-size: 40rpx;
		font-weight: 700;
		color: $primary-dark;
	}

	.plan-check {
		width: 40rpx;
		height: 40rpx;
		border-radius: 50%;
		border: 2rpx solid $border;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		transition: all 0.2s ease;

		.plan-card.active & {
			border-color: $primary;
			background: $primary;
		}
	}

	.plan-check-inner {
		width: 16rpx;
		height: 16rpx;
		border-radius: 50%;
		background: $white;
	}

	// ==================== 支付区域 ====================
	.pay-section {
		margin-top: 32rpx;
	}

	.vip-tip {
		display: block;
		margin-top: 16rpx;
		text-align: center;
		font-size: 22rpx;
		color: $text-sub;
		line-height: 1.5;
	}

	// ==================== 记录弹窗 ====================
	.record-popup {
		padding: 28rpx 28rpx 40rpx;
		max-height: 72vh;
		box-sizing: border-box;
	}

	.record-popup-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 24rpx;
	}

	.record-popup-title {
		font-size: 32rpx;
		font-weight: 700;
		color: $brown;
	}

	.record-popup-close {
		font-size: 26rpx;
		color: $text-sub;
	}

	.record-scroll {
		max-height: 58vh;
	}

	.record-empty {
		padding: 80rpx 0;
		text-align: center;
		font-size: 26rpx;
		color: $text-sub;
	}

	.record-card {
		padding: 24rpx;
		margin-bottom: 18rpx;
		border-radius: 20rpx;
		background: $white;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
	}

	.record-card-top {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.record-plan {
		font-size: 30rpx;
		font-weight: 700;
		color: $brown;
	}

	.record-status {
		font-size: 22rpx;
		font-weight: 600;
		padding: 4rpx 12rpx;
		border-radius: 8rpx;

		&.success {
			color: $success;
			background: rgba(126, 184, 154, 0.1);
		}

		&.pending {
			color: $warning;
			background: rgba(232, 184, 125, 0.1);
		}

		&.canceled {
			color: $danger;
			background: rgba(212, 132, 122, 0.1);
		}

		&.default {
			color: $text-sub;
			background: rgba(138, 138, 138, 0.08);
		}
	}

	.record-order-no {
		display: block;
		margin-top: 12rpx;
		font-size: 22rpx;
		color: $text-sub;
	}

	.record-card-bottom {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 16rpx;
	}

	.record-price {
		font-size: 30rpx;
		font-weight: 700;
		color: $primary-dark;
	}

	.record-time {
		font-size: 22rpx;
		color: $text-sub;
	}
</style>