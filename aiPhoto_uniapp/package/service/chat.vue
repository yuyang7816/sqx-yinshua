<template>
	<view class="chat-page">
		<scroll-view scroll-y class="chat-scroll" :scroll-into-view="scrollIntoView">
			<view v-if="loadingOlder" class="history-tip">加载历史消息...</view>
			<view v-if="loading && !messages.length" class="empty-block">加载中...</view>
			<view v-else-if="sessionError" class="empty-block">
				<text class="empty-title">客服连接失败</text>
				<text class="empty-desc">请检查网络后重试，或稍后再来咨询。</text>
				<u-button text="重新连接" shape="circle" plain color="#d3ab72" customStyle="margin-top: 24rpx;"
					@click="retrySession" />
			</view>
			<view v-else-if="!loading && !messages.length" class="empty-block">
				<text class="empty-title">暂无消息</text>
				<text class="empty-desc">你可以直接输入问题，客服上线后会尽快回复。</text>
			</view>
			<view v-for="item in messages" :id="`msg-${item.id}`" :key="item.id" class="chat-item" :class="item.senderType">
				<view class="chat-row">
					<u-image v-if="item.senderType === 'admin'" class="chat-avatar" :src="resolveAvatar(item.senderAvatar)"
						width="64rpx" height="64rpx" radius="16rpx" mode="aspectFill" />
					<view class="chat-body">
						<text class="chat-name">{{ item.senderName || (item.senderType === 'admin' ? '在线客服' : '我') }}</text>
						<view class="chat-bubble">{{ item.content }}</view>
						<text class="chat-time">{{ item.createTime }}</text>
					</view>
					<u-image v-if="item.senderType === 'user'" class="chat-avatar" :src="resolveAvatar(item.senderAvatar)"
						width="64rpx" height="64rpx" radius="16rpx" mode="aspectFill" />
				</view>
			</view>
			<view id="chat-bottom" />
			<view class="chat-scroll-safe-space"></view>
		</scroll-view>

		<view class="chat-input-bar">
			<u-input v-model="inputText" placeholder="请输入消息" border="surround" />
			<u-button text="发送" shape="circle" color="#d3ab72" :loading="sending" customStyle="margin-left: 16rpx;"
				@click="sendMessage" style="width: 20%;" />
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		nextTick,
		ref
	} from 'vue'
	import {
		onLoad,
		onPullDownRefresh,
		onReachBottom,
		onShow,
		onUnload
	} from '@dcloudio/uni-app'
	import {
		hideListLoading,
		LIST_PAGE_SIZE,
		showListLoading
	} from '@/common/listPage.js'
	import config from '@/common/config.js'
	import {
		refreshNotifyBadge
	} from '@/common/notify.js'

	const {
		proxy
	} = getCurrentInstance()
	const sessionId = ref(null)
	const sessionError = ref(false)
	const messages = ref([])
	const loading = ref(false)
	const loadingOlder = ref(false)
	const loadingNewer = ref(false)
	const messageTotal = ref(0)
	const minLoadedPage = ref(1)
	const maxLoadedPage = ref(1)
	const inputText = ref('')
	const sending = ref(false)
	const scrollIntoView = ref('')
	let pollTimer = null

	const hasOlderMessages = computed(() => minLoadedPage.value > 1)
	const hasNewerMessages = computed(() => maxLoadedPage.value * LIST_PAGE_SIZE < messageTotal.value)

	const fetchMessagePage = async pageNo => {
		const res = await proxy.$http.postJson('/app/photo/cs/message/page', {
			sessionId: sessionId.value,
			page: pageNo,
			limit: LIST_PAGE_SIZE
		})
		if (res.code !== 0 || !res.data) {
			return null
		}
		return {
			list: Array.isArray(res.data.records) ? res.data.records : [],
			total: Number(res.data.total || 0)
		}
	}

	const resolveLastPage = total => Math.max(1, Math.ceil(total / LIST_PAGE_SIZE))

	const resolveAvatar = url => {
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

	const ensureLogin = () => {
		if (uni.getStorageSync('token')) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent('/package/service/chat')}`
		})
		return false
	}

	const scrollToBottom = async () => {
		await nextTick()
		scrollIntoView.value = 'chat-bottom'
	}

	const loadMessages = async (options = {}) => {
		const {
			silent = false,
			reset = false,
			loadOlder = false,
			loadNewer = false
		} = options
		if (!sessionId.value) {
			return
		}
		if (loading.value || loadingOlder.value || loadingNewer.value) {
			return
		}
		if (loadOlder && !hasOlderMessages.value) {
			return
		}
		if (loadNewer && !hasNewerMessages.value) {
			return
		}
		if (reset && !silent) {
			loading.value = true
			showListLoading()
		} else if (loadOlder) {
			loadingOlder.value = true
		} else if (loadNewer) {
			loadingNewer.value = true
		}
		try {
			if (reset) {
				const firstPage = await fetchMessagePage(1)
				if (!firstPage) {
					messages.value = []
					messageTotal.value = 0
					minLoadedPage.value = 1
					maxLoadedPage.value = 1
					return
				}
				messageTotal.value = firstPage.total
				const lastPage = resolveLastPage(firstPage.total)
				const targetPage = lastPage > 1 ? await fetchMessagePage(lastPage) : firstPage
				const pageData = targetPage || firstPage
				messages.value = pageData.list
				minLoadedPage.value = lastPage
				maxLoadedPage.value = lastPage
				await scrollToBottom()
				if (!silent) {
					await refreshNotifyBadge(proxy.$http)
				}
				return
			}
			if (loadOlder) {
				const targetPage = minLoadedPage.value - 1
				const pageData = await fetchMessagePage(targetPage)
				if (pageData?.list?.length) {
					messages.value = pageData.list.concat(messages.value)
					messageTotal.value = pageData.total
					minLoadedPage.value = targetPage
				}
				return
			}
			if (loadNewer) {
				const targetPage = maxLoadedPage.value + 1
				const pageData = await fetchMessagePage(targetPage)
				if (pageData?.list?.length) {
					messages.value = messages.value.concat(pageData.list)
					messageTotal.value = pageData.total
					maxLoadedPage.value = targetPage
					await scrollToBottom()
				}
				return
			}
			const lastPage = resolveLastPage(messageTotal.value || LIST_PAGE_SIZE)
			const pageData = await fetchMessagePage(lastPage)
			if (!pageData) {
				return
			}
			messageTotal.value = pageData.total
			const latestPage = resolveLastPage(pageData.total)
			if (latestPage > maxLoadedPage.value) {
				const latestData = latestPage === lastPage ? pageData : await fetchMessagePage(latestPage)
				const latestList = latestData?.list || []
				const existingIds = new Set(messages.value.map(item => item.id))
				const appended = latestList.filter(item => !existingIds.has(item.id))
				if (appended.length) {
					messages.value = messages.value.concat(appended)
					maxLoadedPage.value = latestPage
					await scrollToBottom()
				}
			}
		} catch (error) {
			console.error('loadMessages failed', error)
			if (reset && !silent) {
				uni.showToast({
					title: '消息加载失败，请稍后重试',
					icon: 'none'
				})
			}
		} finally {
			loading.value = false
			loadingOlder.value = false
			loadingNewer.value = false
			if (reset && !silent) {
				hideListLoading()
			}
		}
	}

	const initSession = async () => {
		sessionError.value = false
		if (sessionId.value) {
			await loadMessages({
				reset: true
			})
			return
		}
		try {
			const res = await proxy.$http.postJson('/app/photo/cs/session/get', {})
			if (res.code === 0 && res.data?.id) {
				sessionId.value = res.data.id
				await loadMessages({
					reset: true
				})
				return
			}
			sessionError.value = true
			uni.showToast({
				title: res.msg || '客服连接失败，请稍后重试',
				icon: 'none'
			})
		} catch (error) {
			sessionError.value = true
			uni.showToast({
				title: error?.msg || error?.message || '客服连接失败，请稍后重试',
				icon: 'none'
			})
		}
	}

	const retrySession = async () => {
		sessionId.value = null
		messages.value = []
		await initSession()
	}

	const sendMessage = async () => {
		const content = inputText.value.trim()
		if (!content || !sessionId.value || sending.value) {
			return
		}
		sending.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/cs/message/send', {
				sessionId: sessionId.value,
				content
			})
			if (res.code === 0) {
				inputText.value = ''
				await loadMessages({
					silent: true,
					reset: true
				})
			}
		} catch (error) {
			uni.showToast({
				title: error?.msg || '发送失败',
				icon: 'none'
			})
		} finally {
			sending.value = false
		}
	}

	const startPolling = () => {
		stopPolling()
		pollTimer = setInterval(() => {
			loadMessages({
				silent: true
			})
		}, 5000)
	}

	const stopPolling = () => {
		if (pollTimer) {
			clearInterval(pollTimer)
			pollTimer = null
		}
	}

	onLoad(option => {
		if (option.sessionId) {
			sessionId.value = Number(option.sessionId)
		}
	})

	onShow(async () => {
		if (!ensureLogin()) {
			return
		}
		await initSession()
		startPolling()
		await refreshNotifyBadge(proxy.$http)
	})

	onUnload(() => {
		stopPolling()
	})

	onPullDownRefresh(async () => {
		await loadMessages({
			loadOlder: true
		})
		uni.stopPullDownRefresh()
	})

	onReachBottom(() => {
		loadMessages({
			loadNewer: true
		})
	})
</script>

<style lang="scss" scoped>
	.chat-page {
		height: 100vh;
		min-height: 100vh;
		display: flex;
		flex-direction: column;
		background: #faf8f5;
		overflow: hidden;
	}

	.chat-scroll {
		flex: 1;
		padding: 24rpx;
		padding-bottom: 180rpx;
		padding-bottom: calc(180rpx + env(safe-area-inset-bottom));
		padding-bottom: calc(180rpx + constant(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.chat-scroll-safe-space {
		height: 12rpx;
	}

	.empty-block {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		margin-top: 200rpx;
		padding: 0 48rpx;
		font-size: 26rpx;
		color: #c0b5aa;
		text-align: center;
	}

	.empty-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #5b4739;
	}

	.empty-desc {
		margin-top: 12rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: #9a8a7a;
	}

	.history-tip {
		padding: 12rpx 0 24rpx;
		text-align: center;
		font-size: 22rpx;
		color: #c0b5aa;
	}

	.chat-item {
		margin-bottom: 32rpx;
	}

	.chat-row {
		display: flex;
		align-items: flex-start;
		gap: 16rpx;
	}

	.chat-item.user .chat-row {
		justify-content: flex-end;
	}

	.chat-item.admin .chat-row {
		justify-content: flex-start;
	}

	.chat-avatar {
		flex-shrink: 0;
	}

	.chat-body {
		display: flex;
		flex-direction: column;
		max-width: 72%;
	}

	.chat-item.user .chat-body {
		align-items: flex-end;
	}

	.chat-item.admin .chat-body {
		align-items: flex-start;
	}

	.chat-name {
		margin-bottom: 6rpx;
		font-size: 22rpx;
		color: #b0a090;
	}

	.chat-bubble {
		padding: 20rpx 24rpx;
		border-radius: 8rpx 20rpx 20rpx 20rpx;
		background: #ffffff;
		font-size: 28rpx;
		line-height: 1.6;
		color: #5c483a;
		word-break: break-word;
	}

	.chat-item.user .chat-bubble {
		background: #d5b98d;
		color: #ffffff;
		border-radius: 20rpx 8rpx 20rpx 20rpx;
	}

	.chat-time {
		margin-top: 8rpx;
		font-size: 20rpx;
		color: #c0b5aa;
	}

	.chat-input-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 30;
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
		padding: 16rpx 24rpx calc(16rpx + constant(safe-area-inset-bottom));
		background: #ffffff;
		border-top: 1rpx solid rgba(0, 0, 0, 0.04);
		box-sizing: border-box;
		flex-shrink: 0;
	}

	.chat-input-bar :deep(.u-input) {
		flex: 1;
		border-radius: 32rpx !important;
		background: #f5f2ee !important;
		border-color: transparent !important;
		padding: 0 !important;
	}

	.chat-input-bar :deep(.u-input__content) {
		min-height: 72rpx !important;
		padding: 0 12rpx !important;
	}

	.chat-input-bar :deep(.u-input__content__field-wrapper__field) {
		font-size: 28rpx !important;
		color: #5c483a !important;
	}

	.chat-input-bar :deep(.u-button) {
		height: 72rpx !important;
		padding: 0 32rpx !important;
		font-size: 28rpx !important;
		font-weight: 600 !important;
	}
</style>
