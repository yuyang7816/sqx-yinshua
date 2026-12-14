<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  Bell,
  Document,
  Download,
  Money,
  Refresh,
  User,
} from '@element-plus/icons-vue'
import BaseChart from '@/components/charts/BaseChart.vue'
import { getBusinessReport, getBusinessTrend } from '@/api/modules/photo-report'
import {
  buildDateRange,
  buildOrderIncomeTrendOption,
  buildOrderStatusPieOption,
  buildSingleLineOption,
  formatAmount,
  formatDateTime,
} from '@/composables/useDashboardCharts'
import { BRAND_ADMIN_TITLE } from '@/constants/brand'
import { useAuthStore } from '@/stores/auth'
import { useNotifyStore } from '@/stores/notify'

const router = useRouter()
const authStore = useAuthStore()
const notifyStore = useNotifyStore()

const loading = ref(false)
const trendLoading = ref(false)
const updatedAt = ref('')
const datePreset = ref('7d')
const customRange = ref([])
const chartType = ref('line')
const showAllMetrics = ref(false)
const activeTab = ref('pending')

const report = ref({
  appUserTotal: 0,
  repairRecordTotal: 0,
  repairOrderTotal: 0,
  printOrderTotal: 0,
  vipOrderTotal: 0,
  inviteSuccessTotal: 0,
  paidAmountTotal: 0,
  pendingPayCount: 0,
  printMakingCount: 0,
  todayRegisterCount: 0,
  todayRepairCount: 0,
  todayPaidAmount: 0,
  monthPaidAmount: 0,
  todayOrderCount: 0,
  todayCompletedCount: 0,
})

const trend = ref({
  dailyTrends: [],
  orderStatusStats: [],
})

const datePresets = [
  { key: 'today', label: '今日' },
  { key: '7d', label: '近7天' },
  { key: '30d', label: '近30天' },
  { key: 'month', label: '本月' },
  { key: 'custom', label: '自定义' },
]

const primaryCards = computed(() => [
  {
    key: 'income',
    label: '当日收入',
    value: formatAmount(report.value.todayPaidAmount),
    sub: `当月 ${formatAmount(report.value.monthPaidAmount, false)} 元`,
    icon: Money,
    tone: 'brand',
  },
  {
    key: 'order',
    label: '当日订单',
    value: `${report.value.todayOrderCount || 0} 单`,
    sub: `已完成 ${report.value.todayCompletedCount || 0} 单 · 制作中 ${report.value.printMakingCount || 0} 单`,
    icon: Document,
    tone: 'blue',
  },
  {
    key: 'user',
    label: '当日新增',
    value: `${report.value.todayRegisterCount || 0} 人`,
    sub: `总用户 ${report.value.appUserTotal || 0} 人`,
    icon: User,
    tone: 'brand',
  },
  {
    key: 'pending',
    label: '待审事项',
    value: `${pendingTotal.value} 项`,
    sub: '点击查看待办详情',
    icon: Bell,
    tone: 'warning',
  },
])

const secondaryCards = computed(() => [
  { label: '今日新增用户', value: report.value.todayRegisterCount || 0 },
  { label: '今日新增修复', value: report.value.todayRepairCount || 0 },
  { label: '累计用户', value: report.value.appUserTotal || 0 },
  { label: '修复订单', value: report.value.repairOrderTotal || 0 },
  { label: '冲印订单', value: report.value.printOrderTotal || 0 },
  { label: '会员订单', value: report.value.vipOrderTotal || 0 },
  { label: '邀请成功', value: report.value.inviteSuccessTotal || 0 },
  { label: '待支付', value: report.value.pendingPayCount || 0 },
])

const pendingTodos = computed(() => [
  { label: '提现待审核', count: notifyStore.pendingWithdrawCount, path: '/finance/withdraw' },
  { label: '退款待审核', count: notifyStore.pendingRefundApplyCount, path: '/business/photo-refund-apply' },
  { label: '客服未读', count: notifyStore.csUnreadCount, path: '/business/message-list' },
  { label: '冲印制作中', count: notifyStore.pendingOrderCount, path: '/business/photo-orders' },
  { label: '待处理反馈', count: notifyStore.pendingFeedbackCount, path: '/business/photo-feedback' },
])

const pendingTotal = computed(() => pendingTodos.value.reduce((sum, item) => sum + Number(item.count || 0), 0))

