import { get, post, resolveBusinessResponse } from '@/api/http'

async function safeCount(request, pickTotal) {
  try {
    const data = await request()
    return pickTotal(data)
  } catch {
    return 0
  }
}

function pickPageTotal(data) {
  const page = data?.page || data || {}
  return Number(page.totalCount || page.total || 0)
}

export async function getDashboardStats() {
  const [adminTotal, roleTotal, menuTotal, dictTotal, logTotal, appUserTotal] = await Promise.all([
    safeCount(
      () => get('/sys/user/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => get('/sys/role/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => get('/sys/menu/list').then((result) => {
        if (Array.isArray(result)) return result
        if (Array.isArray(result?.data)) return result.data
        return resolveBusinessResponse(result)
      }),
      (data) => (Array.isArray(data) ? data.length : 0),
    ),
    safeCount(
      () => get('sys/dict/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => get('/sys/log/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      pickPageTotal,
    ),
    safeCount(
      () => post('admin/base/user/list', { page: 1, limit: 1 }).then(resolveBusinessResponse),
      (data) => Number(data?.total ?? data?.totalCount ?? 0),
    ),
  ])

  return {
    adminTotal,
    roleTotal,
    menuTotal,
    dictTotal,
    logTotal,
    appUserTotal,
  }
}
