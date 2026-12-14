<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { withdrawalAccountApi } from '@/api/modules/withdrawal-account'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'accountName', label: '账户名称', minWidth: 140 },
  { prop: 'accountNumber', label: '账号', minWidth: 160 },
  { prop: 'type', label: '类型', width: 100 },
]
</script>

<template>
  <CrudPage title="提现账户" :api="withdrawalAccountApi" :columns="columns" :create-defaults="{ type: 1 }">
    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="账户名称"><el-input v-model="form.accountName" /></el-form-item>
      <el-form-item label="账号"><el-input v-model="form.accountNumber" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option label="支付宝" :value="1" />
          <el-option label="微信" :value="2" />
        </el-select>
      </el-form-item>
    </template>
  </CrudPage>
</template>
