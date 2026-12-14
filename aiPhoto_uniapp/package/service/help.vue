<template>
	<view class="help-page">
		<view v-if="loading" class="empty-block">加载中...</view>
		<view v-else-if="!faqList.length" class="empty-block">暂无帮助内容</view>
		<view v-for="(item, index) in faqList" :key="`${item.title}-${index}`" class="faq-card">
			<text class="faq-question">{{ item.title }}</text>
			<text class="faq-answer">{{ item.content }}</text>
		</view>
	</view>
</template>

<script setup>
	import {
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'

	const { proxy } = getCurrentInstance()
	const faqList = ref([])
	const loading = ref(false)

	const normalizeFaqList = data => {
		const list = Array.isArray(data) ? data : (Array.isArray(data?.content) ? data.content : [])
		return list.map(item => ({
			title: item.title || item.question || item.q || '',
			content: item.content || item.answer || item.a || ''
		})).filter(item => item.title || item.content)
	}

	const loadFaq = async () => {
		loading.value = true
		try {
			const res = await proxy.$http.get('/app/photo/content/get', {
				configCode: 'help_faq'
			})
			if (res.code === 0 && res.data) {
				faqList.value = normalizeFaqList(res.data)
			} else {
				faqList.value = []
			}
		} catch (error) {
			faqList.value = []
			console.error('loadFaq failed', error)
		} finally {
			loading.value = false
		}
	}

	onShow(() => {
		loadFaq()
	})
</script>

<style lang="scss" scoped>
	.help-page {
		// min-height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.empty-block {
		padding: 80rpx 0;
		text-align: center;
		font-size: 26rpx;
		color: #9a8d7d;
	}

	.faq-card {
		padding: 28rpx;
		margin-bottom: 20rpx;
		background: #ffffff;
		border-radius: 28rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.faq-question,
	.faq-answer {
		display: block;
	}

	.faq-question {
		font-size: 30rpx;
		font-weight: 700;
		color: #5c483a;
	}

	.faq-answer {
		margin-top: 16rpx;
		font-size: 26rpx;
		line-height: 1.8;
		color: #918273;
		white-space: pre-wrap;
	}
</style>
