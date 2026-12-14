<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import {
  getSystemConfigListApi,
  refreshSystemConfigApi,
  saveSystemConfigApi,
  updateSystemConfigApi,
} from '@/api/modules/system-config'
import { validateForm } from '@/utils/form'
import { showSuccess } from '@/utils/modal'
import { isAuth } from '@/utils/tool'

const BOOLEAN_CONFIG_KEYS = ['aiphoto_balance_pay_enabled', 'aiphoto_user_wallet_enabled', 'sys_mp_login_enabled']

const SECRET_CONFIG_KEYS = [
  'aiphoto_aliyun_express_appcode',
  'pay_ali_public_key',
  'pay_ali_private_key',
]

const TAB_ORDER = ['switch', 'sys', 'file', 'sms', 'pay', 'wechat', 'email', 'map', 'ai', 'logistics', 'other']

const CONFIG_KEY_LABELS = {
  aiphoto_balance_pay_enabled: '是否展示余额支付',
  aiphoto_user_wallet_enabled: '是否展示用户钱包',
  sys_mp_login_enabled: '是否开启公众号登录',
  aiphoto_aliyun_express_appcode: '阿里云快递查询 AppCode',
  aiphoto_aliyun_express_api_url: '阿里云快递查询接口地址',
  pay_ali_appid: '支付宝 AppId',
  pay_ali_public_key: '支付宝公钥',
  pay_ali_private_key: '支付宝应用私钥',
  pay_ali_mode: '支付宝支付模式',
  pay_ali_sandbox: '支付宝沙箱模式',
  pay_ali_app_cert_path: '应用公钥证书路径',
  pay_ali_alipay_public_cert_path: '支付宝公钥证书路径',
  pay_ali_root_cert_path: '支付宝根证书路径',
}

const loading = ref(false)
const dialogVisible = ref(false)
const dialogLoading = ref(false)
const formRef = ref()
const groups = ref([])
const activeTab = ref('')
const tableData = ref([])
const editingId = ref(null)
const tabInitialized = ref(false)

const canManageConfig = computed(() => isAuth('sys:config:update') || isAuth('sys:config:list'))
const canCreateConfig = computed(() => isAuth('sys:config:save') || isAuth('sys:config:list'))
const isBooleanConfig = computed(() => BOOLEAN_CONFIG_KEYS.includes(form.paramKey))
const booleanConfigValue = computed({
  get() {
    return ['1', 'true', 'yes'].includes(String(form.paramValue || '').trim().toLowerCase())
  },
  set(value) {
    form.paramValue = value ? '1' : '0'
  },
})

const booleanConfigTip = computed(() => {
  if (form.paramKey === 'aiphoto_user_wallet_enabled') {
    return '关闭后，用户端不展示我的钱包入口，且不可使用余额支付'
  }
  if (form.paramKey === 'aiphoto_balance_pay_enabled') {
    return '关闭后，用户端支付时不展示余额支付选项（需先开启用户钱包）'
  }
  if (form.paramKey === 'sys_mp_login_enabled') {
    return '关闭后，用户端微信公众号环境不展示微信登录和微信支付，仅支持手机号密码登录'
  }
  return ''
})

const form = reactive({
  id: null,
  paramKey: '',
  paramValue: '',
  status: '1',
  remark: '',
  paramType: '',
  paramTypeDesc: '',
})

const rules = {
  paramKey: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  paramValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
}

function formatConfigKey(row) {
  return CONFIG_KEY_LABELS[row.paramKey] || row.paramKey
}

function maskSecretValue(value) {
  const text = String(value || '').trim()
  if (!text) {
    return ''
  }
  if (text.length <= 8) {
    return '****'
  }
  return `${text.slice(0, 4)}****${text.slice(-4)}`
}

function formatConfigValue(row) {
  if (row.paramKey === 'aiphoto_balance_pay_enabled' || row.paramKey === 'aiphoto_user_wallet_enabled' || row.paramKey === 'sys_mp_login_enabled') {
    return ['1', 'true', 'yes'].includes(String(row.paramValue || '').trim().toLowerCase()) ? '开启' : '关闭'
  }
  if (row.paramKey === 'pay_ali_mode') {
    return String(row.paramValue) === '2' ? '证书模式' : '公钥模式'
  }
  if (row.paramKey === 'pay_ali_sandbox') {
    return String(row.paramValue) === '1' ? '开启' : '关闭'
  }
  if (SECRET_CONFIG_KEYS.includes(row.paramKey)) {
    return maskSecretValue(row.paramValue)
  }
  return row.paramValue
}

