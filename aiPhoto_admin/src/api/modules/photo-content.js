import { post, resolveBusinessResponse } from '@/api/http'

export function getPhotoContentApi(configCode) {
  return post('admin/photo/content/get', { configCode }).then(resolveBusinessResponse)
}

export function savePhotoContentApi(data) {
  return post('admin/photo/content/save', data).then(resolveBusinessResponse)
}

export const photoCsApi = {
  sessionPage(data = {}) {
    return post('admin/photo/cs/session/page', data).then(resolveBusinessResponse)
  },
  messagePage(data = {}) {
    return post('admin/photo/cs/message/page', data).then(resolveBusinessResponse)
  },
  sendMessage(data = {}) {
    return post('admin/photo/cs/message/send', data).then(resolveBusinessResponse)
  },
  markRead(sessionId) {
    return post('admin/photo/cs/message/read', { id: sessionId }).then(resolveBusinessResponse)
  },
}
