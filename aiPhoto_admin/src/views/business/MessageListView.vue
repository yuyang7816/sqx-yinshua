<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import BasePagination from '@/components/common/BasePagination.vue'
import TableActionButton from '@/components/common/TableActionButton.vue'
import { photoCsApi } from '@/api/modules/photo-content'
import { getAppUserInfo } from '@/api/modules/app-user'
import { resolvePageData } from '@/api/admin'
import { resolveImageUrl } from '@/utils/tool'
import { showSuccess } from '@/utils/modal'
import { useNotifyStore } from '@/stores/notify'

const notifyStore = useNotifyStore()

const csLoading = ref(false)
const csSessions = ref([])
const csTotal = ref(0)
const csPageNum = ref(1)
const csPageSize = ref(10)
const activeSession = ref(null)
const chatMessages = ref([])
const chatLoading = ref(false)
const replyText = ref('')
const userVisible = ref(false)
const userLoading = ref(false)
const userDetail = ref(null)

function displayValue(value) {
  return value === null || value === undefined || value === '' ? '-' : value
}

function formatVipFlag(value) {
  return value === 1 ? '是' : '否'
}

async function loadCsSessions() {
  csLoading.value = true
  try {
    const data = await photoCsApi.sessionPage({ page: csPageNum.value, limit: csPageSize.value })
    const pageData = resolvePageData(data)
    csSessions.value = pageData.list || []
    csTotal.value = pageData.total || 0
    if (activeSession.value && !csSessions.value.find(item => item.id === activeSession.value.id)) {
      activeSession.value = csSessions.value[0] || null
    }
    if (!activeSession.value && csSessions.value.length) {
      activeSession.value = csSessions.value[0]
    }
    if (activeSession.value) {
      await loadChatMessages()
    } else {
      chatMessages.value = []
    }
  } finally {
    csLoading.value = false
  }
}

async function loadChatMessages() {
  if (!activeSession.value?.id) {
    chatMessages.value = []
    return
  }
  chatLoading.value = true
  try {
    await photoCsApi.markRead(activeSession.value.id)
    const data = await photoCsApi.messagePage({
      sessionId: activeSession.value.id,
      page: 1,
      limit: 200,
    })
    const pageData = resolvePageData(data)
    chatMessages.value = pageData.list || []
    await notifyStore.refresh()
  } finally {
    chatLoading.value = false
  }
}

async function selectSession(row) {
  activeSession.value = row
  await loadChatMessages()
}

async function sendReply() {
  if (!activeSession.value?.id || !replyText.value.trim()) {
    return
  }
  await photoCsApi.sendMessage({
    sessionId: activeSession.value.id,
    content: replyText.value.trim(),
  })
  replyText.value = ''
  showSuccess('回复成功')
  await loadCsSessions()
  await notifyStore.refresh()
}

async function openUserDetail(row) {
  if (!row?.userId) {
    return
  }
  userVisible.value = true
  userLoading.value = true
  userDetail.value = null
  try {
    userDetail.value = await getAppUserInfo(row.userId)
  } finally {
    userLoading.value = false
  }
}

function resolveChatAvatar(url) {
  return resolveImageUrl(url) || ''
}

let pollTimer = 0

onMounted(() => {
  loadCsSessions()
  pollTimer = window.setInterval(() => {
    void loadCsSessions()
  }, 30000)
})

