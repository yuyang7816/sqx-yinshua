<script setup>
import { ref } from 'vue'
import CrudPage from '@/components/common/CrudPage.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { confirmWithdrawRecordApi, withdrawRecordApi } from '@/api/modules/withdraw-record'
import { showSuccess } from '@/utils/modal'

const crudRef = ref()

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'amount', label: '金额', width: 100 },
  { prop: 'actualAmount', label: '到账金额', width: 100 },
  { prop: 'accountType', label: '账户类型', width: 100 },
  { prop: 'status', label: '状态', width: 100 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]

async function confirmRow(row) {
  await confirmWithdrawRecordApi({ id: row.id })
  showSuccess('提现已确认')
  crudRef.value?.loadData()
}
</script>

<template>
  <CrudPage
    ref="crudRef"
    title="提现记录"
    :api="withdrawRecordApi"
    :columns="columns"
    :create-defaults="{ amount: 0, status: 1, accountType: 1 }"
  >
    <template #actions="{ row }">
      <TableActionButton v-if="row.status === 1" type="success" @click="confirmRow(row)">确认</TableActionButton>
    </template>
    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="账户类型">
        <el-select v-model="form.accountType">
          <el-option label="微信" :value="1" />
          <el-option label="支付宝" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option label="发起提现" :value="1" />
          <el-option label="提现成功" :value="2" />
          <el-option label="拒绝提现" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="拒绝理由"><el-input v-model="form.reason" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>
