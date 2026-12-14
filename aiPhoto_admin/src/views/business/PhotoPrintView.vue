<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { post, resolveBusinessResponse } from '@/api/http'
import { resolvePageData } from '@/api/admin'
import { confirmAction, showSuccess } from '@/utils/modal'
import CrudPage from '@/components/common/CrudPage.vue'

const activeTab = ref('size')
const skuCrudRef = ref()
const generateSkuLoading = ref(false)
const settingForm = reactive({
  shippingFee: 0,
  freeShippingAmount: 0,
  includeSave: 1,
  promoText: '',
})
const settingLoading = ref(false)
const sizeOptions = ref([])
const paperOptions = ref([])

const sizeApi = {
  page(data = {}) {
    return post('admin/photo/print/size/page', data).then(resolveBusinessResponse).then(resolvePageData)
  },
  info(id) {
    return post('admin/photo/print/size/info', { id }).then(resolveBusinessResponse)
  },
  save(data) {
    return post('admin/photo/print/size/save', data).then(resolveBusinessResponse)
  },
  update(data) {
    return post('admin/photo/print/size/update', data).then(resolveBusinessResponse)
  },
  delete(data) {
    return post('admin/photo/print/size/delete', data).then(resolveBusinessResponse)
  },
}

const paperApi = {
  page(data = {}) {
    return post('admin/photo/print/paper/page', data).then(resolveBusinessResponse).then(resolvePageData)
  },
  info(id) {
    return post('admin/photo/print/paper/info', { id }).then(resolveBusinessResponse)
  },
  save(data) {
    return post('admin/photo/print/paper/save', data).then(resolveBusinessResponse)
  },
  update(data) {
    return post('admin/photo/print/paper/update', data).then(resolveBusinessResponse)
  },
  delete(data) {
    return post('admin/photo/print/paper/delete', data).then(resolveBusinessResponse)
  },
}

const skuApi = {
  page(data = {}) {
    return post('admin/photo/print/sku/page', data).then(resolveBusinessResponse).then(resolvePageData)
  },
  info(id) {
    return post('admin/photo/print/sku/info', { id }).then(resolveBusinessResponse)
  },
  save(data) {
    return post('admin/photo/print/sku/save', data).then(resolveBusinessResponse)
  },
  update(data) {
    return post('admin/photo/print/sku/update', data).then(resolveBusinessResponse)
  },
  delete(data) {
    return post('admin/photo/print/sku/delete', data).then(resolveBusinessResponse)
  },
}

const addonApi = {
  page(data = {}) {
    return post('admin/photo/print/addon/page', data).then(resolveBusinessResponse).then(resolvePageData)
  },
  info(id) {
    return post('admin/photo/print/addon/info', { id }).then(resolveBusinessResponse)
  },
  save(data) {
    return post('admin/photo/print/addon/save', data).then(resolveBusinessResponse)
  },
  update(data) {
    return post('admin/photo/print/addon/update', data).then(resolveBusinessResponse)
  },
  delete(data) {
    return post('admin/photo/print/addon/delete', data).then(resolveBusinessResponse)
  },
}

const sizeColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'sizeCode', label: '尺寸编码', width: 120 },
  { prop: 'sizeName', label: '尺寸名称', width: 100 },
  { prop: 'description', label: '说明', minWidth: 160 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'sort', label: '排序', width: 80 },
]

const paperColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'paperCode', label: '相纸编码', width: 120 },
  { prop: 'paperName', label: '相纸名称', minWidth: 140 },
  { prop: 'description', label: '说明', minWidth: 160 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'sort', label: '排序', width: 80 },
]

const skuColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'skuName', label: '规格名称', minWidth: 160 },
  { prop: 'printSize', label: '尺寸', width: 90 },
  { prop: 'paperType', label: '相纸', width: 120 },
  { prop: 'price', label: '单价', width: 90 },
  { prop: 'vipPrice', label: '会员价', width: 90 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'sort', label: '排序', width: 80 },
]

