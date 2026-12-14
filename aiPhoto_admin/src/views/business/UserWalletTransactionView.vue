<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppUserDetailDrawer from '@/components/common/AppUserDetailDrawer.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { userWalletTransactionApi } from '@/api/modules/user-wallet-transaction'
import { post, resolveBusinessResponse } from '@/api/http'
import {
  enrichRowsWithUserInfo,
  formatDirection,
  formatTransactionStatus,
  formatTransactionType,
  formatUserName,
  formatUserPhone,
} from '@/utils/wallet-display'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const userPhone = ref('')
const userNickname = ref('')

const userVisible = ref(false)
const currentUserId = ref(null)
const refundingId = ref(null)

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function getStatusTagType(status) {
  if (status === 1) return 'warning'
  if (status === 2) return 'success'
  if (status === 3) return 'info'
  if (status === 4) return 'danger'
  return 'info'
}

async function loadData() {
  loading.value = true
  try {
    const data = await userWalletTransactionApi.page({
      page: pageNum.value,
      limit: pageSize.value,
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
  userPhone.value = ''
  userNickname.value = ''
  pageNum.value = 1
  loadData()
}

function openUserDetail(row) {
  if (!row.userId) return
  currentUserId.value = row.userId
  userVisible.value = true
}

async function handleRefundRecharge(row) {
  if (!row?.id || !row.canRefundRecharge) return
  try {
    await ElMessageBox.confirm(
      `确认将用户 ${formatUserName(row)} 的充值 ¥${row.amount} 原路退回 ${row.payChannelText || '支付渠道'}？将同步扣减钱包余额。`,
      '充值原路退款',
      { type: 'warning', confirmButtonText: '确认退款', cancelButtonText: '取消' },
    )
  } catch {
    return
  }
  refundingId.value = row.id
  try {
    await post('admin/userWalletTransaction/refundRecharge', { id: row.id, reason: '管理员原路退款' }).then(resolveBusinessResponse)
    ElMessage.success('充值原路退款成功')
    await loadData()
  } catch (error) {
    ElMessage.error(error?.message || '充值退款失败')
  } finally {
    refundingId.value = null
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>资金明细</strong></template>

    <el-form inline>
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
      <el-table-column label="用户" min-width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openUserDetail(row)">
            {{ formatUserName(row) }}
          </el-button>
          <div class="sub-text">{{ formatUserPhone(row) }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="140">
        <template #default="{ row }">{{ displayValue(row.title) }}</template>
      </el-table-column>
      <el-table-column prop="amount" label="金额" width="100" />
      <el-table-column label="交易类型" width="100">
        <template #default="{ row }">{{ formatTransactionType(row) }}</template>
      </el-table-column>
      <el-table-column label="方向" width="80">
        <template #default="{ row }">{{ formatDirection(row) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">{{ formatTransactionStatus(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">{{ displayValue(row.description) }}</template>
      </el-table-column>
      <el-table-column label="支付渠道" width="110">
        <template #default="{ row }">{{ displayValue(row.payChannelText) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170">
        <template #default="{ row }">{{ displayValue(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="primary" @click="openUserDetail(row)">用户详情</TableActionButton>
            <TableActionButton
              v-if="row.canRefundRecharge"
              type="danger"
              :loading="refundingId === row.id"
              @click="handleRefundRecharge(row)"
            >
              原路退款
            </TableActionButton>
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

  <AppUserDetailDrawer v-model="userVisible" :user-id="currentUserId" />
</template>

<style scoped>
.sub-text {
  color: #909399;
  font-size: 12px;
  margin-top: 4px;
}
</style>
