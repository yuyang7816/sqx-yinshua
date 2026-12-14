<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { getAppUserInfo } from '@/api/modules/app-user'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { resolveImageUrl } from '@/utils/tool'
import { formatTaskStatus, getTaskStatusTagType } from '@/utils/statusTag'

const loading = ref(false)
const detailLoading = ref(false)
const userLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const taskStatus = ref(null)
const taskNo = ref('')
const userPhone = ref('')
const userNickname = ref('')
const detailVisible = ref(false)
const userVisible = ref(false)
const detail = ref(null)
const userDetail = ref(null)
const selectedRows = ref([])
const batchPrintStatus = ref('pending_make')
const isBatchUpdating = ref(false)

const printMakingStatusOptions = [
  { label: '待制作', value: 'pending_make' },
  { label: '冲印中', value: 'printing' },
  { label: '包装中', value: 'packaging' },
]

function formatPrintStatus(row) {
  if (!row.printOrderId) {
    return '无冲印订单'
  }
  return row.printMakingStatusText || row.printOrderStatusText || row.printOrderStatus || '-'
}

function handleSelectionChange(rows) {
  selectedRows.value = rows || []
}

async function batchUpdatePrintStatus() {
  if (!selectedRows.value.length) {
    ElMessage.warning('请先选择修复记录')
    return
  }
  const activeRows = selectedRows.value.filter(row => row.hasActivePrintOrder)
  if (!activeRows.length) {
    ElMessage.warning('所选记录均无制作中的冲印订单')
    return
  }
  await ElMessageBox.confirm(`确认将 ${activeRows.length} 条记录的冲印状态更新为「${printMakingStatusOptions.find(item => item.value === batchPrintStatus.value)?.label || batchPrintStatus.value}」？`, '批量冲印')
  isBatchUpdating.value = true
  try {
    await post('admin/photo/record/batchPrintStatus', {
      recordIds: activeRows.map(item => item.id),
      printMakingStatus: batchPrintStatus.value,
    }).then(resolveBusinessResponse)
    ElMessage.success('冲印状态已更新')
    selectedRows.value = []
    await loadData()
  } finally {
    isBatchUpdating.value = false
  }
}

function formatRecordStatus(row) {
  return row.recordStatusText || row.recordStatus || '-'
}

function formatUserStatus(status) {
  return status === 1 ? '正常' : status === 2 ? '禁用' : '-'
}

