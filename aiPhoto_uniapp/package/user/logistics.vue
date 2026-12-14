<template>
	<view class="logistics-page">
		<view v-if="loading" class="loading-card">
			<u-loading-icon mode="circle" color="#d3ab72" />
			<text class="loading-text">物流信息加载中</text>
		</view>

		<template v-else-if="logistics">
			<view class="summary-card">
				<view class="summary-head">
					<text class="summary-status">{{ logistics.currentStatus || logistics.statusText }}</text>
					<text class="summary-tag" :class="{ shipped: logistics.shipped }">
						{{ logistics.shipped ? '运输中' : '待发货' }}
					</text>
				</view>
				<view v-if="logistics.logisticsCompany || logistics.logisticsNo" class="summary-row">
					<text class="summary-label">承运快递</text>
					<text class="summary-value">{{ logistics.logisticsCompany || '-' }}</text>
				</view>
				<view v-if="logistics.logisticsNo" class="summary-row">
					<text class="summary-label">运单号码</text>
					<view class="copy-wrap" @click="copyText(logistics.logisticsNo)">
						<text class="summary-value">{{ logistics.logisticsNo }}</text>
						<text class="copy-action">复制</text>
					</view>
				</view>
				<view v-if="logistics.fullAddress" class="summary-row">
					<text class="summary-label">收货地址</text>
					<view class="summary-value summary-address">
						<text>{{ logistics.receiverName }} </text>
						<phone-text :phone="logistics.receiverPhone" />
						<text> · {{ logistics.fullAddress }}</text>
					</view>
				</view>
			</view>

			<view class="track-card">
				<text class="section-title">物流轨迹</text>
				<view v-if="!logistics.tracks?.length" class="empty-track">
					<text>暂无物流轨迹，请稍后再试</text>
				</view>
				<view v-for="(item, index) in logistics.tracks" :key="`${item.time}-${index}`" class="track-row">
					<view class="track-axis">
						<view class="track-dot" :class="{ active: index === 0 }"></view>
						<view v-if="index !== logistics.tracks.length - 1" class="track-line"></view>
					</view>
					<view class="track-content">
						<text class="track-context" :class="{ active: index === 0 }">{{ item.context }}</text>
						<text class="track-time">{{ item.time || '待更新' }}</text>
					</view>
				</view>
			</view>

			<view v-if="logistics.thirdPartyQuery === false && logistics.shipped && logistics.queryTip" class="tip-card">
				<text>{{ logistics.queryTip }}</text>
			</view>
		</template>

		<view v-else class="empty-card">
			<text class="empty-title">暂无物流信息</text>
			<text class="empty-desc">订单可能尚未进入发货流程，请返回订单详情查看。</text>
		</view>
	</view>
</template>

<script setup>
	import {
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onLoad,
		onPullDownRefresh
	} from '@dcloudio/uni-app'
	import PhoneText from '@/components/phone-text/phone-text.vue'

	const {
		proxy
	} = getCurrentInstance()

	const orderId = ref('')
	const loading = ref(false)
	const logistics = ref(null)

	const loadLogistics = async () => {
		if (!orderId.value) {
			logistics.value = null
			return
		}
		loading.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/order/logistics', {
				id: Number(orderId.value)
			})
			if (res.code === 0 && res.data) {
				logistics.value = res.data
			} else {
				logistics.value = null
				uni.showToast({
					title: res.msg || '查询物流失败',
					icon: 'none'
				})
			}
		} catch (error) {
			logistics.value = null
			uni.showToast({
				title: error?.msg || error?.message || '查询物流失败',
				icon: 'none'
			})
		} finally {
			loading.value = false
			uni.stopPullDownRefresh()
		}
	}

	const copyText = text => {
		if (!text) {
			return
		}
		uni.setClipboardData({
			data: `${text}`,
			success: () => {
				uni.showToast({
					title: '已复制',
					icon: 'none'
				})
			}
		})
	}

	onLoad(option => {
		orderId.value = option.orderId || option.id || ''
		loadLogistics()
	})

	onPullDownRefresh(() => {
		loadLogistics()
	})
