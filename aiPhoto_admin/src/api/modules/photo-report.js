import { post, resolveBusinessResponse } from '@/api/http'

export async function getBusinessReport() {
  return post('admin/photo/report/business', {}).then(resolveBusinessResponse)
}

export async function getBusinessTrend(params = {}) {
  return post('admin/photo/report/trend', params).then(resolveBusinessResponse)
}
