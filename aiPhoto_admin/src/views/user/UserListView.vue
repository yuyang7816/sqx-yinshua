<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppDialog from '@/components/common/AppDialog.vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import {
  adjustAppUserRewardApi,
  adjustAppUserVipApi,
  adjustAppUserWalletApi,
  deleteAppUserApi,
  getAppUserInfo,
  getAppUserByInviteCode,
  getAppUserPage,
  updateAppUserApi,
} from '@/api/modules/app-user'
import { validateForm } from '@/utils/form'
import { confirmAction, showError, showSuccess } from '@/utils/modal'
import { resolveImageUrl } from '@/utils/tool'

const loading = ref(false)
const manageVisible = ref(false)
const manageLoading = ref(false)
const vipDialogVisible = ref(false)
const vipDialogLoading = ref(false)
const walletDialogVisible = ref(false)
const walletDialogLoading = ref(false)
const inviterVisible = ref(false)
const inviterLoading = ref(false)
const inviterDetail = ref(null)
const formRef = ref()
const vipFormRef = ref()
const walletFormRef = ref()
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const currentUser = ref(null)

const filters = reactive({
  username: '',
  phone: '',
  status: '',
  invitationCode: '',
  superiorInvitationCode: '',
})

const form = reactive(createEmptyForm())

const vipForm = reactive({
  userId: null,
  days: 30,
  adjustType: 'gift',
})

const walletForm = reactive({
  userId: null,
  amount: 0,
  adjustType: 'gift',
})

const rules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
}

const vipRules = {
  days: [{ required: true, message: '请输入调整天数', trigger: 'blur' }],
}

const walletRules = {
  amount: [{ required: true, message: '请输入调整金额', trigger: 'blur' }],
}

function createEmptyForm() {
  return {
    userId: null,
    userName: '',
    phone: '',
    avatar: '',
    status: 1,
    userType: 1,
    isVip: 0,
    vipExpireTime: '',
    platform: '',
    sysPhone: '',
    cid: '',
    maOpenId: '',
    mpOpenId: '',
    appleId: '',
    invitationCode: '',
    superiorInvitationCode: '',
    walletBalance: 0,
    walletId: null,
    rewardTimes: 0,
    inviteCount: 0,
    totalRewardTimes: 0,
    commissionBalance: 0,
    inviteFriends: [],
    vipActive: false,
    vipStatusText: '',
    statusText: '',
    userTypeText: '',
    sysPhoneText: '',
    createTime: '',
    updateTime: '',
  }
}

function formatVipFlag(row) {
  if (row.isVip === 1 && row.vipExpireTime && new Date(row.vipExpireTime).getTime() <= Date.now()) {
    return '已过期'
  }
  return row.isVip === 1 ? '是' : '否'
}

function formatWallet(value) {
  const amount = Number(value || 0)
  return `¥${amount.toFixed(2)}`
}

function formatCommission(value) {
  const amount = Number(value || 0)
  return `¥${amount.toFixed(2)}`
}

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function fillForm(data) {
  Object.assign(form, createEmptyForm(), {
    userId: data.userId,
    userName: data.userName || '',
    phone: data.phone || '',
    avatar: data.avatar || '',
    status: data.status ?? 1,
    userType: data.userType ?? 1,
    isVip: data.isVip ?? 0,
    vipExpireTime: data.vipExpireTime || '',
    platform: data.platform || '',
    sysPhone: data.sysPhone ?? '',
    cid: data.cid || '',
    maOpenId: data.maOpenId || '',
    mpOpenId: data.mpOpenId || '',
    appleId: data.appleId || '',
    invitationCode: data.invitationCode || '',
    superiorInvitationCode: data.superiorInvitationCode || '',
    walletBalance: data.walletBalance ?? 0,
    walletId: data.walletId ?? null,
    rewardTimes: data.rewardTimes ?? 0,
    inviteCount: data.inviteCount ?? 0,
    totalRewardTimes: data.totalRewardTimes ?? 0,
    commissionBalance: data.commissionBalance ?? 0,
    inviteFriends: Array.isArray(data.inviteFriends) ? data.inviteFriends : [],
    vipActive: !!data.vipActive,
    vipStatusText: data.vipStatusText || '',
    statusText: data.statusText || '',
    userTypeText: data.userTypeText || '',
    sysPhoneText: data.sysPhoneText || '',
    createTime: data.createTime || '',
    updateTime: data.updateTime || '',
  })
}