onBeforeUnmount(() => {
  if (pollTimer) {
    window.clearInterval(pollTimer)
    pollTimer = 0
  }
  notifyStore.refresh()
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <strong>消息列表</strong>
    </template>

    <el-row :gutter="16">
      <el-col :span="10">
        <el-table v-loading="csLoading" :data="csSessions" border highlight-current-row @row-click="selectSession">
          <el-table-column prop="userName" label="用户" min-width="100" />
          <el-table-column prop="userPhone" label="手机号" min-width="120" />
          <el-table-column prop="lastMessage" label="最后消息" min-width="160" show-overflow-tooltip />
          <el-table-column prop="adminUnread" label="未读" width="70">
            <template #default="{ row }">
              <el-badge v-if="row.adminUnread > 0" :value="row.adminUnread" :max="99" />
              <span v-else>0</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <div class="table-action-group">
                <TableActionButton type="primary" @click.stop="openUserDetail(row)">用户详情</TableActionButton>
              </div>
            </template>
          </el-table-column>
        </el-table>
        <BasePagination
          :current-page="csPageNum"
          :page-size="csPageSize"
          :total="csTotal"
          @update:current-page="csPageNum = $event; loadCsSessions()"
          @update:page-size="csPageSize = $event; csPageNum = 1; loadCsSessions()"
        />
      </el-col>
      <el-col :span="14">
        <el-card v-if="activeSession" shadow="never">
          <template #header>
            <div class="chat-header">
              <strong>{{ activeSession.userName || '用户' }} {{ activeSession.userPhone || '' }}</strong>
              <el-button type="primary" link @click="openUserDetail(activeSession)">查看用户详情</el-button>
            </div>
          </template>
          <div v-loading="chatLoading" class="chat-panel">
            <div v-for="item in chatMessages" :key="item.id" class="chat-item" :class="item.senderType">
              <div class="chat-row">
                <el-avatar v-if="item.senderType === 'user'" :size="36" :src="resolveChatAvatar(item.senderAvatar)">
                  {{ (item.senderName || '用户').slice(0, 1) }}
                </el-avatar>
                <div class="chat-body">
                  <div class="chat-name">{{ item.senderName || (item.senderType === 'admin' ? '在线客服' : '用户') }}</div>
                  <div class="chat-bubble">{{ item.content }}</div>
                  <div class="chat-time">{{ item.createTime }}</div>
                </div>
                <el-avatar v-if="item.senderType === 'admin'" :size="36" :src="resolveChatAvatar(item.senderAvatar)">
                  {{ (item.senderName || '客服').slice(0, 1) }}
                </el-avatar>
              </div>
            </div>
            <el-empty v-if="!chatMessages.length" description="暂无消息" />
          </div>
          <div class="chat-reply">
            <el-input v-model="replyText" type="textarea" :rows="3" placeholder="输入回复内容" />
            <el-button type="primary" style="margin-top: 12px;" @click="sendReply">发送回复</el-button>
          </div>
        </el-card>
        <el-empty v-else description="请选择左侧会话" />
      </el-col>
    </el-row>
  </el-card>

  <el-drawer v-model="userVisible" title="用户详情" size="480px">
    <div v-loading="userLoading">
      <template v-if="userDetail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ userDetail.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户昵称">{{ displayValue(userDetail.userName) }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ displayValue(userDetail.phone) }}</el-descriptions-item>
          <el-descriptions-item label="账号状态">{{ displayValue(userDetail.statusText) }}</el-descriptions-item>
          <el-descriptions-item label="是否会员">{{ formatVipFlag(userDetail.isVip) }}</el-descriptions-item>
          <el-descriptions-item label="会员到期时间">{{ displayValue(userDetail.vipExpireTime) }}</el-descriptions-item>
          <el-descriptions-item label="剩余奖励次数">{{ displayValue(userDetail.rewardTimes) }}</el-descriptions-item>
          <el-descriptions-item label="注册来源">{{ displayValue(userDetail.platform) }}</el-descriptions-item>
          <el-descriptions-item label="邀请码">{{ displayValue(userDetail.invitationCode) }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ displayValue(userDetail.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </div>
  </el-drawer>
</template>

<style scoped>
.page-card {
  margin-bottom: 16px;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.chat-panel {
  min-height: 360px;
  max-height: 480px;
  overflow-y: auto;
  padding: 8px 0;
}

.chat-item {
  margin-bottom: 16px;
}

.chat-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.chat-item.user .chat-row {
  justify-content: flex-start;
}

.chat-item.admin .chat-row {
  justify-content: flex-end;
}

.chat-body {
  display: flex;
  flex-direction: column;
  max-width: 80%;
}

.chat-item.user .chat-body {
  align-items: flex-start;
}

.chat-item.admin .chat-body {
  align-items: flex-end;
}

.chat-name {
  margin-bottom: 4px;
  font-size: 12px;
  color: #909399;
}

.chat-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  background: #f5f7fa;
  line-height: 1.6;
  word-break: break-word;
}

.chat-item.admin .chat-bubble {
  background: #ecf5ff;
}

.chat-time {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
