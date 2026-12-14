<script setup>
import { ref, onMounted } from 'vue'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { getAppUserInfo } from '@/api/modules/app-user'
import BasePagination from '@/components/common/BasePagination.vue'

const loading = ref(false)
const userLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const orderNo = ref('')
const orderStatus = ref(null)
const userPhone = ref('')
const userNickname = ref('')
const userVisible = ref(false)
const userDetail = ref(null)

const statusTextMap = {
  pending_pay: '待支付',
  completed: '已开通',
  done: '已开通',
  canceled: '已取消',
}

function formatStatus(row) {
  return row.statusText || statusTextMap[row.orderStatus] || row.orderStatus || '-'
}

function getStatusTagType(row) {
  const status = row.orderStatus
  if (status === 'pending_pay') return 'warning'
  if (status === 'completed' || status === 'done') return 'success'
  if (status === 'canceled') return 'danger'
  return 'info'
}

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function formatUserStatus(status) {
  return status === 1 ? '正常' : status === 2 ? '禁用' : '-'
}

function formatVipFlag(value) {
  return value === 1 ? '是' : '否'
}

function buildQueryParams() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    orderNo: orderNo.value.trim() || undefined,
    orderStatus: orderStatus.value || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/order/vipPage', buildQueryParams())
      .then(resolveBusinessResponse)
      .then(resolvePageData)
    tableData.value = data.list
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
  orderNo.value = ''
  orderStatus.value = null
  userPhone.value = ''
  userNickname.value = ''
  pageNum.value = 1
  loadData()
}

async function openUserDetail(row) {
  if (!row.userId) return
  userVisible.value = true
  userLoading.value = true
  userDetail.value = null
  try {
    userDetail.value = await getAppUserInfo(row.userId)
  } finally {
    userLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>会员购买记录</strong></template>
    <el-form inline>
      <el-form-item label="订单号">
        <el-input v-model="orderNo" clearable placeholder="请输入订单号" style="width: 200px;" />
      </el-form-item>
      <el-form-item label="订单状态">
        <el-select v-model="orderStatus" clearable placeholder="全部" style="width: 140px;">
          <el-option label="待支付" value="pending_pay" />
          <el-option label="已开通" value="completed" />
          <el-option label="已取消" value="canceled" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户名">
        <el-input v-model="userNickname" clearable placeholder="请输入用户名" style="width: 160px;" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="userPhone" clearable placeholder="请输入手机号" style="width: 160px;" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="订单ID" width="90" />
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="userName" label="用户昵称" min-width="120">
        <template #default="{ row }">
          <el-button
            v-if="row.userId && row.userName"
            link
            type="primary"
            @click="openUserDetail(row)"
          >
            {{ row.userName }}
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户手机号" min-width="130">
        <template #default="{ row }">{{ row.userPhone || '-' }}</template>
      </el-table-column>
      <el-table-column prop="vipPlanName" label="会员套餐" min-width="140">
        <template #default="{ row }">{{ row.vipPlanName || row.title || '-' }}</template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付金额" width="100">
        <template #default="{ row }">¥{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row)" effect="dark" class="status-tag">
            {{ formatStatus(row) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payChannel" label="支付渠道" min-width="110">
        <template #default="{ row }">{{ row.payChannel || '-' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column prop="payTime" label="支付时间" min-width="170">
        <template #default="{ row }">{{ row.payTime || '-' }}</template>
      </el-table-column>
    </el-table>
    <BasePagination
      :current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      @update:current-page="pageNum = $event; loadData()"
      @update:page-size="pageSize = $event; pageNum = 1; loadData()"
    />
  </el-card>

  <el-drawer v-model="userVisible" title="用户详情" size="480px">
    <div v-loading="userLoading">
      <template v-if="userDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ userDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">{{ displayValue(userDetail.userName) }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ displayValue(userDetail.phone) }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ displayValue(userDetail.statusText) }}</el-descriptions-item>
          <el-descriptions-item label="是否会员">{{ formatVipFlag(userDetail.isVip) }}</el-descriptions-item>
          <el-descriptions-item label="会员到期时间">{{ displayValue(userDetail.vipExpireTime) }}</el-descriptions-item>
          <el-descriptions-item label="注册来源">{{ displayValue(userDetail.platform) }}</el-descriptions-item>
          <el-descriptions-item label="邀请码">{{ displayValue(userDetail.invitationCode) }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ displayValue(userDetail.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>

<style scoped>
.page-card {
  margin-bottom: 16px;
}

.status-tag {
  min-width: 72px;
  justify-content: center;
}
</style>
