<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { vipPlanApi } from '@/api/modules/vip-plan'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: '套餐名称', minWidth: 140 },
  { prop: 'month', label: '月数', width: 80 },
  { prop: 'amount', label: '价格', width: 100 },
  { prop: 'originalAmount', label: '原价', width: 100 },
  { prop: 'sort', label: '排序', width: 80 },
]
</script>

<template>
  <CrudPage title="会员套餐" :api="vipPlanApi" :columns="columns" :create-defaults="{ month: 1, amount: 0, originalAmount: 0, sort: 1 }">
    <template #form="{ form }">
      <el-form-item label="套餐名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="月数"><el-input-number v-model="form.month" :min="1" /></el-form-item>
      <el-form-item label="价格"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="原价"><el-input-number v-model="form.originalAmount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>
