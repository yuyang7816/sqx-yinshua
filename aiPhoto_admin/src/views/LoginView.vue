<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DataAnalysis, Lock, Picture, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import {
	BRAND_ADMIN_TITLE,
	BRAND_COMPANY,
	BRAND_LOGO_TEXT,
	BRAND_NAME,
} from '@/constants/brand'
import { validateForm } from '@/utils/form'
import { getCaptchaUrl, getUUID } from '@/utils/tool'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const loading = ref(false)
const captchaUrl = ref('')
const DEFAULT_VIEWPORT =
	'width=1600, minimum-scale=0.1, maximum-scale=10, user-scalable=yes, viewport-fit=cover'
const LOGIN_VIEWPORT =
	'width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no, viewport-fit=cover'

const highlights = [
	{ icon: DataAnalysis, text: '数据看板，实时掌握业务动态' },
	{ icon: Picture, text: '修复与冲印订单统一管理' },
	{ icon: Lock, text: '财务审核与权限安全可控' },
]

const form = reactive({
	username: '',
	password: '',
	captcha: '',
	uuid: '',
})

const rules = {
	username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
	password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
	captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}

function getRedirectTarget() {
	const redirect = Array.isArray(route.query.redirect)
		? route.query.redirect[0]
		: route.query.redirect
	if (!redirect || typeof redirect !== 'string' || redirect.startsWith('/login')) {
		return '/dashboard'
	}
	return redirect
}

function refreshCaptcha() {
	form.uuid = getUUID()
	captchaUrl.value = getCaptchaUrl(form.uuid)
}

function setViewport(content) {
	if (typeof document === 'undefined') return
	const viewport = document.querySelector('meta[name="viewport"]')
	viewport?.setAttribute('content', content)
}

async function blurActiveField() {
	if (typeof document === 'undefined') return
	const activeElement = document.activeElement
	if (activeElement instanceof HTMLElement) {
		activeElement.blur()
	}
	await nextTick()
}

async function handleLogin() {
	if (loading.value) {
		return
	}
	const valid = await validateForm(formRef)
	if (!valid) {
		return
	}
	loading.value = true
	try {
		await authStore.login(form)
		await blurActiveField()
		ElMessage.success('登录成功')
		window.location.replace(router.resolve(getRedirectTarget()).href)
	} catch (error) {
		ElMessage.error(error.msg || error.message || '登录失败')
		refreshCaptcha()
		form.captcha = ''
	} finally {
		loading.value = false
	}
}

onMounted(() => {
	setViewport(LOGIN_VIEWPORT)
	refreshCaptcha()
})

onBeforeUnmount(() => {
	setViewport(DEFAULT_VIEWPORT)
})
</script>

<template>
	<div class="login-page">
		<div class="login-page__backdrop" aria-hidden="true">
			<span class="login-page__orb login-page__orb--a" />
			<span class="login-page__orb login-page__orb--b" />
			<span class="login-page__orb login-page__orb--c" />
		</div>

		<div class="login-page__layout">
			<section class="login-page__brand">
				<div class="login-page__brand-main">
					<div class="login-page__logo">{{ BRAND_LOGO_TEXT }}</div>
					<p class="login-page__eyebrow">{{ BRAND_NAME }}</p>
					<h1 class="login-page__title">{{ BRAND_ADMIN_TITLE }}</h1>
					<p class="login-page__desc">统一管理修复业务、订单流转与运营数据，让后台操作更高效。</p>

					<ul class="login-page__highlights">
						<li v-for="item in highlights" :key="item.text">
							<span class="login-page__highlight-icon">
								<el-icon><component :is="item.icon" /></el-icon>
							</span>
							<span>{{ item.text }}</span>
						</li>
					</ul>
				</div>

				<p class="login-page__company">{{ BRAND_COMPANY }}</p>
			</section>

			<section class="login-page__panel">
				<div class="login-page__card">
					<header class="login-page__card-head">
						<h2>欢迎登录</h2>
						<p>请输入账号信息以进入管理后台</p>
					</header>

					<el-form
						ref="formRef"
						:model="form"
						:rules="rules"
						label-position="top"
						class="login-page__form"
						@submit.prevent
					>
						<el-form-item label="账号" prop="username">
							<el-input v-model="form.username" placeholder="请输入账号" clearable size="large">
								<template #prefix>
									<el-icon><User /></el-icon>
								</template>
							</el-input>
						</el-form-item>

						<el-form-item label="密码" prop="password">
							<el-input
								v-model="form.password"
								type="password"
								show-password
								placeholder="请输入密码"
								size="large"
							>
								<template #prefix>
									<el-icon><Lock /></el-icon>
								</template>
							</el-input>
						</el-form-item>

						<el-form-item label="验证码" prop="captcha">
							<div class="login-page__captcha">
								<el-input
									v-model="form.captcha"
									placeholder="请输入验证码"
									clearable
									size="large"
									@keyup.enter="handleLogin"
								>
									<template #prefix>
										<el-icon><Picture /></el-icon>
									</template>
								</el-input>
								<button
									type="button"
									class="login-page__captcha-btn"
									title="点击刷新验证码"
									@click="refreshCaptcha"
								>
									<img :src="captchaUrl" alt="验证码" />
								</button>
							</div>
						</el-form-item>

						<el-button
							native-type="button"
							type="primary"
							size="large"
							:loading="loading"
							class="login-page__submit"
							@click="handleLogin"
						>
							进入系统
						</el-button>
					</el-form>
				</div>
			</section>
		</div>
	</div>