</script>

<style lang="scss" scoped>
	.logistics-page {
		min-height: 100vh;
		padding: 24rpx 28rpx 40rpx;
		box-sizing: border-box;
		background: #f7f1e7;
	}

	.loading-card,
	.summary-card,
	.track-card,
	.tip-card,
	.empty-card {
		background: #ffffff;
		border-radius: 28rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.loading-card,
	.empty-card {
		padding: 80rpx 40rpx;
		text-align: center;
	}

	.loading-text,
	.empty-title,
	.empty-desc,
	.section-title,
	.summary-status,
	.summary-tag,
	.summary-label,
	.summary-value,
	.track-context,
	.track-time {
		display: block;
	}

	.loading-text {
		margin-top: 20rpx;
		font-size: 24rpx;
		color: #9b8d7e;
	}

	.summary-card,
	.track-card,
	.tip-card {
		padding: 30rpx;
		margin-bottom: 22rpx;
	}

	.summary-head {
		display: flex;
		justify-content: space-between;
		align-items: center;
		gap: 16rpx;
		margin-bottom: 24rpx;
	}

	.summary-status {
		flex: 1;
		font-size: 34rpx;
		font-weight: 700;
		color: #5a4638;
		line-height: 1.5;
	}

	.summary-tag {
		padding: 8rpx 18rpx;
		border-radius: 999rpx;
		background: #fff6e7;
		color: #d39a48;
		font-size: 22rpx;
		white-space: nowrap;
	}

	.summary-tag.shipped {
		background: #edf3ff;
		color: #4d87ff;
	}

	.summary-row {
		display: flex;
		justify-content: space-between;
		gap: 20rpx;
		padding: 18rpx 0;
	}

	.summary-label {
		width: 140rpx;
		flex-shrink: 0;
		font-size: 24rpx;
		color: #9b8d7e;
	}

	.summary-value {
		flex: 1;
		font-size: 24rpx;
		color: #5a4638;
		text-align: right;
		line-height: 1.7;
	}

	.summary-address {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		flex-wrap: wrap;
		gap: 4rpx;
	}

	.copy-wrap {
		flex: 1;
		display: flex;
		justify-content: flex-end;
		align-items: center;
		gap: 12rpx;
	}

	.copy-action {
		font-size: 22rpx;
		color: #c09357;
	}

	.section-title {
		font-size: 32rpx;
		font-weight: 700;
		color: #5a4638;
		margin-bottom: 24rpx;
	}

	.empty-track {
		padding: 40rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: #9b8d7e;
	}

	.track-row {
		display: flex;
		gap: 18rpx;
	}

	.track-axis {
		display: flex;
		flex-direction: column;
		align-items: center;
		flex-shrink: 0;
	}

	.track-dot {
		width: 22rpx;
		height: 22rpx;
		border-radius: 50%;
		background: #e6ded1;
		border: 4rpx solid #f5eee4;
	}

	.track-dot.active {
		background: #d3ab72;
		box-shadow: 0 0 0 8rpx rgba(211, 171, 114, 0.14);
	}

	.track-line {
		width: 4rpx;
		flex: 1;
		min-height: 72rpx;
		margin-top: 8rpx;
		background: #eee4d6;
	}

	.track-content {
		flex: 1;
		padding-bottom: 28rpx;
	}

	.track-context {
		font-size: 28rpx;
		line-height: 1.7;
		color: #8f8070;
	}

	.track-context.active {
		color: #5a4638;
		font-weight: 600;
	}

	.track-time {
		margin-top: 10rpx;
		font-size: 22rpx;
		color: #b19e89;
	}

	.tip-card {
		font-size: 22rpx;
		line-height: 1.8;
		color: #9b8d7e;
	}

	.empty-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #5a4638;
	}

	.empty-desc {
		margin-top: 16rpx;
		font-size: 24rpx;
		line-height: 1.8;
		color: #9c8f80;
	}
</style>
