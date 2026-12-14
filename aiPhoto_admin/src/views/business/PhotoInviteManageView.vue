<script setup>
import { ref, onMounted } from 'vue'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import BasePagination from '@/components/common/BasePagination.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const inviterPhone = ref('')
const inviteePhone = ref('')
const channel = ref('')

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

async function loadData() {
  loading.value = true
  try {
    const data = await post('admin/photo/invite/page', {
      page: pageNum.value,
      limit: pageSize.value,
      inviterPhone: inviterPhone.value.trim() || undefined,
      inviteePhone: inviteePhone.value.trim() || undefined,
      channel: channel.value.trim() || undefined,
    }).then(resolveBusinessResponse).then(resolvePageData)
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
  inviterPhone.value = ''
  inviteePhone.value = ''
  channel.value = ''
  pageNum.value = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header><strong>邀请管理</strong></template>
    <el-form inline>
      <el-form-item label="邀请人手机号">
        <el-input v-model="inviterPhone" clearable placeholder="请输入邀请人手机号" style="width: 180px;" />
      </el-form-item>
      <el-form-item label="被邀请人手机号">
        <el-input v-model="inviteePhone" clearable placeholder="请输入被邀请人手机号" style="width: 180px;" />
      </el-form-item>
      <el-form-item label="邀请渠道">
        <el-input v-model="channel" clearable placeholder="如：邀请链接" style="width: 160px;" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="inviterNickname" label="邀请人" min-width="120">
        <template #default="{ row }">{{ displayValue(row.inviterNickname) }}</template>
      </el-table-column>
      <el-table-column prop="inviterPhone" label="邀请人手机号" min-width="130">
        <template #default="{ row }">{{ displayValue(row.inviterPhone) }}</template>
      </el-table-column>
      <el-table-column prop="inviterInvitationCode" label="邀请码" min-width="120">
        <template #default="{ row }">{{ displayValue(row.inviterInvitationCode) }}</template>
      </el-table-column>
      <el-table-column prop="inviteeNickname" label="被邀请人" min-width="120">
        <template #default="{ row }">{{ displayValue(row.inviteeNickname) }}</template>
      </el-table-column>
      <el-table-column prop="inviteePhone" label="被邀请人手机号" min-width="130">
        <template #default="{ row }">{{ displayValue(row.inviteePhone) }}</template>
      </el-table-column>
      <el-table-column prop="channel" label="渠道" width="110" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="rewardText" label="奖励说明" min-width="120" />
      <el-table-column prop="invitedAt" label="邀请时间" min-width="170" />
    </el-table>

    <BasePagination
      v-model:page="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      @change="loadData"
    />
  </el-card>
</template>
