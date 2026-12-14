<template>
	<scroll-view class="agreement-page" scroll-y>
		<view class="agreement-card">
			<text class="agreement-title">{{ aboutInfo.title }}</text>
			<view class="agreement-content">
				<up-parse :content="richContent" />
			</view>
		</view>
	</scroll-view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import {
		formatRichContent
	} from '@/common/richContent.js'

	const { proxy } = getCurrentInstance()
	const aboutInfo = ref({
		title: '',
		content: ''
	})

	const richContent = computed(() => formatRichContent(aboutInfo.value.content))

	const loadAboutInfo = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/content/get', {
				configCode: 'about_us'
			})
			if (res.code === 0 && res.data) {
				aboutInfo.value = {
					title: res.data.title || '',
					content: res.data.content || res.data.desc || ''
				}
			}
		} catch (error) {
			console.error('loadAboutInfo failed', error)
		}
	}

	onShow(() => {
		loadAboutInfo()
	})
</script>

<style lang="scss" scoped>
	.agreement-page {
		height: 100vh;
		padding: 28rpx;
		box-sizing: border-box;
	}

	.agreement-card {
		padding: 34rpx 30rpx;
		background: #ffffff;
		border-radius: 30rpx;
		box-shadow: 0 16rpx 32rpx rgba(119, 95, 66, 0.06);
	}

	.agreement-title {
		display: block;
		font-size: 40rpx;
		font-weight: 700;
		color: #5b4739;
	}

	.agreement-content {
		margin-top: 16rpx;
		font-size: 26rpx;
		line-height: 1.9;
		color: #8f8070;
	}
</style>
