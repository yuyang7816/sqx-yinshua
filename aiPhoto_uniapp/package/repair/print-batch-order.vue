<template>
	<view class="print-order-page">
		<view class="preview-card batch-preview-card">
			<scroll-view class="batch-preview-scroll" scroll-x show-scrollbar="false" enable-flex>
				<view class="batch-preview-list">
					<image v-for="item in selectedRecords" :key="item.id" class="batch-preview-img" :src="item.thumbUrl"
						mode="aspectFill" />
				</view>
			</scroll-view>
			<view class="batch-preview-info">
				<text class="preview-title">合并冲印 {{ selectedRecords.length }} 张照片</text>
				<text class="preview-desc">{{ printPromoText || '统一规格冲印，合并下单运费仅收一次' }}</text>
			</view>
		</view>

		<view class="section-card spec-entry" @click="openSpecPopup">
			<view class="spec-entry-head">
				<text class="section-title">冲印规格</text>
				<u-icon name="arrow-right" color="#d2c6b8" size="13" />
			</view>
			<view v-if="selectedPrintSku" class="spec-entry-content">
				<text class="spec-entry-value">{{ specSummaryText }}</text>
				<text v-if="selectedAddonSummary" class="spec-entry-addon">{{ selectedAddonSummary }}</text>
				<text class="spec-entry-price">¥{{ formatMoney(selectedPrintSku.displayPrice) }}/张 · 每照片{{ printForm.printQuantity }}张 · 共{{ selectedRecords.length }}张照片</text>
			</view>
			<view v-else class="spec-entry-placeholder">请选择冲印规格和增值选项</view>
		</view>

		<view class="section-card">
			<view class="print-address-head">
				<text class="section-title">收货地址</text>
				<text class="print-address-manage" @click="goAddressManage">管理地址</text>
			</view>
			<view v-if="addressLoading" class="print-address-loading">
				<u-loading-icon mode="circle" color="#d5b98d" size="20" />
				<text class="print-address-loading-text">加载地址中...</text>
			</view>
			<view v-else-if="!selectedAddress" class="print-address-empty">
				<text class="print-address-empty-text">暂无收货地址，请先添加</text>
				<u-button text="去添加地址" shape="circle" plain color="#d5b98d" size="mini"
					customStyle="margin-top: 16rpx; width: 220rpx;" @click="goAddressManage" />
			</view>
			<view v-else class="print-address-card">
				<view class="print-address-top">
					<text class="print-address-name">{{ selectedAddress.receiverName }}</text>
					<phone-text class="print-address-phone" :phone="selectedAddress.receiverPhone" />
					<text v-if="selectedAddress.isDefault === 1" class="print-address-default">默认</text>
				</view>
				<text class="print-address-detail">{{ selectedAddress.fullAddress || formatAddress(selectedAddress) }}</text>
			</view>
		</view>

		<view class="section-card">
			<text class="section-title">费用明细</text>
			<view class="print-price-panel">
				<view v-for="(line, index) in printQuoteLines" :key="`${line.itemName}-${index}`" class="print-price-line">
					<text class="print-price-line-name">{{ line.itemName }}</text>
					<text class="print-price-line-value">{{ formatQuoteLineAmount(line) }}</text>
				</view>
				<view class="print-price-row">
					<text class="print-price-label">合计</text>
					<text class="print-price-value">¥{{ printTotalAmount }}</text>
				</view>
			</view>
		</view>

		<view class="footer-bar">
			<view class="footer-price">
				<text class="footer-price-label">应付</text>
				<text class="footer-price-value">¥{{ printTotalAmount }}</text>
			</view>
			<view class="footer-actions">
				<u-button text="稍后支付" shape="circle" plain color="#d5b98d" :loading="isCreatingPrint"
					:disabled="!selectedAddress" customStyle="width: 200rpx;" @click="submitPrintOrder(false)" />
				<u-button text="提交并支付" shape="circle" color="#d5b98d" :loading="isCreatingPrint" :disabled="!selectedAddress"
					customStyle="flex: 1;" @click="submitPrintOrder(true)" />
			</view>
			<text class="footer-tip">合并冲印订单可在「我的订单 - 冲印订单」中继续支付</text>
		</view>

		<payment-popup v-model:show="payPopupShow" title="选择合并冲印支付方式" desc="支付成功后，商家将合并打包并按收货地址一次发货"
			:amount="currentPayAmount" :pay-amount="currentPayAmountValue" :wallet-balance="walletBalance"
			:loading="isPaying" @confirm="confirmPrintPay" />

		<u-popup :show="specPopupShow" mode="bottom" round="24" @close="closeSpecPopup">
			<view class="spec-popup">
				<view class="spec-popup-head">
					<image class="spec-popup-img" :src="previewImage" mode="aspectFill" />
					<view class="spec-popup-info">
						<text class="spec-popup-title">合并冲印 {{ selectedRecords.length }} 张</text>
						<text class="spec-popup-price">¥{{ draftSkuPrice }}</text>
						<text class="spec-popup-selected">已选：{{ draftSpecSummaryText }}</text>
					</view>
					<view class="spec-popup-close" @click="closeSpecPopup">
						<u-icon name="close" size="18" color="#8f7f70" />
					</view>
				</view>

				<view class="spec-group">
					<text class="spec-group-label">冲印尺寸</text>
					<view class="spec-option-list">
						<view v-for="item in selectableSizes" :key="item.id" class="spec-option-tag"
							:class="{ active: draftSpec.printSizeId === item.id }" @click="selectDraftSize(item)">
							{{ item.sizeName }}
						</view>
					</view>
				</view>

				<view class="spec-group">
					<text class="spec-group-label">相纸类型</text>
					<view v-if="draftPaperOptions.length" class="spec-option-list">
						<view v-for="item in draftPaperOptions" :key="item.id" class="spec-option-tag"
							:class="{ active: draftSpec.paperTypeId === item.id, disabled: !isPaperAvailable(item.id) }"
							@click="selectDraftPaper(item)">
							<text>{{ item.paperName }}</text>
							<text v-if="getDraftPaperPrice(item.id)"
								class="spec-option-price">¥{{ getDraftPaperPrice(item.id) }}</text>
						</view>
					</view>
					<text v-else class="spec-empty-tip">{{ draftSpec.printSizeId ? '该尺寸暂无可选相纸' : '请先选择冲印尺寸' }}</text>
				</view>

				<view v-if="printAddonOptions.length" class="spec-group">
					<text class="spec-group-label">增值选项</text>
					<view class="print-addon-list">
						<view v-for="item in printAddonOptions" :key="item.id" class="print-addon-item"
							:class="{ active: draftAddonIds.includes(item.id) }" @click="toggleDraftAddon(item.id)">
							<view class="print-addon-check">
								<view v-if="draftAddonIds.includes(item.id)" class="print-addon-check-dot"></view>
							</view>
							<view class="print-addon-content">
								<text class="print-addon-name">{{ item.addonName }}</text>
								<text class="print-addon-desc">{{ item.description || item.chargeTypeText }}</text>
							</view>
							<text class="print-addon-price">+¥{{ formatMoney(item.displayPrice) }}</text>
						</view>
					</view>
				</view>

				<view class="spec-group spec-quantity-group">
					<text class="spec-group-label">冲印数量</text>
					<u-number-box v-model="draftSpec.printQuantity" :min="1" :max="10" />
				</view>

				<u-button text="确定" shape="circle" color="#d5b98d" :disabled="!draftSpec.printSkuId"
					customStyle="margin-top: 24rpx;" @click="confirmSpecSelection" />
			</view>
		</u-popup>
	</view>
