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

function formatProgress(row) {
  return row.progress != null ? `${row.progress}%` : '-'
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
    status: taskStatus.value || undefined,
    taskNo: taskNo.value.trim() || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/task/page', buildQueryParams())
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
    detail.value = await post('admin/photo/task/info', { id: row.taskId }).then(resolveBusinessResponse)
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

async function retryTask(row) {
  await ElMessageBox.confirm('确认重新发起该修复任务？', '重试任务')
  await post('admin/photo/task/retry', { id: row.taskId }).then(resolveBusinessResponse)
  ElMessage.success('任务已重新发起')
  await loadData()
}

async function markTaskSuccess(row) {
  await ElMessageBox.confirm('确认手动标记该任务为修复成功？', '标记成功')
  await post('admin/photo/task/markSuccess', { id: row.taskId }).then(resolveBusinessResponse)
  ElMessage.success('任务已标记成功')
  await loadData()
  if (detailVisible.value && detail.value?.taskId === row.taskId) {
    await openDetail(row)
  }
}

async function markTaskFailed(row) {
  const { value } = await ElMessageBox.prompt('请输入失败原因', '标记失败', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputPlaceholder: '例如：原图质量过低，无法继续修复',
  })
  await post('admin/photo/task/markFailed', {
    id: row.taskId,
    failReason: value?.trim() || '人工标记失败',
  }).then(resolveBusinessResponse)
  ElMessage.success('任务已标记失败')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>修复任务</strong></template>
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
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="taskId" label="任务ID" width="90" />
      <el-table-column prop="taskNo" label="任务编号" min-width="160" />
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
      <el-table-column prop="serviceName" label="服务" min-width="120" />
      <el-table-column label="任务状态" width="110">
        <template #default="{ row }">
          <el-tag :type="getTaskStatusTagType(row.status)" effect="dark" class="status-tag">
            {{ formatTaskStatus(row) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="进度" width="80">
        <template #default="{ row }">{{ formatProgress(row) }}</template>
      </el-table-column>
      <el-table-column label="修复前" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.originUrl"
            :src="resolveImageUrl(row.originUrl)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.originUrl)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="修复后" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.resultUrl"
            :src="resolveImageUrl(row.resultUrl)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.resultUrl)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="primary" @click="openDetail(row)">详情</TableActionButton>
            <TableActionButton v-if="row.status === 'FAILED'" type="warning" @click="retryTask(row)">重试</TableActionButton>
            <TableActionButton v-if="row.status === 'PROCESSING' || row.status === 'FAILED'" type="success" @click="markTaskSuccess(row)">标记成功</TableActionButton>
            <TableActionButton v-if="row.status === 'PROCESSING'" type="danger" @click="markTaskFailed(row)">标记失败</TableActionButton>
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

  <el-drawer v-model="detailVisible" title="修复任务详情" size="560px">
    <div v-loading="detailLoading">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="任务ID">{{ detail.taskId }}</el-descriptions-item>
          <el-descriptions-item label="任务编号">{{ detail.taskNo }}</el-descriptions-item>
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
          <el-descriptions-item label="修复记录ID">{{ detail.recordId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="服务名称">{{ detail.serviceName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="服务价格">{{ detail.servicePrice != null ? `¥${detail.servicePrice}` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="任务状态">
            <el-tag :type="getTaskStatusTagType(detail.status)" effect="dark" class="status-tag">
              {{ formatTaskStatus(detail) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="处理进度">{{ formatProgress(detail) }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.submitTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ detail.finishTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="失败原因">{{ detail.failReason || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="block-section">
          <div class="block-title">修复前后对比</div>
          <div class="compare-images">
            <div class="compare-item">
              <span class="compare-label">修复前</span>
              <el-image
                v-if="detail.originUrl"
                :src="resolveImageUrl(detail.originUrl)"
                fit="cover"
                class="compare-image"
                :preview-src-list="[resolveImageUrl(detail.originUrl), resolveImageUrl(detail.resultUrl)].filter(Boolean)"
                preview-teleported
              />
              <span v-else>-</span>
            </div>
            <div class="compare-item">
              <span class="compare-label">修复后</span>
              <el-image
                v-if="detail.resultUrl"
                :src="resolveImageUrl(detail.resultUrl)"
                fit="cover"
                class="compare-image"
                :preview-src-list="[resolveImageUrl(detail.originUrl), resolveImageUrl(detail.resultUrl)].filter(Boolean)"
                :initial-index="1"
                preview-teleported
              />
              <span v-else>-</span>
            </div>
          </div>
        </div>

        <div v-if="detail" class="action-row">
          <TableActionButton v-if="detail.status === 'FAILED'" type="warning" @click="retryTask(detail)">重试任务</TableActionButton>
          <TableActionButton v-if="detail.status === 'PROCESSING' || detail.status === 'FAILED'" type="success" @click="markTaskSuccess(detail)">标记成功</TableActionButton>
          <TableActionButton v-if="detail.status === 'PROCESSING'" type="danger" @click="markTaskFailed(detail)">标记失败</TableActionButton>
        </div>
      </template>
    </div>
  </el-drawer>

  <el-drawer v-model="userVisible" title="用户详情" size="480px">
    <div v-loading="userLoading">
      <template v-if="userDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ userDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">{{ userDetail.userName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ userDetail.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ formatUserStatus(userDetail.status) }}</el-descriptions-item>
          <el-descriptions-item label="是否会员">{{ formatVipFlag(userDetail.isVip) }}</el-descriptions-item>
          <el-descriptions-item label="注册来源">{{ userDetail.platform || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邀请码">{{ userDetail.invitationCode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ userDetail.createTime || '-' }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>

<style scoped>
.page-card {
  margin-bottom: 16px;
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

.action-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 20px;
}
</style>
