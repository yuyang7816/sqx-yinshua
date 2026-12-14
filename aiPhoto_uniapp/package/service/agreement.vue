<template>
	<scroll-view class="agreement-page" scroll-y>
		<view class="agreement-card">
			<text class="agreement-title">{{ agreement.title }}</text>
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
	const agreement = ref({
		title: '',
		content: ''
	})

	const richContent = computed(() => formatRichContent(agreement.value.content))

	const loadAgreement = async () => {
		try {
			const res = await proxy.$http.get('/app/photo/content/get', {
				configCode: 'user_agreement'
			})
			if (res.code === 0 && res.data) {
				agreement.value = {
					title: res.data.title || agreement.value.title,
					content: res.data.content || agreement.value.content
				}
			}
		} catch (error) {
			console.error('loadAgreement failed', error)
		}
	}

	onShow(() => {
		loadAgreement()
	})
</script>

<style lang="scss" scoped>
	.agreement-page {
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