const addonColumns = [
  { prop: 'id', label: 'ID', width: 80 },
  { prop: 'addonName', label: '增值项', minWidth: 140 },
  { prop: 'price', label: '单价', width: 90 },
  { prop: 'vipPrice', label: '会员价', width: 90 },
  { prop: 'chargeTypeText', label: '计费', width: 90 },
  { prop: 'defaultSelected', label: '默认勾选', width: 90 },
  { prop: 'status', label: '状态', width: 80 },
  { prop: 'sort', label: '排序', width: 80 },
]

function findSizeName(sizeId) {
  return sizeOptions.value.find(item => item.id === sizeId)?.sizeName || ''
}

function findPaperName(paperId) {
  return paperOptions.value.find(item => item.id === paperId)?.paperName || ''
}

function syncSkuPreview(form) {
  const sizeName = findSizeName(form.printSizeId)
  const paperName = findPaperName(form.paperTypeId)
  if (sizeName && paperName) {
    form.skuName = `${sizeName}${paperName}冲印`
  }
}

async function loadDictOptions() {
  const [sizeRes, paperRes] = await Promise.all([
    sizeApi.page({ page: 1, limit: 200 }),
    paperApi.page({ page: 1, limit: 200 }),
  ])
  sizeOptions.value = sizeRes.list || []
  paperOptions.value = paperRes.list || []
}

async function loadSetting() {
  settingLoading.value = true
  try {
    const data = await post('admin/photo/print/setting/info', {}).then(resolveBusinessResponse)
    settingForm.shippingFee = data?.shippingFee ?? 0
    settingForm.freeShippingAmount = data?.freeShippingAmount ?? 0
    settingForm.includeSave = data?.includeSave ?? 1
    settingForm.promoText = data?.promoText || ''
  } finally {
    settingLoading.value = false
  }
}

async function saveSetting() {
  settingLoading.value = true
  try {
    await post('admin/photo/print/setting/save', { ...settingForm }).then(resolveBusinessResponse)
    ElMessage.success('冲印全局配置已保存')
  } finally {
    settingLoading.value = false
  }
}

async function generateAllSkus(loadData) {
  await confirmAction('将根据全部冲印尺寸和相纸类型生成缺失规格，已存在的组合不会覆盖。是否继续？')
  generateSkuLoading.value = true
  try {
    const data = await post('admin/photo/print/sku/generateAll', {}).then(resolveBusinessResponse)
    showSuccess(`已生成 ${data.createdCount || 0} 条规格，跳过 ${data.skippedCount || 0} 条已存在组合`)
    await loadDictOptions()
    if (typeof loadData === 'function') {
      await loadData()
    } else {
      await skuCrudRef.value?.loadData?.()
    }
  } finally {
    generateSkuLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadSetting(), loadDictOptions()])
})
</script>

