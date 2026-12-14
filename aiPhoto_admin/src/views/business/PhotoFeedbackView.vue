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
const status = ref('')
const processVisible = ref(false)
const processLoading = ref(false)
const currentRow = ref(null)
const processForm = ref({
  status: 'resolved',
  reply: '',
})

const statusLabelMap = {
  pending: '待处理',
  processing: '处理中',
  resolved: '已处理',
}

const feedbackTypeLabelMap = {
  general: '意见反馈',
  'repair-review': '修复评价',
}

function formatStatus(value) {
  return statusLabelMap[value] || value || '-'
}

function formatFeedbackType(value) {
  return feedbackTypeLabelMap[value] || value || '-'
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/feedback/page', {
      page: pageNum.value,
      limit: pageSize.value,
      status: status.value || undefined,
    }).then(resolveBusinessResponse).then(resolvePageData)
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

function openProcess(row) {
  currentRow.value = row
  processForm.value = {
    status: row.status === 'pending' ? 'processing' : 'resolved',
    reply: row.reply || '',
  }
  processVisible.value = true
}

async function submitProcess() {
  if (!currentRow.value?.id) {
    return
  }
  if (!processForm.value.reply.trim()) {
    ElMessage.warning('请填写处理回复')
    return
  }
  processLoading.value = true
  try {
    await post('admin/photo/feedback/process', {
      id: currentRow.value.id,
      status: processForm.value.status,
      reply: processForm.value.reply.trim(),
    }).then(resolveBusinessResponse)
    ElMessage.success('反馈已处理')
    processVisible.value = false
    await loadData()
  } finally {
    processLoading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>意见反馈</strong></template>
    <el-form inline class="search-form">
      <el-form-item label="处理状态">
        <el-select v-model="status" clearable placeholder="全部" style="width: 160px">
          <el-option label="待处理" value="pending" />
          <el-option label="处理中" value="processing" />
          <el-option label="已处理" value="resolved" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="feedbackType" label="反馈类型" width="120">
        <template #default="{ row }">{{ formatFeedbackType(row.feedbackType) }}</template>
      </el-table-column>
      <el-table-column prop="content" label="反馈内容" min-width="220" show-overflow-tooltip />
      <el-table-column prop="contact" label="联系方式" min-width="120" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">{{ formatStatus(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="reply" label="处理回复" min-width="180" show-overflow-tooltip />
      <el-table-column prop="createTime" label="提交时间" min-width="170" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton v-if="row.status !== 'resolved'" type="primary" @click="openProcess(row)">处理</TableActionButton>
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

  <el-dialog v-model="processVisible" title="处理反馈" width="520px">
    <el-form label-width="88px">
      <el-form-item label="处理状态">
        <el-select v-model="processForm.status" style="width: 100%;">
          <el-option label="处理中" value="processing" />
          <el-option label="已处理" value="resolved" />
        </el-select>
      </el-form-item>
      <el-form-item label="处理回复">
        <el-input v-model="processForm.reply" type="textarea" :rows="4" placeholder="填写给用户的处理说明" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="processVisible = false">取消</el-button>
      <el-button type="primary" :loading="processLoading" @click="submitProcess">确认处理</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.page-card {
  margin-bottom: 16px;
}
</style>
