import { defineStore } from 'pinia'
import { ref } from 'vue'
import { post, resolveBusinessResponse } from '@/api/http'

export const useNotifyStore = defineStore('notify', () => {
  const csUnreadCount = ref(0)
  const pendingOrderCount = ref(0)
  const pendingFeedbackCount = ref(0)
  const pendingRefundApplyCount = ref(0)
  const pendingWithdrawCount = ref(0)
  let timer = 0

  async function refresh() {
    try {
      const data = await post('admin/photo/notify/counts', {}).then(resolveBusinessResponse)
      csUnreadCount.value = Number(data?.csUnreadCount || 0)
      pendingOrderCount.value = Number(data?.pendingOrderCount || 0)
      pendingFeedbackCount.value = Number(data?.pendingFeedbackCount || 0)
      pendingRefundApplyCount.value = Number(data?.pendingRefundApplyCount || 0)
      pendingWithdrawCount.value = Number(data?.pendingWithdrawCount || 0)
    } catch {
      // ignore polling errors
    }
  }

  function startPolling(intervalMs = 30000) {
    stopPolling()
    void refresh()
    timer = window.setInterval(() => {
      void refresh()
    }, intervalMs)
  }

  function stopPolling() {
    if (timer) {
      window.clearInterval(timer)
      timer = 0
    }
  }

  function getMenuBadge(path) {
    if (path === '/business/message-list') {
      return csUnreadCount.value
    }
    if (path === '/business/photo-orders') {
      return pendingOrderCount.value
    }
    if (path === '/business/photo-feedback') {
      return pendingFeedbackCount.value
    }
    if (path === '/business/photo-refund-apply') {
      return pendingRefundApplyCount.value
    }
    if (path === '/finance/withdraw') {
      return pendingWithdrawCount.value
    }
    return 0
  }

  function getChildrenMenuBadge(children = []) {
    return children.reduce((total, child) => total + getMenuBadge(child.path), 0)
  }

  return {
    csUnreadCount,
    pendingOrderCount,
    pendingFeedbackCount,
    pendingRefundApplyCount,
    pendingWithdrawCount,
    refresh,
    startPolling,
    stopPolling,
    getMenuBadge,
    getChildrenMenuBadge,
  }
})