<template>
  <div class="photo-print-view">
    <el-tabs v-model="activeTab" @tab-change="loadDictOptions">
      <el-tab-pane label="冲印尺寸" name="size">
        <CrudPage
          title="冲印尺寸"
          :api="sizeApi"
          :columns="sizeColumns"
          :create-defaults="{ status: 1, sort: 1 }"
        >
          <template #form="{ form }">
            <el-form-item label="尺寸编码"><el-input v-model="form.sizeCode" placeholder="如 size_6" /></el-form-item>
            <el-form-item label="尺寸名称"><el-input v-model="form.sizeName" placeholder="如 6寸" /></el-form-item>
            <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
            <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
          </template>
        </CrudPage>
      </el-tab-pane>

      <el-tab-pane label="相纸类型" name="paper">
        <CrudPage
          title="相纸类型"
          :api="paperApi"
          :columns="paperColumns"
          :create-defaults="{ status: 1, sort: 1 }"
        >
          <template #form="{ form }">
            <el-form-item label="相纸编码"><el-input v-model="form.paperCode" placeholder="如 velvet" /></el-form-item>
            <el-form-item label="相纸名称"><el-input v-model="form.paperName" placeholder="如 绒面相纸" /></el-form-item>
            <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
            <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
          </template>
        </CrudPage>
      </el-tab-pane>

      <el-tab-pane label="冲印规格" name="sku">
        <CrudPage
          ref="skuCrudRef"
          title="冲印规格"
          :api="skuApi"
          :columns="skuColumns"
          :create-defaults="{ status: 1, sort: 1, price: 19.9 }"
        >
          <template #toolbar="{ loadData }">
            <div class="sku-toolbar">
              <el-button type="primary" plain :loading="generateSkuLoading" @click="generateAllSkus(loadData)">
                一键生成全部规格
              </el-button>
              <span class="form-tip">按「尺寸 × 相纸」补齐缺失规格，已有组合不会被覆盖，生成后仍可编辑价格等内容。</span>
            </div>
          </template>
          <template #form="{ form }">
            <el-form-item label="冲印尺寸" required>
              <el-select v-model="form.printSizeId" placeholder="请选择尺寸" style="width: 100%;" @change="syncSkuPreview(form)">
                <el-option v-for="item in sizeOptions" :key="item.id" :label="item.sizeName" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="相纸类型" required>
              <el-select v-model="form.paperTypeId" placeholder="请选择相纸类型" style="width: 100%;" @change="syncSkuPreview(form)">
                <el-option v-for="item in paperOptions" :key="item.id" :label="item.paperName" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="规格名称"><el-input v-model="form.skuName" placeholder="留空将自动生成" /></el-form-item>
            <el-form-item label="规格编码"><el-input v-model="form.skuCode" placeholder="留空将自动生成" /></el-form-item>
            <el-form-item label="单价"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
            <el-form-item label="会员价"><el-input-number v-model="form.vipPrice" :min="0" :precision="2" /></el-form-item>
            <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
            <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
          </template>
        </CrudPage>
      </el-tab-pane>

      <el-tab-pane label="增值选项" name="addon">
        <CrudPage
          title="冲印增值项"
          :api="addonApi"
          :columns="addonColumns"
          :create-defaults="{ status: 1, sort: 1, price: 5, chargeType: 'quantity', defaultSelected: 0 }"
        >
          <template #form="{ form }">
            <el-form-item label="增值项编码"><el-input v-model="form.addonCode" /></el-form-item>
            <el-form-item label="增值项名称"><el-input v-model="form.addonName" /></el-form-item>
            <el-form-item label="单价"><el-input-number v-model="form.price" :min="0" :precision="2" /></el-form-item>
            <el-form-item label="会员价"><el-input-number v-model="form.vipPrice" :min="0" :precision="2" /></el-form-item>
            <el-form-item label="计费方式">
              <el-select v-model="form.chargeType">
                <el-option label="按张" value="quantity" />
                <el-option label="按单" value="order" />
              </el-select>
            </el-form-item>
            <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
            <el-form-item label="默认勾选"><el-switch v-model="form.defaultSelected" :active-value="1" :inactive-value="0" /></el-form-item>
            <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
            <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
          </template>
        </CrudPage>
      </el-tab-pane>

      <el-tab-pane label="全局配置" name="setting">
        <el-card shadow="never">
          <template #header>冲印全局配置</template>
          <el-form label-width="140px" style="max-width: 640px;">
            <el-form-item label="运费">
              <el-input-number v-model="settingForm.shippingFee" :min="0" :precision="2" />
            </el-form-item>
            <el-form-item label="包邮门槛">
              <el-input-number v-model="settingForm.freeShippingAmount" :min="0" :precision="2" />
              <div class="form-tip">商品金额达到该值免运费，0 表示不启用包邮规则</div>
            </el-form-item>
            <el-form-item label="冲印赠送保存">
              <el-switch v-model="settingForm.includeSave" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="权益文案">
              <el-input v-model="settingForm.promoText" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="settingLoading" @click="saveSetting">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.photo-print-view {
  padding: 0 4px;
}

.form-tip {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
}

.sku-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
}

.sku-toolbar .form-tip {
  margin-top: 0;
}
</style>
