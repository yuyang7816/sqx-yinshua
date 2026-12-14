<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { getAppUserInfo } from '@/api/modules/app-user'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { resolveImageUrl } from '@/utils/tool'
import { formatReviewStatus, getReviewStatusTagType } from '@/utils/statusTag'

const loading = ref(false)
const userLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const taskNo = ref('')
const userPhone = ref('')
const userNickname = ref('')
const userVisible = ref(false)
const userDetail = ref(null)

const isPending = row => row.status === 'pending_review'
const isApproved = row => row.status === 'approved'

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
    taskNo: taskNo.value.trim() || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/review/page', buildQueryParams())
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
  taskNo.value = ''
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

async function audit(row, status, recommendFlag = 0) {
  await post('admin/photo/review/audit', {
    id: row.id,
    status,
    recommendFlag,
  }).then(resolveBusinessResponse)
  ElMessage.success('操作成功')
  await loadData()
}

async function deleteReview(row) {
  await ElMessageBox.confirm('确认删除该评价吗？删除后不可恢复。', '提示', { type: 'warning' })
  await post('admin/photo/review/delete', { id: row.id }).then(resolveBusinessResponse)
  ElMessage.success('评价已删除')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>修复评价</strong></template>
    <el-form inline>
      <el-form-item label="任务编号">
        <el-input v-model="taskNo" clearable placeholder="请输入任务编号" style="width: 200px;" />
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
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="taskNo" label="任务编号" min-width="160">
        <template #default="{ row }">{{ row.taskNo || '-' }}</template>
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
      <el-table-column prop="reviewLabel" label="满意度" width="100" />
      <el-table-column prop="content" label="评价内容" min-width="220" />
      <el-table-column label="修复前" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.beforeImage"
            :src="resolveImageUrl(row.beforeImage)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.beforeImage)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="修复后" width="120">
        <template #default="{ row }">
          <el-image
            v-if="row.afterImage"
            :src="resolveImageUrl(row.afterImage)"
            fit="cover"
            style="width: 96px; height: 72px; border-radius: 8px;"
            :preview-src-list="[resolveImageUrl(row.afterImage)]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getReviewStatusTagType(row.status)" effect="dark" class="status-tag">
            {{ formatReviewStatus(row) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="recommendFlag" label="推荐首页" width="100">
        <template #default="{ row }">{{ row.recommendFlag === 1 ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="320" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <template v-if="isPending(row)">
              <TableActionButton type="success" @click="audit(row, 'approved', 1)">通过并推荐</TableActionButton>
              <TableActionButton type="primary" @click="audit(row, 'approved', 0)">通过</TableActionButton>
              <TableActionButton type="warning" @click="audit(row, 'rejected', 0)">驳回</TableActionButton>
            </template>
            <template v-else-if="isApproved(row)">
              <TableActionButton
                v-if="row.recommendFlag === 1"
                type="warning"
                @click="audit(row, 'approved', 0)"
              >
                取消推荐
              </TableActionButton>
              <TableActionButton
                v-else
                type="success"
                @click="audit(row, 'approved', 1)"
              >
                推荐首页
              </TableActionButton>
              <TableActionButton type="info" @click="audit(row, 'hidden', 0)">隐藏</TableActionButton>
            </template>
            <TableActionButton v-if="!isPending(row)" type="danger" @click="deleteReview(row)">删除</TableActionButton>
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
