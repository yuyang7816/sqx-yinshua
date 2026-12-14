<template>
	<up-popup :show="show" mode="bottom" round="24" backColor="#FFFFFF" :closeOnClickOverlay="true" @close="handleClose">
		<view class="pay-popup">
			<view class="pay-popup-head">
				<text class="pay-popup-title">{{ title }}</text>
				<text v-if="desc" class="pay-popup-desc">{{ desc }}</text>
			</view>

			<view v-if="showVipBanner" class="pay-vip-banner" @click="handleVipClick">
				<view>
					<text class="pay-vip-title">{{ vipTitle }}</text>
					<text v-if="vipDesc" class="pay-vip-desc">{{ vipDesc }}</text>
				</view>
				<text class="pay-vip-link">{{ vipLinkText }}</text>
			</view>

			<view v-for="item in displayPayOptions" :key="item.value" class="pay-option"
				:class="{ active: selectedPayType === item.value, disabled: item.disabled }"
				@click="!item.disabled && (selectedPayType = item.value)">
				<view class="pay-option-left">
					<view class="pay-option-icon" :style="{ background: item.bg }">
						<u-icon :name="item.icon" :color="item.color" size="18" />
					</view>
					<view>
						<text class="pay-option-title">{{ item.label }}</text>
						<text class="pay-option-desc">{{ item.desc }}</text>
					</view>
				</view>
				<u-icon :name="selectedPayType === item.value ? 'checkbox-mark' : 'checkmark-circle-fill'"
					:color="selectedPayType === item.value ? '#d3ab72' : '#d9cfbf'" size="20" />
			</view>

			<u-button :text="confirmButtonText" shape="circle" color="#d3ab72" :loading="loading" @click="handleConfirm"
				customStyle="margin-top: 24rpx;" />
		</view>
	</up-popup>
</template>

<script setup>
	import {
		computed,
		ref,
		watch
	} from 'vue'
	import {
		getRuntimePlatform,
		getSupportedPayChannels,
		getDefaultPayChannel,
		canUseBalancePay
	} from '@/common/platform.js'

	const props = defineProps({
		show: {
			type: Boolean,
			default: false
		},
		title: {
			type: String,
			default: '选择支付方式'
		},
		desc: {
			type: String,
			default: ''
		},
		amount: {
			type: String,
			default: ''
		},
		payAmount: {
			type: Number,
			default: 0
		},
		walletBalance: {
			type: Number,
			default: null
		},
		loading: {
			type: Boolean,
			default: false
		},
		showVipBanner: {
			type: Boolean,
			default: false
		},
		vipTitle: {
			type: String,
			default: '开通会员后可直接免费使用'
		},
		vipDesc: {
			type: String,
			default: ''
		},
		vipLinkText: {
			type: String,
			default: '去开通'
		}
	})

	const emit = defineEmits(['update:show', 'confirm', 'vip'])

	const payOptions = [{
		label: '微信支付',
		value: 'wechat',
		desc: '推荐使用微信快捷完成支付',
		icon: 'weixin-fill',
		color: '#36c66a',
		bg: '#ecfbf1'
	}, {
		label: '支付宝支付',
		value: 'alipay',
		desc: '使用支付宝安全付款完成支付',
		icon: 'rmb-circle-fill',
		color: '#4b8dff',
		bg: '#edf4ff'
	}, {
		label: '余额支付',
		value: 'balance',
		desc: '优先使用账户余额完成支付',
		icon: 'red-packet-fill',
		color: '#d39a48',
		bg: '#fff6e7'
	}]

	const displayPayOptions = computed(() => {
		const supported = getSupportedPayChannels(getRuntimePlatform())
		const balance = Number(props.walletBalance || 0)
		const showBalance = canUseBalancePay() && props.walletBalance != null && balance > 0
		return payOptions.filter(item => {
			if (item.value === 'balance') {
				return showBalance
			}
			return supported.includes(item.value)
		}).map(item => {
			if (item.value !== 'balance') {
				return {
					...item,
					disabled: false
				}
			}
			const requiredAmount = Number(props.payAmount || 0)
			const insufficient = requiredAmount > 0 && balance < requiredAmount
			return {
				...item,
				disabled: insufficient,
				desc: insufficient ?
					`余额不足，当前余额 ¥${balance.toFixed(2)}` : `当前余额 ¥${balance.toFixed(2)}，可使用余额支付`
			}
		})
	})

	const selectedPayType = ref(getDefaultPayChannel())

	watch(() => props.show, value => {
		if (value) {
			selectedPayType.value = getDefaultPayChannel()
		}
	})

	watch(displayPayOptions, options => {
		if (selectedPayType.value === 'balance' && options.find(item => item.value === 'balance')?.disabled) {
			selectedPayType.value = getDefaultPayChannel()
		}
		if (!options.find(item => item.value === selectedPayType.value)) {
			selectedPayType.value = getDefaultPayChannel()
		}
	}, {
		immediate: true
	})

	const confirmButtonText = computed(() => props.amount ? `确认支付 ${props.amount}` : '确认支付')

	const handleClose = () => {
		emit('update:show', false)
	}

	const handleConfirm = () => {
		const currentOption = displayPayOptions.value.find(item => item.value === selectedPayType.value)
		if (currentOption?.disabled) {
			return
		}
		emit('confirm', selectedPayType.value)
	}

	const handleVipClick = () => {
		emit('vip')
	}
</script>

<style lang="scss" scoped>
	.pay-popup {
		padding: 32rpx 28rpx 40rpx;
	}

	.pay-popup-head {
		text-align: center;
	}

	.pay-popup-title,
	.pay-popup-desc,
	.pay-vip-title,
	.pay-vip-desc,
	.pay-vip-link,
	.pay-option-title,
	.pay-option-desc {
		display: block;
	}

	.pay-popup-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #5a4638;
	}

	.pay-popup-desc {
		margin-top: 14rpx;
		font-size: 24rpx;
		line-height: 1.7;
		color: #968878;
	}

	.pay-vip-banner {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 18rpx;
		padding: 24rpx;
		margin-top: 24rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #5d4a3f 0%, #7b6456 100%);
	}

	.pay-vip-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #ffffff;
	}

	.pay-vip-desc {
		margin-top: 10rpx;
		font-size: 22rpx;
		line-height: 1.6;
		color: rgba(255, 255, 255, 0.84);
	}

	.pay-vip-link {
		font-size: 24rpx;
		font-weight: 600;
		color: #f6d59f;
		white-space: nowrap;
	}

	.pay-option {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 18rpx;
		padding: 24rpx;
		margin-top: 18rpx;
		border-radius: 24rpx;
		background: #ffffff;
		border: 2rpx solid #efe5d6;
	}

	.pay-option.active {
		border-color: #d3ab72;
		box-shadow: 0 12rpx 24rpx rgba(211, 171, 114, 0.12);
	}

	.pay-option.disabled {
		opacity: 0.55;
	}

	.pay-option-left {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex: 1;
	}

	.pay-option-icon {
		width: 64rpx;
		height: 64rpx;
		border-radius: 18rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.pay-option-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #5a4638;
	}

	.pay-option-desc {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #998b7c;
	}
</style>