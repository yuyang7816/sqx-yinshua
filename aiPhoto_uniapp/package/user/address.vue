<template>
	<view class="address-page">
		<view v-if="loading" class="loading-wrap">
			<u-loading-icon mode="circle" color="#d3ab72" />
		</view>

		<view v-else-if="!addressList.length" class="empty-state">
			<text class="empty-title">还没有收货地址</text>
			<text class="empty-desc">添加地址后，冲印照片时可快速选择收货信息</text>
			<u-button text="新增地址" shape="circle" color="#d5b98d" customStyle="margin-top: 36rpx; width: 320rpx;"
				@click="goEdit()" />
		</view>

		<view v-else class="address-list">
			<view v-for="item in addressList" :key="item.id" class="address-card">
				<view class="address-main" @click="goEdit(item.id)">
					<view class="address-head">
						<text class="address-name">{{ item.receiverName }}</text>
						<phone-text class="address-phone" :phone="item.receiverPhone" />
						<text v-if="item.isDefault === 1" class="address-default">默认</text>
					</view>
					<text class="address-detail">{{ item.fullAddress || formatAddress(item) }}</text>
				</view>
				<view class="address-actions">
					<text class="action-btn" :class="{ disabled: item.isDefault === 1 }"
						@click.stop="setDefault(item)">{{ item.isDefault === 1 ? '默认地址' : '设为默认' }}</text>
					<text class="action-btn danger" @click.stop="removeAddress(item)">删除</text>
				</view>
			</view>
		</view>

		<view v-if="addressList.length" class="footer-bar">
			<u-button text="新增地址" shape="circle" color="#d5b98d" @click="goEdit()" />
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
	import PhoneText from '@/components/phone-text/phone-text.vue'

	const {
		proxy
	} = getCurrentInstance()

	const loading = ref(false)
	const addressList = ref([])

	const formatAddress = item => [item.province, item.city, item.district, item.detailAddress].filter(Boolean).join('')

	const loadAddressList = async () => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Faddress'
			})
			return
		}
		loading.value = true
		try {
			const res = await proxy.$http.postJson('/app/base/user/address/list', {
				page: 1,
				limit: 100
			})
			if (res.code === 0) {
				addressList.value = res.data?.records || []
			}
		} catch (error) {
			console.error('loadAddressList failed', error)
		} finally {
			loading.value = false
		}
	}

	const goEdit = id => {
		const url = id ? `/package/user/address-edit?id=${id}` : '/package/user/address-edit'
		uni.navigateTo({
			url
		})
	}

	const setDefault = async item => {
		if (item.isDefault === 1) {
			return
		}
		try {
			const res = await proxy.$http.postJson('/app/base/user/address/setDefault', {
				id: item.id
			})
			if (res.code !== 0) {
				throw new Error(res.msg || '设置失败')
			}
			addressList.value = addressList.value.map(addr => ({
				...addr,
				isDefault: addr.id === item.id ? 1 : 0
			}))
			uni.showToast({
				title: '已设为默认地址',
				icon: 'none'
			})
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '设置失败',
				icon: 'none'
			})
		}
	}

	const removeAddress = item => {
		uni.showModal({
			title: '删除地址',
			content: '确定删除该收货地址吗？',
			success: async res => {
				if (!res.confirm) {
					return
				}
				try {
					const deleteRes = await proxy.$http.postJson('/app/base/user/address/delete', {
						id: item.id
					})
					if (deleteRes.code === 0) {
						uni.showToast({
							title: '已删除',
							icon: 'none'
						})
						loadAddressList()
					}
				} catch (error) {
					uni.showToast({
						title: error?.msg || error?.message || '删除失败',
						icon: 'none'
					})
				}
			}
		})
	}

	onShow(() => {
		loadAddressList()
	})
</script>

<style lang="scss" scoped>
	.address-page {
		min-height: 100vh;
		padding: 24rpx 24rpx calc(140rpx + env(safe-area-inset-bottom));
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.loading-wrap {
		padding-top: 120rpx;
		display: flex;
		justify-content: center;
	}

	.empty-state {
		padding: 120rpx 40rpx 0;
		text-align: center;
	}

	.empty-title,
	.empty-desc {
		display: block;
	}

	.empty-title {
		font-size: 34rpx;
		font-weight: 700;
		color: #5e4a3c;
	}

	.empty-desc {
		margin-top: 16rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: #9b8d7d;
	}

	.address-list {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
	}

	.address-card {
		padding: 28rpx 26rpx 22rpx;
		border-radius: 24rpx;
		background: #ffffff;
		box-shadow: 0 12rpx 28rpx rgba(119, 95, 66, 0.06);
	}

	.address-main {
		padding-bottom: 4rpx;
	}

	.address-head {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex-wrap: wrap;
	}

	.address-name {
		font-size: 30rpx;
		font-weight: 700;
		color: #5e4a3c;
	}

	:deep(.address-phone) {
		font-size: 26rpx;
		color: #8f7f70;
	}

	.address-default {
		padding: 4rpx 14rpx;
		border-radius: 999rpx;
		font-size: 20rpx;
		color: #d1ab72;
		background: #f9eedc;
		border: 1rpx solid rgba(211, 171, 114, 0.22);
	}

	.address-detail {
		display: block;
		margin-top: 14rpx;
		font-size: 24rpx;
		line-height: 1.6;
		color: #6d5847;
	}

	.address-actions {
		display: flex;
		justify-content: flex-end;
		gap: 24rpx;
		margin-top: 20rpx;
		padding-top: 18rpx;
		border-top: 1rpx solid #f4eee6;
	}

	.action-btn {
		font-size: 24rpx;
		color: #d1ab72;

		&.danger {
			color: #d9534f;
		}

		&.disabled {
			color: #b1a393;
		}
	}

	.footer-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
		background: rgba(247, 241, 231, 0.96);
		box-shadow: 0 -8rpx 24rpx rgba(119, 95, 66, 0.06);
	}
</style>