</template>

<script setup>
	import {
		computed,
		getCurrentInstance,
		ref
	} from 'vue'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import config from '@/common/config.js'
	import PaymentPopup from '@/components/payment-popup/payment-popup.vue'
	import PhoneText from '@/components/phone-text/phone-text.vue'
	import {
		requestOrderPay,
		getPayLabelMap
	} from '@/common/pay.js'
	import {
		loadWalletBalance,
		validateBalancePay,
		parsePayAmount
	} from '@/common/wallet.js'

	const {
		proxy
	} = getCurrentInstance()

	const recordIds = ref([])
	const selectedRecords = ref([])
	const previewImage = ref('/static/logo.png')
	const specPopupShow = ref(false)
	const isCreatingPrint = ref(false)
	const printOptionsLoading = ref(false)
	const printSizeOptions = ref([])
	const printPaperOptions = ref([])
	const printSkuOptions = ref([])
	const printAddonOptions = ref([])
	const selectedAddonIds = ref([])
	const draftAddonIds = ref([])
	const printPromoText = ref('')
	const printQuoteLines = ref([])
	const printQuoteTotal = ref('0.00')
	const printQuoteLoading = ref(false)
	const addressLoading = ref(false)
	const addressList = ref([])
	const selectedAddressId = ref(null)
	const createdOrder = ref(null)
	const payPopupShow = ref(false)
	const isPaying = ref(false)
	const walletBalance = ref(null)
	const printForm = ref({
		printSkuId: null,
		printSizeId: null,
		paperTypeId: null,
		printSize: '',
		printQuantity: 1
	})
	const draftSpec = ref({
		printSkuId: null,
		printSizeId: null,
		paperTypeId: null,
		printSize: '',
		printQuantity: 1
	})

	const selectedPrintSku = computed(() => printSkuOptions.value.find(item => item.id === printForm.value.printSkuId) ||
		null)
	const draftPrintSku = computed(() => printSkuOptions.value.find(item => item.id === draftSpec.value.printSkuId) ||
		null)
	const selectedSizeName = computed(() => {
		return printSizeOptions.value.find(item => item.id === printForm.value.printSizeId)?.sizeName || printForm.value
			.printSize || ''
	})
	const selectedPaperName = computed(() => {
		return printPaperOptions.value.find(item => item.id === printForm.value.paperTypeId)?.paperName || ''
	})
	const specSummaryText = computed(() => {
		if (!selectedPrintSku.value) {
			return '请选择规格'
		}
		return `${selectedSizeName.value}${selectedPaperName.value ? ` · ${selectedPaperName.value}` : ''}`
	})
	const selectedAddonSummary = computed(() => {
		if (!selectedAddonIds.value.length) {
			return ''
		}
		return printAddonOptions.value
			.filter(item => selectedAddonIds.value.includes(item.id))
			.map(item => item.addonName)
			.join(' · ')
	})
	const draftSpecSummaryText = computed(() => {
		const sizeName = printSizeOptions.value.find(item => item.id === draftSpec.value.printSizeId)?.sizeName ||
			'请选择尺寸'
		const paperName = printPaperOptions.value.find(item => item.id === draftSpec.value.paperTypeId)?.paperName ||
			'请选择相纸'
		const addonText = printAddonOptions.value
			.filter(item => draftAddonIds.value.includes(item.id))
			.map(item => item.addonName)
			.join(' · ')
		const base = `${sizeName} · ${paperName} · ${draftSpec.value.printQuantity}张`
		return addonText ? `${base} · ${addonText}` : base
	})
	const draftSkuPrice = computed(() => formatMoney(draftPrintSku.value?.displayPrice || selectedPrintSku.value
		?.displayPrice || 0))
	const selectableSizes = computed(() => printSizeOptions.value
		.filter(size => printSkuOptions.value.some(sku => sku.printSizeId === size.id)))
	const draftAvailableSkus = computed(() => {
		if (!draftSpec.value.printSizeId) {
			return []
		}
		return printSkuOptions.value.filter(item => item.printSizeId === draftSpec.value.printSizeId)
	})
	const draftPaperOptions = computed(() => {
		const paperIds = new Set(draftAvailableSkus.value.map(item => item.paperTypeId).filter(Boolean))
		return printPaperOptions.value.filter(item => paperIds.has(item.id))
	})
	const selectedAddress = computed(() => {
		if (!addressList.value.length) {
			return null
		}
		const current = addressList.value.find(item => item.id === selectedAddressId.value)
		if (current) {
			return current
		}
		return addressList.value.find(item => item.isDefault === 1) || addressList.value[0]
	})
	const printTotalAmount = computed(() => printQuoteTotal.value || '0.00')
	const currentPayAmount = computed(() => {
		if (createdOrder.value?.price) {
			return createdOrder.value.price
		}
		return `¥${printTotalAmount.value}`
	})
	const currentPayAmountValue = computed(() => {
		if (createdOrder.value?.payAmount != null) {
			return Number(createdOrder.value.payAmount || 0)
		}
		return parsePayAmount(currentPayAmount.value, printTotalAmount.value)
	})

	const resolveImageUrl = (url) => {
		if (!url) {
			return ''
		}
		if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/static/')) {
			return url
		}
		if (url.startsWith('/')) {
			return `${config.APIHOST}${url}`
		}
		return url
	}

	const getSkuLabel = (sku) => {
		if (!sku) {
			return '请选择规格'
		}
		const name = String(sku.skuName || '').trim()
		const code = String(sku.skuCode || '').trim()
		if (name && !/^sku\d*$/i.test(name) && name.toLowerCase() !== code.toLowerCase()) {
			return name
		}
		if (sku.printSize) {
			return sku.paperType ? `${sku.printSize}${sku.paperType}冲印` : `${sku.printSize}标准冲印`
		}
		return name || code || '冲印规格'
	}

	const loadRecords = async () => {
		if (!recordIds.value.length) {
			return
		}
		try {
			const list = await Promise.all(recordIds.value.map(id => proxy.$http.postJson('/app/photo/repair/recordInfo', {
				id: Number(id)
			})))
			selectedRecords.value = list.filter(res => res.code === 0 && res.data).map(res => ({
				id: res.data.id,
				title: res.data.title || res.data.serviceTitle || '修复照片',
				thumbUrl: resolveImageUrl(res.data.resultFilePath || res.data.thumbUrl || res.data.filePath) ||
					'/static/logo.png'
			}))
			if (selectedRecords.value.length) {
				previewImage.value = selectedRecords.value[0].thumbUrl
			}
		} catch (error) {
			console.error('loadRecords failed', error)
		}
	}

	const buildBatchQuoteItems = () => selectedRecords.value.map(item => ({
		repairRecordId: Number(item.id),
		printSkuId: printForm.value.printSkuId,
		printSize: printForm.value.printSize,
		printQuantity: printForm.value.printQuantity,
		addonIds: selectedAddonIds.value
	}))

	const loadPrintOptions = async () => {
		if (printOptionsLoading.value) {
			return
		}
		printOptionsLoading.value = true
		try {
			const res = await proxy.$http.get('/app/photo/print/options', {})
			if (res.code !== 0 || !res.data) {
				return
			}
			printSizeOptions.value = res.data.sizes || []
			printPaperOptions.value = res.data.papers || []
			printSkuOptions.value = res.data.skus || []
			printAddonOptions.value = res.data.addons || []
			printPromoText.value = res.data.setting?.promoText || res.data.promoText || ''
			initDefaultSelection()
			selectedAddonIds.value = printAddonOptions.value
				.filter(item => item.defaultSelected === 1)
				.map(item => item.id)
		} catch (error) {
			console.error('loadPrintOptions failed', error)
		} finally {
			printOptionsLoading.value = false
		}
	}

	const applySkuSelection = (sku) => {
		if (!sku) {
			return
		}
		printForm.value.printSkuId = sku.id
		printForm.value.printSizeId = sku.printSizeId
		printForm.value.paperTypeId = sku.paperTypeId
		printForm.value.printSize = sku.printSize || ''
	}

	const initDefaultSelection = () => {
		if (printForm.value.printSkuId) {
			return
		}
		const firstSku = printSkuOptions.value[0]
		if (firstSku) {
			applySkuSelection(firstSku)
		}
	}

	const refreshPrintQuote = async () => {
		if (!printForm.value.printSkuId || !selectedRecords.value.length) {
			return
		}
		printQuoteLoading.value = true
		try {
			const res = await proxy.$http.postJson('/app/photo/print/quoteBatch', {
				items: buildBatchQuoteItems()
			})
			if (res.code === 0 && res.data) {
				printQuoteLines.value = res.data.lines || []
				printQuoteTotal.value = formatMoney(res.data.totalAmount)
				if (res.data.promoText) {
					printPromoText.value = res.data.promoText
				}
			}
		} catch (error) {
			console.error('refreshPrintQuote failed', error)
		} finally {
			printQuoteLoading.value = false
		}
	}

	const toggleDraftAddon = (addonId) => {
		if (!addonId) {
			return
		}
		if (draftAddonIds.value.includes(addonId)) {
			draftAddonIds.value = draftAddonIds.value.filter(item => item !== addonId)
		} else {
			draftAddonIds.value = [...draftAddonIds.value, addonId]
		}
	}

	const formatMoney = (value) => {
		const amount = Number(value || 0)
		return Number.isFinite(amount) ? amount.toFixed(2) : '0.00'
	}

	const formatQuoteLineAmount = (line) => {
		if (line?.itemType === 'shipping' && Number(line.amount) === 0) {
			return '包邮'
		}
		return `¥${formatMoney(line?.amount)}`
	}

	const formatAddress = (item) => [item.province, item.city, item.district, item.detailAddress].filter(Boolean).join('')

	const loadAddressList = async () => {
		addressLoading.value = true
		try {
			const res = await proxy.$http.postJson('/app/base/user/address/list', {
				page: 1,
				limit: 100
			})
			if (res.code === 0) {
				addressList.value = res.data?.records || []
				const defaultAddress = addressList.value.find(item => item.isDefault === 1)
				const current = addressList.value.find(item => item.id === selectedAddressId.value)
				if (current) {
					selectedAddressId.value = current.id
				} else if (defaultAddress) {
					selectedAddressId.value = defaultAddress.id
				} else {
					selectedAddressId.value = addressList.value[0]?.id || null
				}
			}
		} catch (error) {
			console.error('loadAddressList failed', error)
			addressList.value = []
			selectedAddressId.value = null
		} finally {
			addressLoading.value = false
		}
	}

	const loadWalletBalanceInfo = async () => {
		walletBalance.value = await loadWalletBalance(proxy.$http)
	}

	const goAddressManage = (event) => {
		event?.stopPropagation?.()
		uni.navigateTo({
			url: '/package/user/address?from=print-batch'
		})
	}

	const applyDraftSkuSelection = (sku) => {
		if (!sku) {
			draftSpec.value.printSkuId = null
			return
		}
		draftSpec.value.printSkuId = sku.id
		draftSpec.value.printSizeId = sku.printSizeId
		draftSpec.value.paperTypeId = sku.paperTypeId
		draftSpec.value.printSize = sku.printSize || ''
	}

	const isPaperAvailable = (paperId) => draftAvailableSkus.value.some(item => item.paperTypeId === paperId)

	const getDraftPaperPrice = (paperId) => {
		const sku = draftAvailableSkus.value.find(item => item.paperTypeId === paperId)
		return sku ? formatMoney(sku.displayPrice) : ''
	}

	const openSpecPopup = () => {
		draftSpec.value = {
			printSkuId: printForm.value.printSkuId,
			printSizeId: printForm.value.printSizeId,
			paperTypeId: printForm.value.paperTypeId,
			printSize: printForm.value.printSize,
			printQuantity: printForm.value.printQuantity
		}
		draftAddonIds.value = [...selectedAddonIds.value]
		specPopupShow.value = true
	}

	const closeSpecPopup = () => {
		specPopupShow.value = false
	}

	const selectDraftSize = (item) => {
		if (!item?.id) {
			return
		}
		draftSpec.value.printSizeId = item.id
		draftSpec.value.printSize = item.sizeName
		draftSpec.value.paperTypeId = null
		draftSpec.value.printSkuId = null
		const firstPaper = draftPaperOptions.value[0]
		if (firstPaper) {
			const sku = draftAvailableSkus.value.find(skuItem => skuItem.paperTypeId === firstPaper.id)
			applyDraftSkuSelection(sku)
		}
	}

	const selectDraftPaper = (item) => {
		if (!item?.id || !isPaperAvailable(item.id)) {
			return
		}
		const sku = draftAvailableSkus.value.find(skuItem => skuItem.paperTypeId === item.id)
		if (!sku) {
			uni.showToast({
				title: '该组合暂不可选',
				icon: 'none'
			})
			return
		}
		applyDraftSkuSelection(sku)
	}

	const confirmSpecSelection = async () => {
		if (!draftSpec.value.printSkuId) {
			uni.showToast({
				title: '请选择完整规格',
				icon: 'none'
			})
			return
		}
		printForm.value = {
			printSkuId: draftSpec.value.printSkuId,
			printSizeId: draftSpec.value.printSizeId,
			paperTypeId: draftSpec.value.paperTypeId,
			printSize: draftSpec.value.printSize,
			printQuantity: draftSpec.value.printQuantity
		}
		selectedAddonIds.value = [...draftAddonIds.value]
		closeSpecPopup()
		await refreshPrintQuote()
	}

	const buildPrintOrderPayload = (address) => ({
		items: buildBatchQuoteItems(),
		receiverName: address.receiverName,
		receiverPhone: address.receiverPhone,
		province: address.province,
		city: address.city,
		district: address.district,
		detailAddress: address.detailAddress
	})

	const createPrintOrder = async () => {
		const address = selectedAddress.value
		if (!address) {
			uni.showToast({
				title: '请先添加收货地址',
				icon: 'none'
			})
			return null
		}
		if (createdOrder.value?.id) {
			return createdOrder.value
		}
		const printRes = await proxy.$http.postJson('/app/photo/print/createBatchOrder', buildPrintOrderPayload(address))
		if (printRes.code !== 0 || !printRes.data?.id) {
			throw new Error(printRes.msg || '创建冲印订单失败')
		}
		createdOrder.value = {
			id: printRes.data.id,
			payAmount: printRes.data.payAmount,
			price: printRes.data.price || (printRes.data.payAmount ? `¥${printRes.data.payAmount}` :
				`¥${printTotalAmount.value}`)
		}
		return createdOrder.value
	}

	const submitPrintOrder = async (payNow = true) => {
		if (!printForm.value.printSkuId) {
			uni.showToast({
				title: '请选择冲印尺寸和相纸类型',
				icon: 'none'
			})
			return
		}
		if (isCreatingPrint.value) {
			return
		}
		isCreatingPrint.value = true
		try {
			const order = await createPrintOrder()
			if (!order?.id) {
				return
			}
			if (payNow) {
				await loadWalletBalanceInfo()
				payPopupShow.value = true
				return
			}
			uni.showToast({
				title: '订单已创建，可稍后支付',
				icon: 'none'
			})
			setTimeout(() => {
				uni.navigateTo({
					url: `/package/user/order?tab=print&orderId=${order.id}`
				})
			}, 500)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '创建冲印订单失败',
				icon: 'none'
			})
		} finally {
			isCreatingPrint.value = false
		}
	}

	const confirmPrintPay = async (payType) => {
		if (isPaying.value || !createdOrder.value?.id) {
			return
		}
		if (payType === 'balance') {
			const message = validateBalancePay(walletBalance.value, currentPayAmountValue.value)
			if (message) {
				uni.showToast({
					title: message,
					icon: 'none'
				})
				return
			}
		}
		isPaying.value = true
		try {
			const payRes = await requestOrderPay(proxy.$http, {
				orderId: createdOrder.value.id,
				payChannel: payType
			})
			if (payRes?.redirected) {
				return
			}
			payPopupShow.value = false
			const payLabelMap = getPayLabelMap()
			uni.showToast({
				title: `${payLabelMap[payType] || '支付'}成功`,
				icon: 'none'
			})
			setTimeout(() => {
				uni.redirectTo({
					url: `/package/user/order-detail?id=${createdOrder.value.id}`
				})
			}, 500)
		} catch (error) {
			uni.showToast({
				title: error?.msg || error?.message || '支付失败',
				icon: 'none'
			})
		} finally {
			isPaying.value = false
		}
	}

	const requireLogin = () => {
		const token = uni.getStorageSync('token')
		if (token) {
			return true
		}
		uni.navigateTo({
			url: `/package/auth/login?redirect=${encodeURIComponent(`/package/repair/print-batch-order?recordIds=${recordIds.value.join(',')}`)}`
		})
		return false
	}

	onLoad(async (option) => {
		recordIds.value = String(option.recordIds || '')
			.split(',')
			.map(item => item.trim())
			.filter(Boolean)
		if (recordIds.value.length < 2) {
			uni.showToast({
				title: '请至少选择2张照片',
				icon: 'none'
			})
			setTimeout(() => uni.navigateBack(), 800)
			return
		}
		if (!requireLogin()) {
			return
		}
		await Promise.all([loadRecords(), loadPrintOptions(), loadAddressList(), loadWalletBalanceInfo()])
		await refreshPrintQuote()
	})

	onShow(async () => {
		if (!recordIds.value.length || !requireLogin()) {
			return
		}
		await Promise.all([loadAddressList(), loadWalletBalanceInfo()])
	})
