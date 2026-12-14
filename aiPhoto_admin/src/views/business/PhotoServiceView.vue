<script setup>
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import CrudPage from '@/components/common/CrudPage.vue'
import ImageUpload from '@/components/common/ImageUpload.vue'

function buildServicePayload(form) {
  return {
    id: form.id,
    serviceCode: form.serviceCode,
    serviceName: form.serviceName,
    serviceDesc: form.serviceDesc,
    icon: form.icon,
    color: form.color,
    bgColor: form.bgColor || form.bg || null,
    price: form.price,
    priceText: form.priceText,
    aiPrompt: form.aiPrompt,
    status: form.status,
    sort: form.sort,
  }
}

const photoServiceApi = {
  page(data = {}) {
    return post('admin/photo/service/page', data).then(resolveBusinessResponse).then(resolvePageData)
  },
  info(id) {
    return post('admin/photo/service/info', { id }).then(resolveBusinessResponse)
  },
  save(data) {
    return post('admin/photo/service/save', buildServicePayload(data)).then(resolveBusinessResponse)
  },
  update(data) {
    return post('admin/photo/service/update', buildServicePayload(data)).then(resolveBusinessResponse)
  },
  delete(data) {
    return post('admin/photo/service/delete', data).then(resolveBusinessResponse)
  },
}

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'serviceName', label: '服务名称', minWidth: 140 },
  { prop: 'serviceCode', label: '服务编码', minWidth: 140 },
  { prop: 'icon', label: '服务图标', width: 100, type: 'image' },
  { prop: 'price', label: '价格', width: 100 },
  { prop: 'priceText', label: '价格文案', width: 100 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'sort', label: '排序', width: 80 },
]
</script>

<template>
  <CrudPage title="修复服务" :api="photoServiceApi" :columns="columns" :create-defaults="{ status: 1, sort: 1, price: 9.9 }">
    <template #form="{ form }">
      <el-form-item label="服务编码"><el-input v-model="form.serviceCode" /></el-form-item>
      <el-form-item label="服务名称"><el-input v-model="form.serviceName" /></el-form-item>
      <el-form-item label="服务描述"><el-input v-model="form.serviceDesc" type="textarea" /></el-form-item>
      <el-form-item label="服务图标">
        <ImageUpload v-model="form.icon" />
      </el-form-item>
      <el-form-item label="颜色"><el-input v-model="form.color" placeholder="旧版图标颜色，可留空" /></el-form-item>
      <el-form-item label="背景色"><el-input v-model="form.bgColor" /></el-form-item>
      <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
      <el-form-item label="价格文案"><el-input v-model="form.priceText" /></el-form-item>
      <el-form-item label="AI提示词"><el-input v-model="form.aiPrompt" type="textarea" :rows="4" /></el-form-item>
      <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
    </template>
  </CrudPage>
</template>
