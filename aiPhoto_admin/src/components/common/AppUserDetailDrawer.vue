<script setup>
import { ref, watch } from 'vue'
import { getAppUserInfo } from '@/api/modules/app-user'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  userId: { type: [Number, String], default: null },
})

defineEmits(['update:modelValue'])

const loading = ref(false)
const userDetail = ref(null)

watch(
  () => [props.modelValue, props.userId],
  async ([visible, userId]) => {
    if (!visible || !userId) {
      return
    }
    loading.value = true
    userDetail.value = null
    try {
      userDetail.value = await getAppUserInfo(userId)
    } finally {
      loading.value = false
    }
  },
  { immediate: true },
)

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function formatVipFlag(value) {
  return value === 1 ? '是' : '否'
}

function formatAmount(value) {
  const amount = Number(value || 0)
  return `¥${amount.toFixed(2)}`
}
</script>

<template>
  <el-drawer :model-value="modelValue" title="用户详情" size="480px" @close="$emit('update:modelValue', false)">
    <div v-loading="loading">
      <template v-if="userDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户昵称">{{ displayValue(userDetail.userName) }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ displayValue(userDetail.phone) }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ displayValue(userDetail.statusText) }}</el-descriptions-item>
          <el-descriptions-item label="是否会员">{{ formatVipFlag(userDetail.isVip) }}</el-descriptions-item>
          <el-descriptions-item label="会员到期时间">{{ displayValue(userDetail.vipExpireTime) }}</el-descriptions-item>
          <el-descriptions-item label="钱包余额">{{ formatAmount(userDetail.walletBalance) }}</el-descriptions-item>
          <el-descriptions-item label="佣金余额">{{ formatAmount(userDetail.commissionBalance) }}</el-descriptions-item>
          <el-descriptions-item label="注册来源">{{ displayValue(userDetail.platform) }}</el-descriptions-item>
          <el-descriptions-item label="邀请码">{{ displayValue(userDetail.invitationCode) }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ displayValue(userDetail.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>