const chartDates = computed(() => trend.value.dailyTrends.map((item) => item.date?.slice(5) || item.date))
const newUserSeries = computed(() => trend.value.dailyTrends.map((item) => Number(item.newUserCount || 0)))
const paidAmountSeries = computed(() => trend.value.dailyTrends.map((item) => Number(item.paidAmount || 0)))
const repairSeries = computed(() => trend.value.dailyTrends.map((item) => Number(item.repairCount || 0)))

const orderIncomeOption = computed(() => buildOrderIncomeTrendOption(trend.value.dailyTrends, chartType.value))
const userGrowthOption = computed(() => buildSingleLineOption('新增用户', chartDates.value, newUserSeries.value))
const incomeTrendOption = computed(() => buildSingleLineOption('平台收入', chartDates.value, paidAmountSeries.value, '#c69d60'))
const orderStatusOption = computed(() => buildOrderStatusPieOption(trend.value.orderStatusStats))

const analysisTabs = [
  { key: 'user', label: '用户分析' },
  { key: 'order', label: '订单分析' },
  { key: 'repair', label: '修复分析' },
  { key: 'pending', label: '待审核' },
]

const tabCards = computed(() => {
  if (activeTab.value === 'user') {
    return [
      { label: '累计用户', value: report.value.appUserTotal || 0, path: '/users' },
      { label: '今日新增', value: report.value.todayRegisterCount || 0, path: '/users' },
      { label: '邀请成功', value: report.value.inviteSuccessTotal || 0, path: '/business/photo-invite' },
      { label: '累计实付', value: formatAmount(report.value.paidAmountTotal), path: '/business/photo-orders' },
    ]
  }
  if (activeTab.value === 'order') {
    return [
      { label: '修复订单', value: report.value.repairOrderTotal || 0, path: '/business/photo-orders' },
      { label: '冲印订单', value: report.value.printOrderTotal || 0, path: '/business/photo-orders' },
      { label: '会员订单', value: report.value.vipOrderTotal || 0, path: '/business/vip-orders' },
      { label: '待支付', value: report.value.pendingPayCount || 0, path: '/business/photo-orders' },
    ]
  }
  if (activeTab.value === 'repair') {
    return [
      { label: '修复记录', value: report.value.repairRecordTotal || 0, path: '/business/photo-records' },
      { label: '今日新增修复', value: report.value.todayRepairCount || 0, path: '/business/photo-records' },
      { label: '冲印制作中', value: report.value.printMakingCount || 0, path: '/business/photo-orders' },
      { label: '今日完成订单', value: report.value.todayCompletedCount || 0, path: '/business/photo-orders' },
    ]
  }
  return pendingTodos.value.map((item) => ({
    label: item.label,
    value: item.count,
    path: item.path,
  }))
})

async function loadReport() {
  loading.value = true
  try {
    const businessReport = await getBusinessReport().catch(() => ({}))
    report.value = {
      ...report.value,
      ...businessReport,
    }
    await notifyStore.refresh()
    updatedAt.value = formatDateTime()
  } finally {
    loading.value = false
  }
}

async function loadTrend() {
  trendLoading.value = true
  try {
    const range = buildDateRange(datePreset.value, customRange.value)
    const data = await getBusinessTrend(range).catch(() => ({}))
    trend.value = {
      dailyTrends: data?.dailyTrends || [],
      orderStatusStats: data?.orderStatusStats || [],
    }
  } finally {
    trendLoading.value = false
  }
}

async function refreshAll() {
  await Promise.all([loadReport(), loadTrend()])
}

function goTo(path) {
  if (path) router.push(path)
}

function handleCustomRangeChange() {
  if (customRange.value?.length === 2) {
    datePreset.value = 'custom'
    void loadTrend()
  }
}

function exportReport() {
  const lines = [
    ['指标', '数值'],
    ['当日收入', formatAmount(report.value.todayPaidAmount)],
    ['当月收入', formatAmount(report.value.monthPaidAmount)],
    ['当日订单', report.value.todayOrderCount || 0],
    ['当日新增用户', report.value.todayRegisterCount || 0],
    ['累计用户', report.value.appUserTotal || 0],
    ['累计实付', formatAmount(report.value.paidAmountTotal)],
    ['修复记录', report.value.repairRecordTotal || 0],
    ['修复订单', report.value.repairOrderTotal || 0],
    ['冲印订单', report.value.printOrderTotal || 0],
    ['会员订单', report.value.vipOrderTotal || 0],
    ['待审事项', pendingTotal.value],
  ]
  const csv = `\uFEFF${lines.map((row) => row.join(',')).join('\n')}`
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `经营数据总览-${formatDateTime().slice(0, 10)}.csv`
  link.click()
  URL.revokeObjectURL(url)
}