</template>

<style scoped lang="scss">
.login-page {
	position: relative;
	min-height: 100vh;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: clamp(16px, 3vw, 40px);
	overflow: hidden;
	background:
		radial-gradient(circle at top left, var(--login-glow-a), transparent 28%),
		radial-gradient(circle at bottom right, var(--login-glow-b), transparent 32%),
		var(--login-gradient);
}

.login-page__backdrop {
	position: absolute;
	inset: 0;
	pointer-events: none;
	overflow: hidden;
}

.login-page__orb {
	position: absolute;
	border-radius: 50%;
	filter: blur(60px);
	opacity: 0.55;
}

.login-page__orb--a {
	top: -80px;
	left: -60px;
	width: 280px;
	height: 280px;
	background: rgba(216, 182, 132, 0.28);
}

.login-page__orb--b {
	right: 8%;
	bottom: -120px;
	width: 360px;
	height: 360px;
	background: rgba(198, 157, 96, 0.22);
}

.login-page__orb--c {
	top: 18%;
	right: 28%;
	width: 180px;
	height: 180px;
	background: rgba(255, 255, 255, 0.42);
}

.login-page__layout {
	position: relative;
	z-index: 1;
	display: grid;
	grid-template-columns: minmax(0, 1.05fr) minmax(360px, 420px);
	align-items: stretch;
	width: min(1080px, 100%);
	min-height: min(640px, calc(100vh - 48px));
	border-radius: 32px;
	overflow: hidden;
	border: 1px solid var(--card-border);
	background: rgba(255, 255, 255, 0.72);
	box-shadow: 0 24px 64px rgba(119, 95, 66, 0.1);
	backdrop-filter: blur(18px);
}

.login-page__brand {
	display: flex;
	flex-direction: column;
	justify-content: space-between;
	padding: clamp(28px, 4vw, 48px);
	background:
		linear-gradient(155deg, rgba(255, 253, 249, 0.96) 0%, rgba(247, 241, 231, 0.92) 100%);
	border-right: 1px solid var(--line);
}

.login-page__brand-main {
	display: flex;
	flex-direction: column;
	gap: 14px;
}

.login-page__logo {
	display: grid;
	place-items: center;
	width: 72px;
	height: 72px;
	border-radius: 22px;
	background: var(--logo-gradient);
	color: #fff;
	font-size: 34px;
	font-weight: 700;
	box-shadow: 0 12px 28px rgba(168, 133, 82, 0.28);
}

.login-page__eyebrow {
	margin: 0;
	font-size: 13px;
	font-weight: 600;
	letter-spacing: 0.12em;
	text-transform: uppercase;
	color: var(--brand-dark);
}

.login-page__title {
	margin: 0;
	font-size: clamp(1.75rem, 2.6vw, 2.35rem);
	line-height: 1.15;
	color: var(--ink);
}

