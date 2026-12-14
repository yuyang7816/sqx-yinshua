<template>
	<view class="payment-records-page">
		<view class="section-head">
			<text class="section-title">资金明细</text>
			<text class="section-desc">查看您的充值、消费等资金流水</text>
		</view>

		<view v-if="loading && !records.length" class="empty-block">加载中...</view>
		<view v-else-if="!records.length" class="empty-block">暂无资金明细</view>
		<view v-else class="record-list">
			<view v-for="item in records" :key="item.id" class="record-item">
				<view class="record-main">
					<text class="record-title">{{ item.title || '资金明细' }}</text>
					<text class="record-desc">{{ item.description || item.createTime || '' }}</text>
				</view>
				<text class="record-amount" :class="{ income: item.direction === 1 }">
					{{ formatAmount(item) }}
				</text>
			</view>
		</view>

		<view v-if="records.length" class="list-footer">
			<text class="footer-text">{{ hasMore ? '上拉加载更多' : '没有更多了' }}</text>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onPullDownRefresh,
		onReachBottom,
		onShow
	} from '@dcloudio/uni-app'
	import {
		hideListLoading,
		LIST_PAGE_SIZE,
		mergePageRecords,
		showListLoading
	} from '@/common/listPage.js'

	const {
		proxy
	} = getCurrentInstance()

	const records = ref([])
	const loading = ref(false)
	const loadingMore = ref(false)
	const page = ref(1)
	const total = ref(0)

	const hasMore = computed(() => records.value.length < total.value)

	const formatAmount = item => {
		const prefix = item.direction === 1 ? '+' : '-'
		return `${prefix}${Number(item.amount || 0).toFixed(2)}`
	}

	const ensureLogin = () => {
		if (!uni.getStorageSync('token')) {
			uni.showToast({
				title: '请先登录',
				icon: 'none'
			})
			setTimeout(() => {
				uni.navigateTo({
					url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Fpayment-records'
				})
			}, 800)
			return false
		}
		return true
	}

	const loadRecords = async (reset = false) => {
		if (!ensureLogin()) {
			return
		}
		if (loading.value || loadingMore.value) {
			return
		}
		if (!reset && !hasMore.value) {
			return
		}
		if (reset) {
			page.value = 1
			records.value = []
			loading.value = true
			showListLoading()
		} else {
			loadingMore.value = true
		}
		const currentPage = page.value
		try {
			const res = await proxy.$http.postJson('/app/userWalletTransaction/page', {
				page: currentPage,
				limit: LIST_PAGE_SIZE
			})
			if (res.code === 0 && res.data) {
				const list = res.data.records || []
				total.value = Number(res.data.total || 0)
				records.value = mergePageRecords(records.value, list, reset)
				if (list.length >= LIST_PAGE_SIZE && records.value.length < total.value) {
					page.value = currentPage + 1
				}
			} else if (reset) {
				records.value = []
				total.value = 0
			}
		} catch (error) {
			console.error('loadRecords failed', error)
			if (reset) {
				records.value = []
				total.value = 0
			}
		} finally {
			loading.value = false
			loadingMore.value = false
			if (reset) {
				hideListLoading()
			}
		}
	}

	onShow(() => {
		loadRecords(true)
	})

	onPullDownRefresh(async () => {
		await loadRecords(true)
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadRecords(false)
	})
</script>

<style lang="scss" scoped>
	.payment-records-page {
		min-height: 100vh;
		padding: 24rpx;
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.section-head {
		margin: 8rpx 8rpx 24rpx;
	}

	.section-title {
		display: block;
		font-size: 34rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.section-desc {
		display: block;
		margin-top: 10rpx;
		font-size: 24rpx;
		color: #9e9080;
	}

	.record-list {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}

	.record-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 28rpx 24rpx;
		border-radius: 20rpx;
		background: #fff;
	}

	.record-main {
		flex: 1;
		min-width: 0;
		padding-right: 24rpx;
	}

	.record-title {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.record-desc {
		display: block;
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #9e9080;
		word-break: break-all;
	}

	.record-amount {
		font-size: 30rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.record-amount.income {
		color: #c58b3d;
	}

	.empty-block,
	.list-footer {
		padding: 48rpx 0;
		text-align: center;
		color: #9e9080;
		font-size: 26rpx;
	}
</style>