watch(datePreset, (value) => {
  if (value !== 'custom') {
    customRange.value = []
    void loadTrend()
  }
})

onMounted(refreshAll)
</script>

<template>
  <div v-loading="loading" class="dashboard-page">
    <section class="dashboard-header page-card">
      <div class="dashboard-header__main">
        <div>
          <h2 class="dashboard-title">经营数据总览</h2>
          <p class="dashboard-subtitle">
            {{ BRAND_ADMIN_TITLE }} · 欢迎回来，{{ authStore.profile?.name || '管理员' }}。全平台经营核心指标，支持多维度筛选与报告导出。
          </p>
        </div>
        <el-tag type="success" effect="plain" class="live-tag">实时数据</el-tag>
      </div>

      <div class="dashboard-toolbar">
        <div class="dashboard-toolbar__left">
          <el-radio-group v-model="datePreset" size="small">
            <el-radio-button v-for="item in datePresets" :key="item.key" :value="item.key">
              {{ item.label }}
            </el-radio-button>
          </el-radio-group>
          <el-date-picker
            v-if="datePreset === 'custom'"
            v-model="customRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            size="small"
            @change="handleCustomRangeChange"
          />
        </div>
        <div class="dashboard-toolbar__right">
          <span v-if="updatedAt" class="updated-at">更新于 {{ updatedAt }}</span>
          <el-button :icon="Refresh" @click="refreshAll">刷新数据</el-button>
          <el-button type="primary" :icon="Download" @click="exportReport">导出报告</el-button>
        </div>
      </div>
    </section>

    <section class="metric-grid">
      <article
        v-for="item in primaryCards"
        :key="item.key"
        class="metric-card primary-metric"
        :class="`primary-metric--${item.tone}`"
      >
        <div class="primary-metric__icon">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div class="primary-metric__content">
          <div class="metric-card__label">{{ item.label }}</div>
          <div class="metric-card__value">{{ item.value }}</div>
          <div class="metric-card__sub">{{ item.sub }}</div>
        </div>
      </article>
    </section>

    <section class="page-card secondary-metrics">
      <button type="button" class="secondary-metrics__toggle" @click="showAllMetrics = !showAllMetrics">
        {{ showAllMetrics ? '收起' : '展开全部 8 项' }}
      </button>
      <div v-show="showAllMetrics" class="secondary-metrics__grid">
        <div v-for="item in secondaryCards" :key="item.label" class="secondary-metrics__item">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </div>
    </section>

    <section class="charts-layout">
      <div class="charts-main">
        <el-card shadow="never" class="page-card chart-card">
          <template #header>
            <div class="card-header">
              <div>
                <strong>订单与收入趋势</strong>
                <p>按所选时间范围展示订单量与实付金额变化</p>
              </div>
              <el-radio-group v-model="chartType" size="small">
                <el-radio-button value="line">折线</el-radio-button>
                <el-radio-button value="bar">柱状</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <BaseChart :option="orderIncomeOption" :loading="trendLoading" height="360px" />
        </el-card>

        <div class="charts-row">
          <el-card shadow="never" class="page-card chart-card">
            <template #header><strong>用户增长</strong></template>
            <BaseChart :option="userGrowthOption" :loading="trendLoading" height="260px" />
          </el-card>
          <el-card shadow="never" class="page-card chart-card">
            <template #header><strong>平台收入</strong></template>
            <BaseChart :option="incomeTrendOption" :loading="trendLoading" height="260px" />
          </el-card>
        </div>
      </div>

      <aside class="charts-side">
        <el-card shadow="never" class="page-card todo-card">
          <template #header>
            <div class="card-header">
              <strong>待办事项</strong>
              <el-tag type="danger" effect="plain">{{ pendingTotal }} 项</el-tag>
            </div>
          </template>
          <div class="todo-list">
            <button
              v-for="item in pendingTodos"
              :key="item.path"
              type="button"
              class="todo-item"
              @click="goTo(item.path)"
            >
              <span>{{ item.label }}</span>
              <strong>{{ item.count }}</strong>
            </button>
          </div>
        </el-card>

        <el-card shadow="never" class="page-card chart-card">
          <template #header><strong>订单状态分布</strong></template>
          <BaseChart
            v-if="trend.orderStatusStats.length"
            :option="orderStatusOption"
            :loading="trendLoading"
            height="280px"
          />
          <el-empty v-else description="暂无数据" :image-size="72" />
        </el-card>
      </aside>
    </section>

    <el-card shadow="never" class="page-card analysis-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane v-for="tab in analysisTabs" :key="tab.key" :label="tab.label" :name="tab.key" />
      </el-tabs>
      <div class="analysis-grid">
        <button
          v-for="item in tabCards"
          :key="`${activeTab}-${item.label}`"
          type="button"
          class="analysis-item"
          @click="goTo(item.path)"
        >
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </button>
      </div>
    </el-card>

    <el-card shadow="never" class="page-card">
      <template #header><strong>快捷入口</strong></template>
      <el-space wrap>
        <el-button @click="goTo('/business/photo-services')">修复服务</el-button>
        <el-button @click="goTo('/business/photo-print')">冲印商品</el-button>
        <el-button @click="goTo('/business/photo-orders')">业务订单</el-button>
        <el-button @click="goTo('/business/photo-refund-apply')">售后管理</el-button>
        <el-button @click="goTo('/business/photo-invite')">邀请管理</el-button>
        <el-button @click="goTo('/business/photo-content')">内容配置</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dashboard-header {
  padding: 20px 24px;
}

