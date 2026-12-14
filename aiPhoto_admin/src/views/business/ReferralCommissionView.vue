<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import { referralCommissionApi } from '@/api/modules/referral-commission'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'userId', label: '用户ID', width: 100 },
  { prop: 'orderId', label: '订单ID', width: 100 },
  { prop: 'amount', label: '佣金', width: 100 },
  { prop: 'rate', label: '比例', width: 80 },
  { prop: 'type', label: '类型', width: 100 },
  { prop: 'createTime', label: '创建时间', minWidth: 180 },
]
</script>

<template>
  <CrudPage
    title="分销佣金"
    :api="referralCommissionApi"
    :columns="columns"
    :create-defaults="{ amount: 0, rate: 0, type: 1, direction: 1 }"
  >
    <template #form="{ form }">
      <el-form-item label="用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
      <el-form-item label="订单ID"><el-input-number v-model="form.orderId" :min="0" /></el-form-item>
      <el-form-item label="佣金金额"><el-input-number v-model="form.amount" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="佣金比例"><el-input-number v-model="form.rate" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.type">
          <el-option label="提现" :value="0" />
          <el-option label="订单佣金" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="方向">
        <el-select v-model="form.direction">
          <el-option label="收入" :value="1" />
          <el-option label="支出" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>
