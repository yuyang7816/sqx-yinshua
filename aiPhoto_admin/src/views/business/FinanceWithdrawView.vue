<script setup>
import { onMounted, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { confirmWithdrawRecordApi, rejectWithdrawRecordApi, withdrawRecordApi } from '@/api/modules/withdraw-record'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'
import { getAppUserInfo } from '@/api/modules/app-user'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { resolveImageUrl } from '@/utils/tool'
import { enrichRowsWithUserInfo } from '@/utils/wallet-display'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const status = ref(null)
const userPhone = ref('')
const userNickname = ref('')

const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

const userVisible = ref(false)
const userLoading = ref(false)
const userDetail = ref(null)
const userTab = ref('withdraw')
const userWithdrawLoading = ref(false)
const userTransactionLoading = ref(false)
const userWithdrawList = ref([])
const userWithdrawTotal = ref(0)
const userWithdrawPage = ref(1)
const userWithdrawPageSize = ref(10)
const userTransactionList = ref([])
const userTransactionTotal = ref(0)
const userTransactionPage = ref(1)
const userTransactionPageSize = ref(10)

const statusOptions = [
  { label: '待转账', value: 1 },
  { label: '已转账', value: 2 },
  { label: '已拒绝', value: 3 },
]

const statusTextMap = {
  1: '待转账',
  2: '已转账',
  3: '已拒绝',
}

const accountTypeTextMap = {
  1: '支付宝',
  2: '微信',
}

const transactionTypeTextMap = {
  1: '充值',
  2: '消费',
  3: '退款',
  4: '提现',
  5: '系统调整',
  6: '退保证金',
}

const transactionStatusTextMap = {
  1: '待处理',
  2: '已完成',
  3: '已取消',
  4: '失败',
}

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function formatStatus(value) {
  return statusTextMap[value] || value || '-'
}

function formatAccountType(value) {
  return accountTypeTextMap[value] || value || '-'
}

function formatTransactionType(value) {
  return transactionTypeTextMap[value] || value || '-'
}

function formatTransactionStatus(value) {
  return transactionStatusTextMap[value] || value || '-'
}

function formatDirection(value) {
  return value === 1 ? '收入' : value === 2 ? '支出' : '-'
}

function getStatusTagType(value) {
  if (value === 1) return 'warning'
  if (value === 2) return 'success'
  if (value === 3) return 'danger'
  return 'info'
}

function getUserName(row) {
  return row.userName || row.userEntity?.userName || '-'
}

function getUserPhone(row) {
  return row.userPhone || row.userEntity?.phone || '-'
}

function getAccountInfo(row) {
  const account = row.withdrawalAccount
  if (!account) {
    return '-'
  }
  if (row.accountType === 1) {
    return `${displayValue(account.accountName)} / ${displayValue(account.accountNumber)}`
  }
  return account.accountName || '微信收款码'
}

function isWechatAccount(row) {
  return row.accountType === 2 && row.withdrawalAccount?.accountNumber
}

async function loadData() {
  loading.value = true
  try {
    const data = await withdrawRecordApi.page({
      page: pageNum.value,
      limit: pageSize.value,
      status: status.value || undefined,
      userPhone: userPhone.value.trim() || undefined,
      userNickname: userNickname.value.trim() || undefined,
    })
    tableData.value = await enrichRowsWithUserInfo(data.list)
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  status.value = null
  userPhone.value = ''
  userNickname.value = ''
  pageNum.value = 1
  loadData()
}

async function confirmTransfer(row) {
  await confirmAction('确认已完成线下转账？')
  await confirmWithdrawRecordApi({ id: row.id })
  showSuccess('已确认转账')
  loadData()
}

function openReject(row) {
  currentRow.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

async function submitReject() {
  if (!rejectReason.value.trim()) {
    showError('请填写拒绝理由')
    return
  }
  rejectLoading.value = true
  try {
    await rejectWithdrawRecordApi({ id: currentRow.value.id, reason: rejectReason.value.trim() })
    showSuccess('已拒绝提现')
    rejectVisible.value = false
    loadData()
  } finally {
    rejectLoading.value = false
  }
}

async function openUserDetail(row) {
  if (!row.userId) return
  userVisible.value = true
  userTab.value = 'withdraw'
  userLoading.value = true
  userDetail.value = null
  userWithdrawPage.value = 1
  userTransactionPage.value = 1
  try {
    userDetail.value = await getAppUserInfo(row.userId)
    await Promise.all([loadUserWithdrawList(row.userId), loadUserTransactionList(row.userId)])
  } finally {
    userLoading.value = false
  }
}

async function loadUserWithdrawList(userId) {
  userWithdrawLoading.value = true
  try {
    const data = await withdrawRecordApi.page({
      page: userWithdrawPage.value,
      limit: userWithdrawPageSize.value,
      userId,
    })
    userWithdrawList.value = data.list
    userWithdrawTotal.value = data.total
  } finally {
    userWithdrawLoading.value = false
  }
}

async function loadUserTransactionList(userId) {
  userTransactionLoading.value = true
  try {
    const data = await userWalletTransactionApi.page({
      page: userTransactionPage.value,
      limit: userTransactionPageSize.value,
      userId,
    })
    userTransactionList.value = data.list.map((row) => ({
      ...row,
      transactionTypeText: row.transactionTypeText || formatTransactionType(row.transactionType),
      directionText: row.directionText || formatDirection(row.direction),
      statusText: row.statusText || formatTransactionStatus(row.status),
    }))
    userTransactionTotal.value = data.total
  } finally {
    userTransactionLoading.value = false
  }
}

function handleUserTabChange(tabName) {
  if (!userDetail.value?.userId) return
  if (tabName === 'withdraw') {
    loadUserWithdrawList(userDetail.value.userId)
  } else {
    loadUserTransactionList(userDetail.value.userId)
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>提现管理</strong></template>

    <el-form inline>
      <el-form-item label="状态">
        <el-select v-model="status" clearable placeholder="全部状态" style="width: 140px;">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="userPhone" clearable placeholder="请输入手机号" style="width: 180px;" />
      </el-form-item>
      <el-form-item label="用户昵称">
        <el-input v-model="userNickname" clearable placeholder="请输入昵称" style="width: 180px;" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="用户" min-width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openUserDetail(row)">
            {{ getUserName(row) }}
          </el-button>
          <div class="sub-text">{{ getUserPhone(row) }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="提现金额" width="110" />
      <el-table-column prop="actualAmount" label="到账金额" width="110" />
      <el-table-column prop="serviceFee" label="手续费" width="90" />
      <el-table-column label="提现方式" width="100">
        <template #default="{ row }">{{ formatAccountType(row.accountType) }}</template>
      </el-table-column>
      <el-table-column label="收款账户" min-width="180">
        <template #default="{ row }">
          <template v-if="isWechatAccount(row)">
            <el-image
              :src="resolveImageUrl(row.withdrawalAccount.accountNumber)"
              fit="cover"
              style="width: 48px; height: 48px; border-radius: 8px;"
              :preview-src-list="[resolveImageUrl(row.withdrawalAccount.accountNumber)]"
              preview-teleported
            />
          </template>
          <span v-else>{{ getAccountInfo(row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">{{ formatStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
      <el-table-column prop="withdrawTime" label="转账时间" min-width="170">
        <template #default="{ row }">{{ displayValue(row.withdrawTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton v-if="row.status === 1" type="success" @click="confirmTransfer(row)">确认转账</TableActionButton>
            <TableActionButton v-if="row.status === 1" type="danger" @click="openReject(row)">拒绝</TableActionButton>
            <TableActionButton type="primary" @click="openUserDetail(row)">用户明细</TableActionButton>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <BasePagination
      v-model:current-page="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      @update:current-page="loadData"
      @update:page-size="pageNum = 1; loadData()"
    />
  </el-card>

  <AppDialog v-model="rejectVisible" title="拒绝提现" :loading="rejectLoading" @confirm="submitReject">
    <el-form label-width="90px">
      <el-form-item label="拒绝理由" required>
        <el-input v-model="rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝理由" />
      </el-form-item>
    </el-form>
  </AppDialog>

  <el-dialog v-model="userVisible" title="用户财务明细" width="920px" destroy-on-close>
    <div v-loading="userLoading">
      <el-descriptions v-if="userDetail" :column="3" border class="user-summary">
        <el-descriptions-item label="用户ID">{{ displayValue(userDetail.userId) }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ displayValue(userDetail.userName) }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ displayValue(userDetail.phone) }}</el-descriptions-item>
        <el-descriptions-item label="钱包余额">{{ displayValue(userDetail.walletBalance) }}</el-descriptions-item>
        <el-descriptions-item label="佣金余额">{{ displayValue(userDetail.commissionBalance) }}</el-descriptions-item>
      </el-descriptions>

      <el-tabs v-model="userTab" class="user-tabs" @tab-change="handleUserTabChange">
        <el-tab-pane label="提现明细" name="withdraw">
          <el-table v-loading="userWithdrawLoading" :data="userWithdrawList" border>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="amount" label="提现金额" width="110" />
            <el-table-column prop="actualAmount" label="到账金额" width="110" />
            <el-table-column label="方式" width="90">
              <template #default="{ row }">{{ formatAccountType(row.accountType) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">{{ formatStatus(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="申请时间" min-width="170" />
            <el-table-column prop="withdrawTime" label="转账时间" min-width="170">
              <template #default="{ row }">{{ displayValue(row.withdrawTime) }}</template>
            </el-table-column>
            <el-table-column prop="reason" label="拒绝理由" min-width="140">
              <template #default="{ row }">{{ displayValue(row.reason) }}</template>
            </el-table-column>
          </el-table>
          <BasePagination
            v-model:current-page="userWithdrawPage"
            v-model:page-size="userWithdrawPageSize"
            :total="userWithdrawTotal"
            @update:current-page="loadUserWithdrawList(userDetail.userId)"
            @update:page-size="userWithdrawPage = 1; loadUserWithdrawList(userDetail.userId)"
          />
        </el-tab-pane>
        <el-tab-pane label="资金明细" name="transaction">
          <el-table v-loading="userTransactionLoading" :data="userTransactionList" border>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" min-width="140" />
            <el-table-column prop="amount" label="金额" width="100" />
            <el-table-column label="类型" width="100">
              <template #default="{ row }">{{ row.transactionTypeText || formatTransactionType(row.transactionType) }}</template>
            </el-table-column>
            <el-table-column label="方向" width="80">
              <template #default="{ row }">{{ row.directionText || formatDirection(row.direction) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ row.statusText || formatTransactionStatus(row.status) }}</template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
            <el-table-column prop="createTime" label="时间" min-width="170" />
          </el-table>
          <BasePagination
            v-model:current-page="userTransactionPage"
            v-model:page-size="userTransactionPageSize"
            :total="userTransactionTotal"
            @update:current-page="loadUserTransactionList(userDetail.userId)"
            @update:page-size="userTransactionPage = 1; loadUserTransactionList(userDetail.userId)"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </el-dialog>
</template>

<style scoped>
.sub-text {
  color: #909399;
  font-size: 12px;
  margin-top: 4px;
}

.user-summary {
  margin-bottom: 16px;
}

.user-tabs {
  margin-top: 8px;
}
</style>
