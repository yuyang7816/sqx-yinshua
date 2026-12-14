<script setup>
import CrudPage from '@/components/common/CrudPage.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { bannerApi, updateBannerStateApi } from '@/api/modules/banner'
import { showSuccess } from '@/utils/modal'

const columns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'name', label: '名称', minWidth: 140 },
  { prop: 'imageUrl', label: '图片', minWidth: 180 },
  { prop: 'classify', label: '分类', width: 100 },
  { prop: 'sort', label: '排序', width: 80 },
  { prop: 'state', label: '状态', width: 100 },
]

async function toggleState(row) {
  const state = row.state === 1 ? 2 : 1
  await updateBannerStateApi({ id: row.id, state })
  showSuccess('状态已更新')
  row.state = state
}
</script>

<template>
  <CrudPage title="轮播图" :api="bannerApi" :columns="columns" :create-defaults="{ classify: 1, sort: 1, state: 1 }">
    <template #actions="{ row }">
      <TableActionButton :type="row.state === 1 ? 'warning' : 'success'" @click="toggleState(row)">
        {{ row.state === 1 ? '隐藏' : '启用' }}
      </TableActionButton>
    </template>
    <template #form="{ form }">
      <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="图片地址"><el-input v-model="form.imageUrl" /></el-form-item>
      <el-form-item label="跳转地址"><el-input v-model="form.url" /></el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.classify">
          <el-option label="Banner图" :value="1" />
          <el-option label="金刚区" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.state">
          <el-option label="正常" :value="1" />
          <el-option label="隐藏" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
    </template>
  </CrudPage>
</template>
