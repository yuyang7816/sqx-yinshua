<script setup>
import { ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import useCrudPage from '@/composables/useCrudPage.js'
import { validateForm } from '@/utils/form'
import { resolveImageUrl } from '@/utils/tool'

const props = defineProps({
  title: { type: String, required: true },
  api: { type: Object, required: true },
  columns: { type: Array, required: true },
  idKey: { type: String, default: 'id' },
  createDefaults: { type: Object, default: () => ({}) },
  showCreate: { type: Boolean, default: true },
})

const formRef = ref()
const {
  loading,
  dialogVisible,
  dialogLoading,
  tableData,
  total,
  pageNum,
  pageSize,
  editingId,
  form,
  loadData,
  openCreate,
  openEdit,
  submitForm,
  removeRow,
} = useCrudPage(props.api, { idKey: props.idKey })

function handleCreate() {
  openCreate({ ...props.createDefaults })
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  await submitForm()
}

defineExpose({ loadData })
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>{{ title }}</strong>
        <el-button v-if="showCreate" type="primary" @click="handleCreate">新增</el-button>
      </div>
    </template>
    <slot name="toolbar" :load-data="loadData" />
    <el-table v-loading="loading" :data="tableData" stripe class="admin-table">
      <el-table-column
        v-for="column in columns"
        :key="column.prop || column.label"
        v-bind="column"
      >
        <template v-if="column.type === 'image'" #default="{ row }">
          <el-image
            v-if="row[column.prop]"
            :src="resolveImageUrl(row[column.prop])"
            fit="cover"
            :style="column.imageStyle || 'width: 48px; height: 48px; border-radius: 8px;'"
            :preview-src-list="[resolveImageUrl(row[column.prop])]"
            preview-teleported
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <slot name="actions" :row="row" :open-edit="() => openEdit(row)" :remove-row="() => removeRow(row)" />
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
    <AppDialog v-model="dialogVisible" :title="editingId ? `编辑${title}` : `新增${title}`" :loading="dialogLoading" @confirm="handleSubmit">
      <el-form ref="formRef" :model="form" label-width="110px">
        <slot name="form" :form="form" :editing-id="editingId" />
      </el-form>
    </AppDialog>
  </el-card>
</template>
