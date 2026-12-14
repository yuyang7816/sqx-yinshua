<template>
	<view class="chat-list-page">
		<view v-if="loading" class="empty-block">加载中...</view>
		<view v-else-if="!noticeList.length" class="empty-block">暂无消息通知</view>
		<view v-for="item in noticeList" :key="item.key" class="session-card" @click="openItem(item)">
			<view class="session-top">
				<view class="session-title-row">
					<text v-if="item.typeTag" class="type-tag" :class="item.typeClass">{{ item.typeTag }}</text>
					<text class="session-title">{{ item.title }}</text>
				</view>
				<u-badge v-if="item.badge" :value="item.badge" bgColor="#d9534f" color="#ffffff" :show="true" />
				<text v-else-if="item.status" class="status-text" :class="item.statusType">{{ item.status }}</text>
			</view>
			<text class="session-message">{{ item.message }}</text>
			<text class="session-time">{{ formatTime(item.time) }}</text>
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
		onReachBottom,
		onShow
	} from '@dcloudio/uni-app'
	import {
		LIST_PAGE_SIZE,
		mergePageRecords
	} from '@/common/listPage.js'
	import {
		markMessageRead,
		refreshNotifyBadge,
		requestNotifySubscribe
	} from '@/common/notify.js'

	const {
		proxy
	} = getCurrentInstance()
	const loading = ref(false)
	const loadingMore = ref(false)
	const noticeList = ref([])
	const page = ref(1)
	const total = ref(0)
	const hasMore = computed(() => noticeList.value.length < total.value)

	const ensureLogin = () => {
		if (uni.getStorageSync('token')) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent('/package/service/chat-list')}`
		})
		return false
	}

	const formatTime = timeStr => {
		if (!timeStr) {
			return ''
		}
		return String(timeStr).replace('T', ' ').slice(0, 19)
	}

	const loadNoticeList = async (reset = false) => {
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
			noticeList.value = []
			loading.value = true
		} else {
			loadingMore.value = true
		}
		const currentPage = page.value
		try {
			if (reset) {
				await requestNotifySubscribe(proxy.$http)
			}
			const res = await proxy.$http.postJson('/app/photo/notify/list', {
				page: currentPage,
				limit: LIST_PAGE_SIZE
			})
			if (res.code === 0 && res.data) {
				const list = res.data.records || []
				total.value = Number(res.data.total || 0)
				noticeList.value = mergePageRecords(noticeList.value, list, reset)
				if (list.length >= LIST_PAGE_SIZE && noticeList.value.length < total.value) {
					page.value = currentPage + 1
				}
			} else if (reset) {
				noticeList.value = []
				total.value = 0
			}
		} catch (error) {
			if (reset) {
				noticeList.value = []
				total.value = 0
			}
			console.error('loadNoticeList failed', error)
		} finally {
			loading.value = false
			loadingMore.value = false
			if (reset) {
				refreshNotifyBadge(proxy.$http)
			}
		}
	}

	const openItem = async item => {
		if (item.type === 'message' && item.refId) {
			await markMessageRead(proxy.$http, item.refId)
			item.badge = null
			item.unread = false
			await refreshNotifyBadge(proxy.$http)
		}
		const url = item.url || (item.type === 'cs' ?
			`/package/service/chat?sessionId=${item.refId}` :
			'/package/service/chat-list')
		uni.navigateTo({
			url: url.startsWith('/') ? url : `/${url}`
		})
	}

	onShow(() => {
		loadNoticeList(true)
	})

	onReachBottom(() => {
		loadNoticeList(false)
	})
</script>

<style lang="scss" scoped>
	.chat-list-page {
		background: #faf8f5;
		padding: 24rpx;
		box-sizing: border-box;
	}

	.empty-block {
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 160rpx 0;
		font-size: 28rpx;
		color: #c0b5aa;
	}

	.session-card {
		padding: 28rpx;
		margin-bottom: 16rpx;
		background: #ffffff;
		border-radius: 20rpx;
		transition: transform 0.15s ease;
	}

	.session-card:active {
		transform: scale(0.98);
	}

	.session-top {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 12rpx;
	}

	.session-title-row {
		display: flex;
		align-items: center;
		gap: 12rpx;
		min-width: 0;
		flex: 1;
	}

	.type-tag {
		flex-shrink: 0;
		padding: 4rpx 14rpx;
		border-radius: 8rpx;
		font-size: 20rpx;
		font-weight: 600;
	}

	.type-tag.cs {
		color: #8a7a6a;
		background: #f0ebe5;
	}

	.type-tag.repair {
		color: #8a6b3d;
		background: #faf2e5;
	}

	.type-tag.print {
		color: #6a7a8a;
		background: #eef3f8;
	}

	.type-tag.wallet {
		color: #6a8a72;
		background: #edf6ef;
	}

	.type-tag.order {
		color: #8a6b3d;
		background: #faf2e5;
	}

	.type-tag.feedback {
		color: #8a7a6a;
		background: #f0ebe5;
	}

	.type-tag.notice {
		color: #7a8a9a;
		background: #eef3f8;
	}

	.session-title,
	.session-message,
	.session-time {
		display: block;
	}

	.session-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #5c483a;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.status-text {
		flex-shrink: 0;
		margin-left: 16rpx;
		font-size: 24rpx;
		color: #a09080;
	}

	.session-message {
		font-size: 26rpx;
		color: #a09080;
		line-height: 1.5;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
	}

	.session-time {
		margin-top: 10rpx;
		font-size: 22rpx;
		color: #c0b5aa;
	}
</style>