function syncTableData() {
  tableData.value = groups.value.find((item) => item.paramType === activeTab.value)?.list || []
}

function sortGroups(list) {
  return [...list].sort((a, b) => {
    const indexA = TAB_ORDER.indexOf(a.paramType)
    const indexB = TAB_ORDER.indexOf(b.paramType)
    const orderA = indexA === -1 ? TAB_ORDER.length : indexA
    const orderB = indexB === -1 ? TAB_ORDER.length : indexB
    if (orderA !== orderB) {
      return orderA - orderB
    }
    return String(a.paramTypeDesc || a.paramType).localeCompare(String(b.paramTypeDesc || b.paramType), 'zh-CN')
  })
}

function resolveDefaultTab(list) {
  const switchGroup = list.find((item) => item.paramType === 'switch')
  return switchGroup?.paramType || list[0]?.paramType || ''
}

async function loadData() {
  loading.value = true
  try {
    const data = await getSystemConfigListApi()
    groups.value = sortGroups((data || []).map((item) => ({
      paramType: item.paramType,
      paramTypeDesc: item.paramTypeDesc || item.paramType,
      list: item.sysConfigEntityList || [],
    })))
    if (!tabInitialized.value) {
      activeTab.value = resolveDefaultTab(groups.value)
      tabInitialized.value = true
    } else if (!groups.value.some((item) => item.paramType === activeTab.value)) {
      activeTab.value = resolveDefaultTab(groups.value)
    }
    syncTableData()
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  syncTableData()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    id: null,
    paramKey: '',
    paramValue: '',
    status: '1',
    remark: '',
    paramType: activeTab.value,
    paramTypeDesc: groups.value.find((item) => item.paramType === activeTab.value)?.paramTypeDesc || '',
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    id: row.id,
    paramKey: row.paramKey,
    paramValue: row.paramValue,
    status: row.status || '1',
    remark: row.remark || '',
    paramType: row.paramType || activeTab.value,
    paramTypeDesc: row.paramTypeDesc,
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  dialogLoading.value = true
  try {
    if (editingId.value) await updateSystemConfigApi({ ...form })
    else await saveSystemConfigApi({ ...form })
    showSuccess(editingId.value ? '配置已更新' : '配置已新增')
    dialogVisible.value = false
    await loadData()
  } finally {
    dialogLoading.value = false
  }
}

async function handleRefresh() {
  await refreshSystemConfigApi()
  showSuccess('配置缓存已刷新')
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>系统配置</strong>
        <el-space>
          <el-button v-if="canCreateConfig" type="primary" @click="openCreate">新增配置</el-button>
          <el-button v-if="canManageConfig" @click="handleRefresh">刷新缓存</el-button>
        </el-space>
      </div>
    </template>
    <el-tabs v-if="groups.length" v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane v-for="item in groups" :key="item.paramType" :label="item.paramTypeDesc" :name="item.paramType">
        <el-table v-loading="loading" :data="tableData" border>
          <el-table-column prop="paramKey" label="配置键" min-width="200">
            <template #default="{ row }">
              {{ formatConfigKey(row) }}
            </template>
          </el-table-column>
          <el-table-column prop="paramValue" label="配置值" min-width="320" show-overflow-tooltip>
            <template #default="{ row }">
              {{ formatConfigValue(row) }}
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === '1' ? 'success' : 'info'">{{ row.status === '1' ? '启用' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <div class="table-action-group">
                <TableActionButton v-if="canManageConfig" type="primary" @click="openEdit(row)">编辑</TableActionButton>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    <el-empty v-else description="暂无配置数据" />
    <AppDialog
      v-model="dialogVisible"
      :title="editingId ? '编辑配置' : '新增配置'"
      :loading="dialogLoading"
      width="640px"
      @confirm="handleSubmit"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="配置键" prop="paramKey">
          <el-input v-model="form.paramKey" :readonly="Boolean(editingId)" />
        </el-form-item>
        <el-form-item label="配置值" prop="paramValue">
          <template v-if="isBooleanConfig">
            <div class="boolean-config-row">
              <el-switch v-model="booleanConfigValue" active-text="开启" inactive-text="关闭" />
              <span class="boolean-config-tip">{{ booleanConfigTip }}</span>
            </div>
          </template>
          <el-input v-else v-model="form.paramValue" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
    </AppDialog>
  </el-card>
</template>

<style scoped>
.boolean-config-row {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.boolean-config-tip {
  font-size: 13px;
  color: #909399;
  line-height: 1.6;
}
</style>
