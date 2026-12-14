<template>
	<view class="address-edit-page">
		<view class="form-card">
			<view class="form-item">
				<text class="form-label">收货人</text>
				<u-input v-model="form.receiverName" placeholder="请输入收货人姓名" border="surround" />
			</view>
			<view class="form-item">
				<text class="form-label">联系电话</text>
				<u-input v-model="form.receiverPhone" placeholder="请输入手机号" type="number" maxlength="11" border="surround" />
			</view>
			<view class="form-item">
				<text class="form-label">所在地区</text>
				<view class="region-trigger" @click="chooseLocation">
					<view class="region-content">
						<text class="region-value" :class="{ placeholder: !regionText }">{{ regionText || '点击选择所在地区' }}</text>
						<text v-if="locationName" class="region-name">{{ locationName }}</text>
					</view>
					<text class="region-arrow">></text>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">详细地址 / 门牌号</text>
				<u-textarea v-model="form.detailAddress" :placeholder="detailPlaceholder" maxlength="120" count />
			</view>
			<view class="form-item switch-item">
				<text class="form-label">设为默认地址</text>
				<u-switch v-model="isDefault" activeColor="#d3ab72" size="24" />
			</view>
		</view>

		<view class="footer-bar">
			<u-button text="保存地址" shape="circle" color="#d5b98d" :loading="saving" @click="saveAddress" />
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
		onLoad
	} from '@dcloudio/uni-app'

	const {
		proxy
	} = getCurrentInstance()

	const addressId = ref('')
	const saving = ref(false)
	const locationName = ref('')
	const isDefault = ref(false)
	const form = ref({
		receiverName: '',
		receiverPhone: '',
		province: '',
		city: '',
		district: '',
		detailAddress: ''
	})

	const regionText = computed(() => [form.value.province, form.value.city, form.value.district].filter(Boolean).join(' '))
	const detailPlaceholder = computed(() => locationName.value ?
		`已选地点：${locationName.value}，请补充门牌号等详细信息` : '街道、门牌号等详细地址')

	const parseRegionFromAddress = address => {
		const normalized = (address || '').replace(/\s+/g, '')
		if (!normalized) {
			return {
				province: '',
				city: '',
				district: '',
				detail: ''
			}
		}

		const directCityMatch = normalized.match(/^(北京市|上海市|天津市|重庆市)/)
		if (directCityMatch) {
			const province = directCityMatch[1]
			const rest = normalized.slice(province.length)
			const districtMatch = rest.match(/^(.*?(区|县|市))/)
			return {
				province,
				city: province,
				district: districtMatch ? districtMatch[1] : '',
				detail: districtMatch ? rest.slice(districtMatch[1].length) : rest
			}
		}

		const provinceMatch = normalized.match(/^(.*?(省|自治区|特别行政区|行政区))/)
		const province = provinceMatch ? provinceMatch[1] : ''
		const provinceRest = province ? normalized.slice(province.length) : normalized
		const cityMatch = provinceRest.match(/^(.*?(市|自治州|地区|盟))/)
		const city = cityMatch ? cityMatch[1] : ''
		const cityRest = city ? provinceRest.slice(city.length) : provinceRest
		const districtMatch = cityRest.match(/^(.*?(区|县|旗|市))/)
		const district = districtMatch ? districtMatch[1] : ''
		const detail = district ? cityRest.slice(district.length) : cityRest

		return {
			province,
			city,
			district,
			detail
		}
	}

	const chooseLocation = () => {
		uni.chooseLocation({
			success: res => {
				const parsed = parseRegionFromAddress(res.address || '')
				form.value.province = parsed.province
				form.value.city = parsed.city
				form.value.district = parsed.district
				locationName.value = res.name || ''
				if (!form.value.detailAddress) {
					const locationDetail = [res.name, parsed.detail || res.address].filter(Boolean).join(' ')
					form.value.detailAddress = locationDetail.trim()
				}
			},
			fail: error => {
				if (error?.errMsg?.includes('cancel')) {
					return
				}
				uni.showToast({
					title: '选择地区失败，请重试',
					icon: 'none'
				})
			}
		})
	}

	const loadAddress = async id => {
		try {
			const res = await proxy.$http.postJson('/app/base/user/address/list', {
				page: 1,
				limit: 100
			})
			if (res.code !== 0) {
				return
			}
			const target = (res.data?.records || []).find(item => `${item.id}` === `${id}`)
			if (!target) {
				return
			}
			form.value = {
				receiverName: target.receiverName || '',
				receiverPhone: target.receiverPhone || '',
				province: target.province || '',
				city: target.city || '',
				district: target.district || '',
				detailAddress: target.detailAddress || ''
			}
			isDefault.value = target.isDefault === 1
		} catch (error) {
			console.error('loadAddress failed', error)
		}
	}

	const saveAddress = async () => {
		const data = form.value
		if (!data.receiverName.trim() || !data.receiverPhone.trim() || !data.province.trim() || !data.city.trim() ||
			!data.district.trim() || !data.detailAddress.trim()) {
			uni.showToast({
				title: '请完整填写收货信息',
				icon: 'none'
			})
			return
		}
		if (!/^1\d{10}$/.test(data.receiverPhone.trim())) {
			uni.showToast({
				title: '请输入正确的手机号',
				icon: 'none'
			})
			return
		}
		if (saving.value) {
			return
		}
		saving.value = true
		try {
			const payload = {
				receiverName: data.receiverName.trim(),
				receiverPhone: data.receiverPhone.trim(),
				province: data.province.trim(),
				city: data.city.trim(),
				district: data.district.trim(),
				detailAddress: data.detailAddress.trim(),
				isDefault: isDefault.value ? 1 : 0
			}
			if (addressId.value) {
				payload.id = Number(addressId.value)
			}
			const res = await proxy.$http.postJson('/app/base/user/address/save', payload)
			if (res.code !== 0) {
				throw new Error(res.msg || '保存失败')
			}
			uni.showToast({
				title: '保存成功',
				icon: 'none'
			})
			setTimeout(() => {
				uni.navigateBack()
			}, 300)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '保存失败',
				icon: 'none'
			})
		} finally {
			saving.value = false
		}
	}

	onLoad(option => {
		if (!uni.getStorageSync('token')) {
			uni.navigateTo({
				url: '/package/auth/login?redirect=%2Fpackage%2Fuser%2Faddress'
			})
			return
		}
		addressId.value = option.id || ''
		if (addressId.value) {
			uni.setNavigationBarTitle({
				title: '编辑地址'
			})
			loadAddress(addressId.value)
		}
	})
