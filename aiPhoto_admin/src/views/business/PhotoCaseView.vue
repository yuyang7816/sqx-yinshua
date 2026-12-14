<script setup>
import { ref, onMounted, reactive } from 'vue'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { getAppUserInfo } from '@/api/modules/app-user'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { resolveImageUrl } from '@/utils/tool'

const loading = ref(false)
const dialogLoading = ref(false)
const userLoading = ref(false)
const dialogVisible = ref(false)
const userVisible = ref(false)
const formRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const taskNo = ref('')
const userPhone = ref('')
const userNickname = ref('')
const editingId = ref(null)
const userDetail = ref(null)

const form = reactive({
  id: null,
  title: '',
  subtitle: '',
  beforeUrl: '',
  afterUrl: '',
  story: '',
  sort: 1,
  status: 1,
  sourceType: 'library',
})

function mapCaseForm(item = {}) {
  return {
    id: item.id,
    title: item.title,
    subtitle: item.subtitle,
    beforeUrl: item.beforeImage || item.beforeUrl || '',
    afterUrl: item.afterImage || item.afterUrl || '',
    story: item.story,
    sort: item.sort ?? 1,
    status: item.status ?? 1,
    sourceType: item.caseType || item.sourceType || 'library',
  }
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
    taskNo: taskNo.value.trim() || undefined,
    userPhone: userPhone.value.trim() || undefined,
    userNickname: userNickname.value.trim() || undefined,
  }
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/case/page', buildQueryParams())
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

function openCreate() {
  editingId.value = null
  Object.assign(form, mapCaseForm({ sourceType: 'library', status: 1, sort: 1 }))
  dialogVisible.value = true
}

async function openEdit(row) {
  editingId.value = row.id
  dialogVisible.value = true
  dialogLoading.value = true
  try {
    Object.assign(form, mapCaseForm(row))
  } finally {
    dialogLoading.value = false
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    await post('admin/photo/case/save', mapCaseForm(form)).then(resolveBusinessResponse)
    showSuccess(editingId.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    await loadData()
  } catch (error) {
    showError(error?.msg || error?.message || '保存失败')
  } finally {
    dialogLoading.value = false
  }
}

async function removeRow(row) {
  await confirmAction('确认删除该记录吗？')
  await post('admin/photo/case/delete', { id: row.id }).then(resolveBusinessResponse)
  showSuccess('删除成功')
  await loadData()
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
    <template #header>
      <div class="card-header">
        <strong>首页案例</strong>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </template>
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
      <el-table-column prop="title" label="标题" min-width="160" />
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
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="dark">
            {{ row.status === 1 ? '展示' : '隐藏' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="primary" @click="openEdit(row)">编辑</TableActionButton>
            <TableActionButton type="danger" @click="removeRow(row)">删除</TableActionButton>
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
    <AppDialog v-model="dialogVisible" :title="editingId ? '编辑首页案例' : '新增首页案例'" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" label-width="110px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="修复前图">
          <ImageUpload v-model="form.beforeUrl" tip="上传修复前对比图，建议横图 4:3" />
        </el-form-item>
        <el-form-item label="修复后图">
          <ImageUpload v-model="form.afterUrl" tip="上传修复后对比图，建议横图 4:3" />
        </el-form-item>
        <el-form-item label="案例故事"><el-input v-model="form.story" type="textarea" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
    </AppDialog>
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

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