</script>

<style lang="scss" scoped>
	// === 主题色系统（AI相册修复 · 轻量胶片感）===
	$primary: #d5b98d;
	$primary-light: #e8d9c0;
	$primary-soft: rgba(213, 185, 141, 0.08);
	$primary-active: rgba(213, 185, 141, 0.15);
	$bg: #faf9f7;
	$surface: #ffffff;
	$border: #ece8e0;
	$border-light: #f0ede8;
	$text-main: #2c2520;
	$text-sub: #9a9189;
	$text-hint: #c4bdb5;
	$accent: #b8a07a;

	:deep(.uni-input-input) {
		color: #333 !important;
	}

	:deep(.uicon-plus),
	:deep(.uicon-minus) {
		color: #333 !important;
	}

	.print-order-page {
		min-height: 100vh;
		padding: 16rpx 20rpx calc(260rpx + env(safe-area-inset-bottom));
		background: $bg;
		box-sizing: border-box;
	}

	// === 预览区域：照片为核心，弱化容器感 ===
	.preview-card {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 20rpx;
		margin-bottom: 12rpx;
		background: $surface;
		border-radius: 16rpx;
	}

	.preview-img {
		width: 140rpx;
		height: 140rpx;
		border-radius: 12rpx;
		flex-shrink: 0;
		background: #f0ede8;
	}

	.preview-info {
		flex: 1;
		min-width: 0;
	}

	.preview-title {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: $text-main;
		line-height: 1.4;
	}

	.preview-desc {
		display: block;
		margin-top: 8rpx;
		font-size: 22rpx;
		line-height: 1.5;
		color: $text-sub;
	}

	.batch-preview-card {
		flex-direction: column;
		align-items: stretch;
		gap: 0;
	}

	.batch-preview-scroll {
		width: 100%;
		white-space: nowrap;
	}

	.batch-preview-list {
		display: inline-flex;
		flex-direction: row;
		flex-wrap: nowrap;
		gap: 12rpx;
		padding: 4rpx 0 8rpx;
	}

	.batch-preview-img {
		width: 120rpx;
		height: 120rpx;
		border-radius: 12rpx;
		flex-shrink: 0;
		background: #f0ede8;
	}

	.batch-preview-info {
		width: 100%;
		padding-top: 4rpx;
	}

	.batch-preview-info .preview-title,
	.batch-preview-info .preview-desc {
		width: 100%;
		word-break: break-all;
	}

	// === 通用卡片：极细边框，无阴影 ===
	.section-card {
		padding: 20rpx;
		margin-bottom: 12rpx;
		background: $surface;
		border-radius: 16rpx;
	}

	.section-title {
		display: block;
		font-size: 26rpx;
		font-weight: 600;
		color: $text-main;
		letter-spacing: 0.5rpx;
	}

	.section-card>.section-title {
		margin-bottom: 12rpx;
	}

	// === 规格入口：列表感，点击区域清晰 ===
	.spec-entry {
		position: relative;
	}

	.spec-entry-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 10rpx;
	}

	.spec-entry-arrow {
		font-size: 22rpx;
		color: $text-hint;
	}

	.spec-entry-value {
		display: block;
		font-size: 26rpx;
		font-weight: 500;
		color: $text-main;
	}

	.spec-entry-addon {
		display: block;
		margin-top: 6rpx;
		font-size: 22rpx;
		color: $text-sub;
	}

	.spec-entry-price {
		display: block;
		margin-top: 6rpx;
		font-size: 22rpx;
		color: $accent;
	}

	.spec-entry-placeholder {
		font-size: 24rpx;
		color: $text-hint;
	}

	// === 地址区域：更紧凑 ===
	.print-address-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 10rpx;
	}

	.print-address-manage {
		font-size: 22rpx;
		color: $accent;
	}

	.print-address-loading,
	.print-address-empty {
		padding: 32rpx 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.print-address-loading {
		flex-direction: row;
		gap: 10rpx;
	}

	.print-address-loading-text,
	.print-address-empty-text {
		font-size: 22rpx;
		color: $text-sub;
	}

	.print-address-card {
		padding: 16rpx;
		border-radius: 12rpx;
		background: $primary-soft;
		border: 1rpx solid rgba(213, 185, 141, 0.18);
	}

	.print-address-top {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 10rpx;
	}

	.print-address-name,
	:deep(.print-address-phone) {
		font-size: 26rpx;
		font-weight: 600;
		color: $text-main;
	}

	.print-address-default {
		padding: 2rpx 10rpx;
		border-radius: 6rpx;
		background: rgba(213, 185, 141, 0.2);
		font-size: 18rpx;
		color: $accent;
	}

	.print-address-detail {
		display: block;
		margin-top: 8rpx;
		font-size: 22rpx;
		line-height: 1.5;
		color: $text-sub;
	}

	// === 费用明细：表格感，细线分隔 ===
	.print-price-panel {
		padding-top: 4rpx;
	}

	.print-price-line,
	.print-price-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.print-price-line {
		padding: 8rpx 0;
		font-size: 22rpx;
		color: $text-sub;
	}

	.print-price-row {
		margin-top: 8rpx;
		padding-top: 12rpx;
		border-top: 1rpx solid $border;
	}

	.print-price-label {
		font-size: 26rpx;
		font-weight: 600;
		color: $text-main;
	}

	.print-price-value {
		font-size: 30rpx;
		font-weight: 700;
		color: $accent;
	}

	// === 底部栏：更薄，更轻 ===
	.footer-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
		background: $surface;
		border-top: 1rpx solid $border-light;
	}

	.footer-price {
		display: flex;
		align-items: baseline;
		gap: 8rpx;
		margin-bottom: 12rpx;
	}

	.footer-price-label {
		font-size: 22rpx;
		color: $text-sub;
	}

	.footer-price-value {
		font-size: 32rpx;
		font-weight: 700;
		color: $accent;
	}

	.footer-actions {
		display: flex;
		gap: 12rpx;
	}

	.footer-tip {
		display: block;
		margin-top: 10rpx;
		font-size: 20rpx;
		color: $text-hint;
		text-align: center;
	}

	// === 规格弹窗：同样轻量化 ===
	.spec-popup {
		padding: 24rpx 24rpx calc(24rpx + env(safe-area-inset-bottom));
		// background: $surface;
		max-height: 78vh;
		overflow-y: auto;
	}

	.spec-popup-head {
		display: flex;
		gap: 16rpx;
		align-items: flex-start;
		margin-bottom: 24rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid $border-light;
	}

	.spec-popup-img {
		width: 120rpx;
		height: 120rpx;
		border-radius: 12rpx;
		flex-shrink: 0;
		background: #f0ede8;
	}

	.spec-popup-info {
		flex: 1;
		min-width: 0;
		padding-top: 4rpx;
	}

	.spec-popup-title {
		display: block;
		font-size: 26rpx;
		font-weight: 600;
		color: $text-main;
		line-height: 1.4;
	}

	.spec-popup-price {
		display: block;
		margin-top: 8rpx;
		font-size: 32rpx;
		font-weight: 700;
		color: $accent;
	}

	.spec-popup-selected {
		display: block;
		margin-top: 8rpx;
		font-size: 20rpx;
		line-height: 1.5;
		color: $text-sub;
	}

	.spec-popup-close {
		width: 40rpx;
		height: 40rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	// === 规格选项组 ===
	.spec-group {
		margin-bottom: 24rpx;
	}

	.spec-group-label {
		display: block;
		margin-bottom: 12rpx;
		font-size: 24rpx;
		font-weight: 500;
		color: $text-sub;
	}

	.spec-option-list {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
	}

	.spec-option-tag {
		min-width: 120rpx;
		padding: 12rpx 20rpx;
		border-radius: 10rpx;
		background: #f5f3f0;
		border: 1rpx solid transparent;
		font-size: 22rpx;
		color: $text-main;
		text-align: center;
		box-sizing: border-box;

		&.active {
			background: $primary-active;
			border-color: rgba(213, 185, 141, 0.5);
			color: $accent;
			font-weight: 600;
		}

		&.disabled {
			opacity: 0.35;
		}
	}

	.spec-option-price {
		display: block;
		margin-top: 2rpx;
		font-size: 18rpx;
		color: $accent;
	}

	.spec-empty-tip {
		font-size: 22rpx;
		color: $text-hint;
	}

	.spec-quantity-group {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 8rpx;

		.spec-group-label {
			margin-bottom: 0;
		}
	}

	// === 增值选项：更扁平 ===
	.print-addon-list {
		display: flex;
		flex-direction: column;
		gap: 10rpx;
	}

	.print-addon-item {
		display: flex;
		align-items: center;
		gap: 14rpx;
		padding: 16rpx;
		border-radius: 12rpx;
		background: #f5f3f0;
		border: 1rpx solid transparent;

		&.active {
			background: $primary-soft;
			border-color: rgba(213, 185, 141, 0.25);
		}
	}

	.print-addon-check {
		width: 28rpx;
		height: 28rpx;
		border-radius: 50%;
		border: 2rpx solid $text-hint;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.print-addon-item.active .print-addon-check {
		border-color: $primary;
	}

	.print-addon-check-dot {
		width: 14rpx;
		height: 14rpx;
		border-radius: 50%;
		background: $primary;
	}

	.print-addon-content {
		flex: 1;
		min-width: 0;
	}

	.print-addon-name {
		display: block;
		font-size: 24rpx;
		font-weight: 500;
		color: $text-main;
	}

	.print-addon-desc {
		display: block;
		margin-top: 4rpx;
		font-size: 20rpx;
		color: $text-sub;
	}

	.print-addon-price {
		font-size: 22rpx;
		font-weight: 500;
		color: $accent;
	}
</style>