function formatVipFlag(value) {
  return value === 1 ? '是' : '否'
}

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function buildQueryParams() {
  return {
    page: pageNum.value,
    limit: pageSize.value,
    taskStatus: taskStatus.value || undefined,
    taskNo: taskNo.value.trim() || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/record/page', buildQueryParams())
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
  taskStatus.value = null
  taskNo.value = ''
  userPhone.value = ''
  userNickname.value = ''
  pageNum.value = 1
  loadData()
}

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await post('admin/photo/record/info', { id: row.id }).then(resolveBusinessResponse)
  } finally {
    detailLoading.value = false
  }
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
    <template #header><strong>修复记录</strong></template>
    <el-form inline>
      <el-form-item label="任务状态">
        <el-select v-model="taskStatus" clearable placeholder="全部" style="width: 140px;">
          <el-option label="处理中" value="PROCESSING" />
          <el-option label="成功" value="SUCCESS" />
          <el-option label="失败" value="FAILED" />
        </el-select>
      </el-form-item>
      <el-form-item label="任务编号">
        <el-input v-model="taskNo" clearable placeholder="请输入任务编号" style="width: 200px;" />
      </el-form-item>
      <el-form-item label="用户手机号">
        <el-input v-model="userPhone" clearable placeholder="请输入手机号" style="width: 180px;" />
      </el-form-item>
      <el-form-item label="用户昵称">
        <el-input v-model="userNickname" clearable placeholder="请输入用户昵称" style="width: 180px;" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
    <div v-if="selectedRows.length" class="batch-bar">
      <span>已选 {{ selectedRows.length }} 条</span>
      <el-select v-model="batchPrintStatus" style="width: 140px; margin: 0 12px;">
        <el-option v-for="item in printMakingStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-button type="primary" :loading="isBatchUpdating" @click="batchUpdatePrintStatus">批量更新冲印状态</el-button>
    </div>
    <el-table v-loading="loading" :data="tableData" border @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="48" />
      <el-table-column prop="id" label="记录ID" width="90" />
      <el-table-column prop="taskNo" label="任务编号" min-width="160">
        <template #default="{ row }">{{ row.taskNo || '-' }}</template>
      </el-table-column>
      <el-table-column label="任务状态" width="110">
        <template #default="{ row }">
          <el-tag :type="getTaskStatusTagType(row.taskStatus)" effect="dark" class="status-tag">
            {{ formatTaskStatus(row) }}
          </el-tag>
        </template>
      </el-table-column>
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
      <el-table-column prop="serviceTitle" label="服务" min-width="120" />
      <el-table-column label="记录状态" width="110">
        <template #default="{ row }">{{ formatRecordStatus(row) }}</template>
      </el-table-column>
      <el-table-column label="冲印状态" min-width="120">
        <template #default="{ row }">{{ formatPrintStatus(row) }}</template>
      </el-table-column>
      <el-table-column label="修复前" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.filePath"
            :src="resolveImageUrl(row.filePath)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.filePath)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="修复后" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.resultFilePath"
            :src="resolveImageUrl(row.resultFilePath)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.resultFilePath)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="primary" @click="openDetail(row)">详情</TableActionButton>
          </div>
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

  <el-drawer v-model="detailVisible" title="修复记录详情" size="560px">
    <div v-loading="detailLoading">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="记录ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="任务编号">{{ detail.taskNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="任务状态">
            <el-tag :type="getTaskStatusTagType(detail.taskStatus)" effect="dark" class="status-tag">
              {{ formatTaskStatus(detail) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户昵称">
            <el-button
              v-if="detail.userId && detail.userName"
              link
              type="primary"
              @click="openUserDetail(detail)"
            >
              {{ detail.userName }}
            </el-button>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="用户手机号">{{ detail.userPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="服务名称">{{ detail.serviceTitle || '-' }}</el-descriptions-item>
          <el-descriptions-item label="记录状态">{{ formatRecordStatus(detail) }}</el-descriptions-item>
          <el-descriptions-item label="冲印订单ID">{{ detail.printOrderId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="冲印状态">{{ formatPrintStatus(detail) }}</el-descriptions-item>
          <el-descriptions-item label="保存状态">{{ detail.savedText || '-' }}</el-descriptions-item>
          <el-descriptions-item label="是否已评价">{{ detail.reviewed ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="block-section">
          <div class="block-title">修复前后对比</div>
          <div class="compare-images">
            <div class="compare-item">
              <span class="compare-label">修复前</span>
              <el-image
                v-if="detail.filePath"
                :src="resolveImageUrl(detail.filePath)"
                fit="cover"
                class="compare-image"
                :preview-src-list="[resolveImageUrl(detail.filePath), resolveImageUrl(detail.resultFilePath)].filter(Boolean)"
                preview-teleported
              />
              <span v-else>-</span>
            </div>
            <div class="compare-item">
              <span class="compare-label">修复后</span>
              <el-image
                v-if="detail.resultFilePath"
                :src="resolveImageUrl(detail.resultFilePath)"
                fit="cover"
                class="compare-image"
                :preview-src-list="[resolveImageUrl(detail.filePath), resolveImageUrl(detail.resultFilePath)].filter(Boolean)"
                :initial-index="1"
                preview-teleported
              />
              <span v-else>-</span>
            </div>
          </div>
        </div>
      </template>
    </div>
  </el-drawer>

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

.batch-bar {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  background: #faf2e5;
  color: #5b4739;
}

.block-title {
  margin: 20px 0 12px;
  font-weight: 600;
  color: #5b4739;
}

.block-section {
  margin-top: 8px;
}

.compare-images {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.compare-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.compare-label {
  font-size: 13px;
  color: #909399;
}

.compare-image {
  width: 100%;
  height: 160px;
  border-radius: 8px;
}

.status-tag {
  min-width: 72px;
  justify-content: center;
}
</style>
