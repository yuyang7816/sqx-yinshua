<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { useNotifyStore } from '@/stores/notify'

const notifyStore = useNotifyStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const status = ref('pending')
const orderNo = ref('')
const userPhone = ref('')
const userNickname = ref('')
const auditVisible = ref(false)
const auditLoading = ref(false)
const currentRow = ref(null)
const auditForm = ref({
  status: 'approved',
  adminReply: '',
  refundToBalance: false,
})

const statusLabelMap = {
  pending: '待审核',
  approved: '已通过',
  rejected: '已拒绝',
}

function formatStatus(row) {
  return row.statusText || statusLabelMap[row.status] || row.status || '-'
}

function formatAmount(value) {
  if (value === null || value === undefined || value === '') {
    return '-'
  }
  return `¥${Number(value).toFixed(2)}`
}

function buildQueryParams() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    status: status.value || undefined,
    orderNo: orderNo.value.trim() || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/refundApply/page', buildQueryParams())
      .then(resolveBusinessResponse)
      .then(resolvePageData)
    tableData.value = data.list
    total.value = data.total
    await notifyStore.refresh()
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  status.value = ''
  orderNo.value = ''
  userPhone.value = ''
  userNickname.value = ''
  pageNum.value = 1
  loadData()
}

function openAudit(row, approve) {
  currentRow.value = row
  auditForm.value = {
    status: approve ? 'approved' : 'rejected',
    adminReply: '',
    refundToBalance: row.payChannel === 'balance',
  }
  auditVisible.value = true
}

async function submitAudit() {
  if (!currentRow.value?.id) {
    return
  }
  if (auditForm.value.status === 'rejected' && !auditForm.value.adminReply.trim()) {
    ElMessage.warning('拒绝时请填写审核说明')
    return
  }
  auditLoading.value = true
  try {
    await post('admin/photo/refundApply/audit', {
      id: currentRow.value.id,
      status: auditForm.value.status,
      adminReply: auditForm.value.adminReply.trim(),
      refundToBalance: auditForm.value.refundToBalance,
    }).then(resolveBusinessResponse)
    ElMessage.success('审核完成')
    auditVisible.value = false
    await loadData()
  } finally {
    auditLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>售后管理</strong></template>
    <el-form inline class="search-form">
      <el-form-item label="审核状态">
        <el-select v-model="status" clearable placeholder="全部" style="width: 160px">
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="approved" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
      </el-form-item>
      <el-form-item label="订单号">
        <el-input v-model="orderNo" clearable placeholder="订单号" style="width: 200px" />
      </el-form-item>
      <el-form-item label="用户手机">
        <el-input v-model="userPhone" clearable placeholder="手机号" style="width: 160px" />
      </el-form-item>
      <el-form-item label="用户昵称">
        <el-input v-model="userNickname" clearable placeholder="昵称" style="width: 160px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="orderNo" label="订单号" min-width="160" />
      <el-table-column prop="orderTypeText" label="订单类型" width="100" />
      <el-table-column prop="orderTitle" label="订单标题" min-width="140" show-overflow-tooltip />
      <el-table-column prop="orderStatusText" label="订单状态" width="100" />
      <el-table-column prop="payAmount" label="实付金额" width="100">
        <template #default="{ row }">{{ formatAmount(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column prop="payChannelText" label="支付方式" width="100" />
      <el-table-column prop="userName" label="用户" width="100" />
      <el-table-column prop="userPhone" label="手机号" width="120" />
      <el-table-column prop="reason" label="申请原因" min-width="180" show-overflow-tooltip />
      <el-table-column prop="status" label="审核状态" width="100">
        <template #default="{ row }">{{ formatStatus(row) }}</template>
      </el-table-column>
      <el-table-column prop="adminReply" label="审核回复" min-width="160" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" min-width="170" />
      <el-table-column prop="auditTime" label="审核时间" min-width="170" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <div v-if="row.status === 'pending'" class="table-action-group">
            <TableActionButton type="primary" @click="openAudit(row, true)">通过</TableActionButton>
            <TableActionButton type="danger" @click="openAudit(row, false)">拒绝</TableActionButton>
          </div>
          <span v-else>-</span>
        </template>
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

  <el-dialog
    v-model="auditVisible"
    :title="auditForm.status === 'approved' ? '通过退款申请' : '拒绝退款申请'"
    width="560px"
  >
    <el-descriptions v-if="currentRow" :column="1" border class="audit-summary">
      <el-descriptions-item label="订单号">{{ currentRow.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="订单标题">{{ currentRow.orderTitle || '-' }}</el-descriptions-item>
      <el-descriptions-item label="实付金额">{{ formatAmount(currentRow.payAmount) }}</el-descriptions-item>
      <el-descriptions-item label="支付方式">{{ currentRow.payChannelText || '-' }}</el-descriptions-item>
      <el-descriptions-item label="申请原因">{{ currentRow.reason || '-' }}</el-descriptions-item>
    </el-descriptions>
    <el-form label-width="100px" class="audit-form">
      <el-form-item v-if="auditForm.status === 'approved'" label="退款方式">
        <el-checkbox v-model="auditForm.refundToBalance" :disabled="currentRow?.payChannel === 'balance'">
          退回用户钱包余额（微信/支付宝订单默认原路退回）
        </el-checkbox>
      </el-form-item>
      <el-form-item label="审核说明">
        <el-input
          v-model="auditForm.adminReply"
          type="textarea"
          :rows="4"
          :placeholder="auditForm.status === 'approved' ? '选填，将通知用户' : '请填写拒绝原因，将通知用户'"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="auditVisible = false">取消</el-button>
      <el-button type="primary" :loading="auditLoading" @click="submitAudit">确认</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.audit-summary {
  margin-bottom: 16px;
}

.audit-form {
  margin-top: 8px;
}
</style>