async function loadData() {
  loading.value = true
  try {
    const data = await getAppUserPage({
      page: pageNum.value,
      limit: pageSize.value,
      username: filters.username || undefined,
      phone: filters.phone || undefined,
      invitationCode: filters.invitationCode || undefined,
      superiorInvitationCode: filters.superiorInvitationCode || undefined,
      status: filters.status === '' ? undefined : Number(filters.status),
    })
    tableData.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handleReset() {
  Object.assign(filters, {
    username: '',
    phone: '',
    status: '',
    invitationCode: '',
    superiorInvitationCode: '',
  })
  pageNum.value = 1
  loadData()
}

async function openInviterDetail(inviteCode) {
  if (!inviteCode) {
    return
  }
  inviterVisible.value = true
  inviterLoading.value = true
  inviterDetail.value = null
  try {
    inviterDetail.value = await getAppUserByInviteCode(inviteCode)
  } catch (error) {
    showError(error?.msg || error?.message || '未找到邀请人信息')
    inviterVisible.value = false
  } finally {
    inviterLoading.value = false
  }
}

async function loadUserDetail(userId) {
  return getAppUserInfo(userId)
}

async function openManage(row) {
  manageVisible.value = true
  manageLoading.value = true
  currentUser.value = row
  try {
    const data = await loadUserDetail(row.userId)
    currentUser.value = data
    fillForm(data)
  } catch (error) {
    showError(error?.msg || error?.message || '加载用户信息失败')
    manageVisible.value = false
  } finally {
    manageLoading.value = false
  }
}

async function refreshManageIfOpen(userId) {
  if (manageVisible.value && form.userId === userId) {
    manageLoading.value = true
    try {
      const data = await loadUserDetail(userId)
      currentUser.value = data
      fillForm(data)
    } finally {
      manageLoading.value = false
    }
  }
}

async function handleSubmit() {
  const valid = await validateForm(formRef)
  if (!valid) return
  manageLoading.value = true
  try {
    const payload = {
      userId: form.userId,
      userName: form.userName,
      phone: form.phone,
      avatar: form.avatar,
      status: form.status,
      userType: form.userType,
      isVip: form.isVip,
      vipExpireTime: form.vipExpireTime || null,
      platform: form.platform,
      sysPhone: form.sysPhone === '' ? null : Number(form.sysPhone),
      cid: form.cid,
      maOpenId: form.maOpenId,
      mpOpenId: form.mpOpenId,
      appleId: form.appleId,
      invitationCode: form.invitationCode,
      superiorInvitationCode: form.superiorInvitationCode,
    }
    await updateAppUserApi(payload)
    showSuccess('用户信息已更新')
    await loadData()
    await refreshManageIfOpen(form.userId)
  } finally {
    manageLoading.value = false
  }
}

function openVipAdjust(adjustType) {
  if (!form.userId) return
  vipForm.userId = form.userId
  vipForm.days = 30
  vipForm.adjustType = adjustType
  vipDialogVisible.value = true
}

async function handleVipAdjust() {
  const valid = await validateForm(vipFormRef)
  if (!valid) return
  vipDialogLoading.value = true
  try {
    await adjustAppUserVipApi({
      userId: vipForm.userId,
      days: Number(vipForm.days),
      adjustType: vipForm.adjustType,
    })
    showSuccess(vipForm.adjustType === 'gift' ? '会员时长赠送成功' : '会员时长减少成功')
    vipDialogVisible.value = false
    await loadData()
    await refreshManageIfOpen(vipForm.userId)
  } finally {
    vipDialogLoading.value = false
  }
}

function openWalletAdjust(adjustType) {
  if (!form.userId) return
  walletForm.userId = form.userId
  walletForm.amount = 0
  walletForm.adjustType = adjustType
  walletDialogVisible.value = true
}

async function handleWalletAdjust() {
  const valid = await validateForm(walletFormRef)
  if (!valid) return
  if (Number(walletForm.amount) <= 0) {
    showError('调整金额必须大于 0')
    return
  }
  walletDialogLoading.value = true
  try {
    await adjustAppUserWalletApi({
      userId: walletForm.userId,
      amount: Number(walletForm.amount),
      adjustType: walletForm.adjustType,
    })
    showSuccess(walletForm.adjustType === 'gift' ? '钱包余额增加成功' : '钱包余额减少成功')
    walletDialogVisible.value = false
    await loadData()
    await refreshManageIfOpen(walletForm.userId)
  } finally {
    walletDialogLoading.value = false
  }
}

async function handleSaveReward() {
  if (!form.userId) return
  manageLoading.value = true
  try {
    await adjustAppUserRewardApi({
      userId: form.userId,
      rewardTimes: Number(form.rewardTimes || 0),
    })
    showSuccess('免费保存次数已更新')
    await loadData()
    await refreshManageIfOpen(form.userId)
  } finally {
    manageLoading.value = false
  }
}

async function handleDelete(row) {
  await confirmAction(`确认删除用户“${row.userName || row.phone}”吗？`)
  await deleteAppUserApi({ userId: row.userId })
  showSuccess('用户已删除')
  if (manageVisible.value && form.userId === row.userId) {
    manageVisible.value = false
  }
  loadData()
}

onMounted(loadData)
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="card-header">
        <strong>C端用户</strong>
      </div>
    </template>
    <el-form :inline="true" class="search-grid">
      <el-form-item label="用户名">
        <el-input v-model="filters.username" clearable placeholder="用户名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="filters.phone" clearable placeholder="手机号" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" clearable placeholder="全部">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="本人邀请码">
        <el-input v-model="filters.invitationCode" clearable placeholder="本人邀请码" />
      </el-form-item>
      <el-form-item label="注册邀请码">
        <el-input v-model="filters.superiorInvitationCode" clearable placeholder="注册邀请码" />
      </el-form-item>
      <el-form-item>
        <el-space>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-space>
      </el-form-item>
    </el-form>
    <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="userId" label="ID" min-width="80" />
      <el-table-column prop="userName" label="用户名" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column label="钱包余额" min-width="110">
        <template #default="{ row }">{{ formatWallet(row.walletBalance) }}</template>
      </el-table-column>
      <el-table-column label="会员" min-width="90">
        <template #default="{ row }">{{ formatVipFlag(row) }}</template>
      </el-table-column>
      <el-table-column label="免费保存" min-width="100">
        <template #default="{ row }">{{ displayValue(row.rewardTimes) }}</template>
      </el-table-column>
      <el-table-column label="本人邀请码" min-width="130">
        <template #default="{ row }">{{ displayValue(row.invitationCode) }}</template>
      </el-table-column>
      <el-table-column label="注册邀请码" min-width="130">
        <template #default="{ row }">
          <el-button
            v-if="row.superiorInvitationCode"
            link
            type="primary"
            @click.stop="openInviterDetail(row.superiorInvitationCode)"
          >
            {{ row.superiorInvitationCode }}
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="vipExpireTime" label="会员到期时间" min-width="170">
        <template #default="{ row }">{{ displayValue(row.vipExpireTime) }}</template>
      </el-table-column>
      <el-table-column prop="platform" label="注册来源" min-width="110">
        <template #default="{ row }">{{ displayValue(row.platform) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{ row }">
          <div class="table-action-group">
            <TableActionButton type="primary" @click="openManage(row)">管理</TableActionButton>
            <TableActionButton type="danger" @click="handleDelete(row)">删除</TableActionButton>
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
  </el-card>

  <el-drawer v-model="manageVisible" title="用户管理" size="760px">
    <div v-loading="manageLoading" class="manage-drawer">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="112px">
        <div class="section-title">基础信息</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户ID">
              <el-input v-model="form.userId" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户名" prop="userName">
              <el-input v-model="form.userName" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账号状态">
              <el-select v-model="form.status">
                <el-option label="正常" :value="1" />
                <el-option label="禁用" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户类型">
              <el-select v-model="form.userType">
                <el-option label="普通用户" :value="1" />
                <el-option label="VIP用户" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="注册来源">
              <el-input v-model="form.platform" placeholder="app / 小程序 / 公众号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机类型">
              <el-select v-model="form.sysPhone" clearable placeholder="未设置">
                <el-option label="安卓" :value="1" />
                <el-option label="iOS" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="头像">
              <el-avatar v-if="form.avatar" :size="72" :src="resolveImageUrl(form.avatar)" />
              <el-avatar v-else :size="72">{{ (form.userName || '用户').slice(0, 1) }}</el-avatar>
            </el-form-item>
          </el-col>
        </el-row>

        <div class="section-title">会员信息</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="是否会员">
              <el-select v-model="form.isVip">
                <el-option label="否" :value="0" />
                <el-option label="是" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="会员状态">
              <el-input :model-value="form.vipStatusText || (form.vipActive ? '会员有效' : '非会员')" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="会员到期时间">
              <el-date-picker
                v-model="form.vipExpireTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="选择到期时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <div class="inline-actions">
          <el-button type="success" @click="openVipAdjust('gift')">赠送会员时长</el-button>
          <el-button type="warning" @click="openVipAdjust('reduce')">减少会员时长</el-button>
        </div>

        <div class="section-title">资金信息</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="钱包ID">
              <el-input :model-value="displayValue(form.walletId)" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="钱包余额">
              <el-input :model-value="formatWallet(form.walletBalance)" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="佣金余额">
              <el-input :model-value="formatCommission(form.commissionBalance)" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <div class="inline-actions">
          <el-button type="success" @click="openWalletAdjust('gift')">增加余额</el-button>
          <el-button type="warning" @click="openWalletAdjust('reduce')">减少余额</el-button>
        </div>

        <div class="section-title">邀请信息</div>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="累计邀请">
              <el-input :model-value="displayValue(form.inviteCount)" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="剩余次数">
              <el-input-number v-model="form.rewardTimes" :min="0" :max="9999" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="累计奖励">
              <el-input :model-value="displayValue(form.totalRewardTimes)" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <div class="inline-actions">
          <el-button type="primary" @click="handleSaveReward">保存免费次数</el-button>
        </div>

        <div class="section-title">账号绑定</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="小程序OpenId">
              <el-input v-model="form.maOpenId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公众号OpenId">
              <el-input v-model="form.mpOpenId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Apple ID">
              <el-input v-model="form.appleId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="推送CID">
              <el-input v-model="form.cid" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="本人邀请码">
              <el-input v-model="form.invitationCode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="注册邀请码">
              <el-input v-model="form.superiorInvitationCode" readonly />
            </el-form-item>
          </el-col>
        </el-row>

        <div class="section-title">系统信息</div>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="创建时间">
              <el-input v-model="form.createTime" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="更新时间">
              <el-input v-model="form.updateTime" disabled />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <div class="drawer-footer">
        <el-button @click="manageVisible = false">取消</el-button>
        <el-button type="primary" :loading="manageLoading" @click="handleSubmit">保存用户信息</el-button>
      </div>
    </div>
  </el-drawer>

  <AppDialog
    v-model="vipDialogVisible"
    :title="vipForm.adjustType === 'gift' ? '赠送会员时长' : '减少会员时长'"
    :loading="vipDialogLoading"
    @confirm="handleVipAdjust"
  >
    <el-form ref="vipFormRef" :model="vipForm" :rules="vipRules" label-width="96px">
      <el-form-item label="用户">
        <span>{{ currentUser?.userName || currentUser?.phone || currentUser?.userId }}</span>
      </el-form-item>
      <el-form-item label="当前到期">
        <span>{{ displayValue(currentUser?.vipExpireTime) }}</span>
      </el-form-item>
      <el-form-item label="调整天数" prop="days">
        <el-input-number v-model="vipForm.days" :min="1" :max="3650" />
      </el-form-item>
    </el-form>
  </AppDialog>

  <AppDialog
    v-model="walletDialogVisible"
    :title="walletForm.adjustType === 'gift' ? '增加钱包余额' : '减少钱包余额'"
    :loading="walletDialogLoading"
    @confirm="handleWalletAdjust"
  >
    <el-form ref="walletFormRef" :model="walletForm" :rules="walletRules" label-width="96px">
      <el-form-item label="用户">
        <span>{{ currentUser?.userName || currentUser?.phone || currentUser?.userId }}</span>
      </el-form-item>
      <el-form-item label="当前余额">
        <span>{{ formatWallet(form.walletBalance) }}</span>
      </el-form-item>
      <el-form-item label="调整金额" prop="amount">
        <el-input-number v-model="walletForm.amount" :min="0.01" :precision="2" :step="1" />
      </el-form-item>
    </el-form>
  </AppDialog>

  <el-drawer v-model="inviterVisible" title="邀请人信息" size="640px">
    <div v-loading="inviterLoading">
      <template v-if="inviterDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">{{ displayValue(inviterDetail.userId) }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ displayValue(inviterDetail.userName) }}</el-descriptions-item>
          <el-descriptions-item label="头像">
            <el-avatar v-if="inviterDetail.avatar" :size="48" :src="resolveImageUrl(inviterDetail.avatar)" />
            <el-avatar v-else :size="48">{{ (inviterDetail.userName || '用户').slice(0, 1) }}</el-avatar>
          </el-descriptions-item>
          <el-descriptions-item label="手机号">{{ displayValue(inviterDetail.phone) }}</el-descriptions-item>
          <el-descriptions-item label="本人邀请码">{{ displayValue(inviterDetail.invitationCode) }}</el-descriptions-item>
          <el-descriptions-item label="钱包余额">{{ formatWallet(inviterDetail.walletBalance) }}</el-descriptions-item>
          <el-descriptions-item label="佣金余额">{{ formatCommission(inviterDetail.commissionBalance) }}</el-descriptions-item>
          <el-descriptions-item label="累计邀请">{{ displayValue(inviterDetail.inviteCount) }}</el-descriptions-item>
          <el-descriptions-item label="剩余次数">{{ displayValue(inviterDetail.rewardTimes) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>

<style scoped>
.page-card {
  margin-bottom: 16px;
}

.manage-drawer {
  padding-bottom: 72px;
}

.section-title {
  margin: 8px 0 16px;
  font-size: 15px;
  font-weight: 700;
  color: #303133;
}

.inline-actions {
  display: flex;
  gap: 12px;
  margin: 0 0 20px 112px;
}

.drawer-footer {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #ebeef5;
}
</style>
