<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import AppUserDetailDrawer from '@/components/common/AppUserDetailDrawer.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { updateUserWalletAmountApi, userWalletApi } from '@/api/modules/user-wallet'
import { showSuccess } from '@/utils/modal'
import { enrichRowsWithUserInfo, formatUserName, formatUserPhone } from '@/utils/wallet-display'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const userPhone = ref('')
const userNickname = ref('')

const amountDialogVisible = ref(false)
const amountLoading = ref(false)
const amountForm = reactive({ userId: null, amount: 0, direction: 1, title: '系统调整', description: '' })

const userVisible = ref(false)
const currentUserId = ref(null)

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

async function loadData() {
  loading.value = true
  try {
    const data = await userWalletApi.page({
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

function openAmount(row) {
  Object.assign(amountForm, {
    userId: row.userId,
    amount: 0,
    direction: 1,
    title: '系统调整',
    description: '',
  })
  amountDialogVisible.value = true
}

async function submitAmount() {
  amountLoading.value = true
  try {
    await updateUserWalletAmountApi({
      userId: amountForm.userId,
      operator: amountForm.direction === 2 ? 'decr' : 'incr',
      amount: amountForm.amount,
    })
    showSuccess('余额已调整')
    amountDialogVisible.value = false
    loadData()
  } finally {
    amountLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>用户钱包</strong></template>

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
      <el-table-column prop="amount" label="余额" min-width="120" />
      <el-table-column prop="createTime" label="创建时间" min-width="180">
        <template #default="{ row }">{{ displayValue(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="warning" @click="openAmount(row)">调额</TableActionButton>
            <TableActionButton type="primary" @click="openUserDetail(row)">用户详情</TableActionButton>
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

  <AppDialog v-model="amountDialogVisible" title="调整余额" :loading="amountLoading" @confirm="submitAmount">
    <el-form :model="amountForm" label-width="110px">
      <el-form-item label="金额"><el-input-number v-model="amountForm.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="方向">
        <el-select v-model="amountForm.direction">
          <el-option label="收入" :value="1" />
          <el-option label="支出" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题"><el-input v-model="amountForm.title" /></el-form-item>
      <el-form-item label="描述"><el-input v-model="amountForm.description" type="textarea" :rows="3" /></el-form-item>
    </el-form>
  </AppDialog>

  <AppUserDetailDrawer v-model="userVisible" :user-id="currentUserId" />
</template>

<style scoped>
.sub-text {
  color: #909399;
  font-size: 12px;
  margin-top: 4px;
}
</style>
