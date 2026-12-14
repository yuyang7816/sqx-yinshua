<script setup>
	import {
		onLaunch,
		onShow,
		onHide
	} from '@dcloudio/uni-app';
	import {
		resolveInviteCode
	} from '@/common/invite.js'
	import {
		syncWalletConfig
	} from '@/common/wallet.js'
	import {
		refreshNotifyBadge,
		requestNotifySubscribe
	} from '@/common/notify.js'
	import {
		getCurrentInstance
	} from 'vue'

	const {
		proxy
	} = getCurrentInstance()

	onLaunch(async (options = {}) => {
		resolveInviteCode(options.query || {})
		await syncWalletConfig(proxy.$http)
	});
	onShow(async () => {
		await refreshNotifyBadge(proxy.$http)
		await requestNotifySubscribe(proxy.$http)
	});
	onHide(() => {
		console.log('onHide')
	});
</script>

<style lang="scss">
	/*每个页面公共css */
	//uview-plus公共样式
	@import "@/uni_modules/uview-plus/index.scss";
	//自定义公共样式
	@import "@/static/css/main.css";

	page {
		background-color: #f7f1e7;
		color: #5f4b3e;
		font-family: "PingFang SC", "Hiragino Sans GB", sans-serif;
		--up-card-bg-color: #ffffff;
		--up-bg-color: #fbf7f1;
		--up-border-color: #eadfcf;
	}


	:deep(.u-popup__content) {
		background-color: #FFFFFF !important;
	}

	:deep(.u-input__content__field-wrapper__field) {
		color: #333333 !important;
	}

	:deep(.u-input),
	:deep(.u-textarea) {
		background-color: #fbf7f1 !important;
		border-color: #eadfcf !important;
	}

	:deep(.u-textarea__field),
	:deep(.u-input__content__field-wrapper__field),
	:deep(.u-input__content__field-wrapper__field input),
	:deep(.u-input__content__field-wrapper__field textarea) {
		color: #5b4739 !important;
	}

	:deep(.u-textarea__field::placeholder),
	:deep(.u-input__content__field-wrapper__field::placeholder),
	:deep(.u-input__content__field-wrapper__field input::placeholder),
	:deep(.u-input__content__field-wrapper__field textarea::placeholder) {
		color: #b2a392 !important;
	}

	:deep(.u-textarea__count) {
		color: #a79786 !important;
	}
</style>