.login-page__desc {
	margin: 0;
	max-width: 34em;
	font-size: 15px;
	line-height: 1.7;
	color: var(--muted);
}

.login-page__highlights {
	display: flex;
	flex-direction: column;
	gap: 12px;
	margin: 18px 0 0;
	padding: 0;
	list-style: none;
}

.login-page__highlights li {
	display: flex;
	align-items: center;
	gap: 12px;
	padding: 12px 14px;
	border-radius: 16px;
	border: 1px solid rgba(234, 223, 207, 0.9);
	background: rgba(255, 255, 255, 0.72);
	color: var(--ink);
	font-size: 14px;
}

.login-page__highlight-icon {
	display: grid;
	place-items: center;
	width: 34px;
	height: 34px;
	border-radius: 10px;
	background: rgba(211, 171, 114, 0.14);
	color: var(--brand-dark);
	flex-shrink: 0;
}

.login-page__company {
	margin: 24px 0 0;
	font-size: 12px;
	color: var(--muted);
}

.login-page__panel {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: clamp(24px, 4vw, 40px);
	background: rgba(255, 255, 255, 0.88);
}

.login-page__card {
	width: 100%;
	max-width: 360px;
}

.login-page__card-head h2 {
	margin: 0 0 8px;
	font-size: 28px;
	line-height: 1.2;
	color: var(--ink);
}

.login-page__card-head p {
	margin: 0 0 28px;
	font-size: 14px;
	color: var(--muted);
}

.login-page__form :deep(.el-form-item__label) {
	padding-bottom: 8px;
	font-weight: 600;
	color: var(--ink);
}

.login-page__form :deep(.el-input__wrapper) {
	border-radius: 14px;
	box-shadow: 0 0 0 1px var(--input-border) inset;
	background: var(--input-bg);
}

.login-page__form :deep(.el-input__wrapper.is-focus) {
	box-shadow: 0 0 0 1px var(--brand) inset;
}

.login-page__form :deep(.el-input__prefix) {
	color: var(--muted);
}

.login-page__captcha {
	display: grid;
	grid-template-columns: minmax(0, 1fr) 118px;
	gap: 12px;
	width: 100%;
}

.login-page__captcha-btn {
	padding: 0;
	border: 1px solid var(--input-border);
	border-radius: 14px;
	overflow: hidden;
	background: #fff;
	cursor: pointer;
	transition: border-color 0.2s ease, transform 0.2s ease;
}

.login-page__captcha-btn:hover {
	border-color: var(--brand);
	transform: translateY(-1px);
}

.login-page__captcha-btn img {
	display: block;
	width: 100%;
	height: 40px;
	object-fit: cover;
}

.login-page__submit {
	width: 100%;
	margin-top: 8px;
	height: 46px;
	border: none;
	border-radius: 14px;
	font-size: 15px;
	font-weight: 600;
	letter-spacing: 0.04em;
	background: linear-gradient(135deg, var(--brand) 0%, var(--brand-dark) 100%);
	box-shadow: 0 12px 24px rgba(168, 133, 82, 0.24);
}

.login-page__submit:hover,
.login-page__submit:focus {
	background: linear-gradient(135deg, #ddb980 0%, #b8925f 100%);
}

@media (max-width: 960px) {
	.login-page__layout {
		grid-template-columns: 1fr;
		min-height: auto;
	}

	.login-page__brand {
		border-right: none;
		border-bottom: 1px solid var(--line);
	}

	.login-page__highlights {
		display: none;
	}

	.login-page__company {
		margin-top: 16px;
	}

	.login-page__panel {
		padding-top: 28px;
		padding-bottom: 32px;
	}
}

@media (max-width: 520px) {
	.login-page {
		padding: 12px;
	}

	.login-page__layout {
		border-radius: 24px;
	}

	.login-page__brand,
	.login-page__panel {
		padding: 22px 20px;
	}

	.login-page__card-head h2 {
		font-size: 24px;
	}

	.login-page__captcha {
		grid-template-columns: 1fr;
	}

	.login-page__captcha-btn img {
		height: 44px;
	}
}
</style>