.dashboard-header__main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 18px;
}

.dashboard-title {
  margin: 0 0 8px;
  font-size: 24px;
  color: var(--ink);
}

.dashboard-subtitle {
  margin: 0;
  color: var(--muted);
  line-height: 1.6;
}

.live-tag {
  flex-shrink: 0;
}

.dashboard-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.dashboard-toolbar__left,
.dashboard-toolbar__right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.updated-at {
  color: var(--muted);
  font-size: 13px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.primary-metric {
  display: flex;
  gap: 16px;
  padding: 20px 22px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--card-bg);
}

.primary-metric__icon {
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;
  border-radius: 16px;
  font-size: 24px;
}

.primary-metric--brand .primary-metric__icon {
  color: var(--brand);
  background: color-mix(in srgb, var(--brand) 12%, white);
}

.primary-metric--blue .primary-metric__icon {
  color: #b88445;
  background: #f5e6cd;
}

.primary-metric--warning .primary-metric__icon {
  color: #c69d60;
  background: rgba(198, 157, 96, 0.14);
}

.primary-metric__content {
  min-width: 0;
}

.metric-card__label {
  color: var(--muted);
  font-size: 14px;
}

.metric-card__value {
  margin-top: 8px;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--ink);
}

.metric-card__sub {
  margin-top: 8px;
  color: var(--muted);
  font-size: 13px;
}

.secondary-metrics {
  padding: 16px 20px;
}

.secondary-metrics__toggle {
  border: none;
  background: transparent;
  color: var(--brand);
  cursor: pointer;
  font: inherit;
  padding: 0;
}

.secondary-metrics__grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-top: 16px;
}

.secondary-metrics__item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 16px;
  background: color-mix(in srgb, var(--card-bg) 88%, var(--brand) 12%);
  color: var(--muted);
}

.secondary-metrics__item strong {
  color: var(--ink);
}

.charts-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 16px;
}

.charts-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.charts-side {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chart-card :deep(.el-card__header) {
  padding-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.card-header p {
  margin: 6px 0 0;
  color: var(--muted);
  font-size: 13px;
}

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.todo-item,
.analysis-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: 16px;
  background: transparent;
  color: var(--ink);
  cursor: pointer;
  font: inherit;
  transition: border-color 0.2s ease, background-color 0.2s ease;
}

.todo-item:hover,
.analysis-item:hover {
  border-color: color-mix(in srgb, var(--brand) 24%, white);
  background: color-mix(in srgb, var(--brand) 6%, white);
}

.todo-item strong,
.analysis-item strong {
  color: var(--brand);
  font-size: 18px;
}

.analysis-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-top: 8px;
}

.analysis-card :deep(.el-tabs__header) {
  margin-bottom: 0;
}

@media (max-width: 1400px) {
  .metric-grid,
  .analysis-grid,
  .secondary-metrics__grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .charts-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 992px) {
  .metric-grid,
  .charts-row,
  .analysis-grid,
  .secondary-metrics__grid {
    grid-template-columns: 1fr;
  }
}
</style>