</script>

<style lang="scss" scoped>
	.address-edit-page {
		min-height: 100vh;
		padding: 24rpx 24rpx calc(140rpx + env(safe-area-inset-bottom));
		background: #f7f1e7;
		box-sizing: border-box;
	}

	.form-card {
		padding: 8rpx 24rpx 24rpx;
		border-radius: 24rpx;
		background: #ffffff;
		box-shadow: 0 12rpx 28rpx rgba(119, 95, 66, 0.06);
	}

	.form-item {
		margin-top: 24rpx;
	}

	.switch-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding-top: 8rpx;
	}

	.form-label {
		display: block;
		margin-bottom: 12rpx;
		font-size: 24rpx;
		font-weight: 600;
		color: #5e4a3c;
	}

	.region-trigger {
		min-height: 72rpx;
		padding: 14rpx 16rpx;
		border-radius: 12rpx;
		background: #f8f8f8;
		border: 1rpx solid rgba(115, 84, 53, 0.08);
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.region-content {
		flex: 1;
		min-width: 0;
	}

	.region-value,
	.region-name {
		display: block;
	}

	.region-value {
		font-size: 24rpx;
		line-height: 1.5;
		color: #36281f;

		&.placeholder {
			color: #b1a393;
		}
	}

	.region-name {
		margin-top: 4rpx;
		font-size: 22rpx;
		line-height: 1.4;
		color: #8f7f70;
	}

	.region-arrow {
		font-size: 22rpx;
		color: #8f7f70;
	}

	.footer-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
		background: rgba(247, 241, 231, 0.96);
	}
</style>
