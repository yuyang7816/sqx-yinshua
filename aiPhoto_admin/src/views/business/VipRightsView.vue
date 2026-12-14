<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'
import { vipRightsApi } from '@/api/modules/vip-rights'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: '权益名称', minWidth: 140 },
  { prop: 'img', label: '图标', width: 100, type: 'image' },
  { prop: 'sort', label: '排序', width: 80 },
]
</script>

<template>
  <CrudPage title="会员权益" :api="vipRightsApi" :columns="columns" :create-defaults="{ sort: 1 }">
    <template #form="{ form }">
      <el-form-item label="权益名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="图标">
        <ImageUpload v-model="form.img" />
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>
