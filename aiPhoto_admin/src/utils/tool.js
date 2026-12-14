export function getUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const random = (Math.random() * 16) | 0
    const value = c === 'x' ? random : (random & 0x3) | 0x8
    return value.toString(16)
  })
}

export function getApiBaseUrl() {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || 'https://aixcadmin.xianmaxiong.com/sqx_fast/'
  return baseUrl.endsWith('/') ? baseUrl : `${baseUrl}/`
}

export function resolveImageUrl(url) {
  if (!url) {
    return ''
  }
  if (/^https?:\/\//.test(url) || url.startsWith('data:') || url.startsWith('blob:')) {
    return url
  }
  const baseUrl = getApiBaseUrl().replace(/\/$/, '')
  if (url.startsWith('/')) {
    if (url.startsWith('/sqx_fast/')) {
      const origin = new URL(`${baseUrl}/`)
      return `${origin.origin}${url}`
    }
    return `${baseUrl}${url}`
  }
  return `${baseUrl}/${url}`
}

export function getCaptchaUrl(uuid) {
  return `${getApiBaseUrl()}captcha.jpg?uuid=${uuid}`
}

export function isAuth(key) {
  const permissions = JSON.parse(window.sessionStorage.getItem('permissions') || '[]')
  if (permissions.indexOf(key) !== -1) return true
  // 兼容旧菜单权限标识
  const legacyMap = {
    'sys:config:list': 'allocationList:list',
    'sys:config:update': 'allocationList:update',
    'sys:config:save': 'allocationList:update',
    'sys:config:delete': 'allocationList:update',
    'sys:user:list': 'sys:user:list',
  }
  const legacy = legacyMap[key]
  return legacy ? permissions.indexOf(legacy) !== -1 : false
}

export function setPermissions(permissions = []) {
  window.sessionStorage.setItem('permissions', JSON.stringify(permissions))
}

export function clearPermissions() {
  window.sessionStorage.removeItem('permissions')
}

export function clearAuthCache() {
  window.sessionStorage.removeItem('admin-auth')
  clearPermissions()
}

const routePathMap = {
  home: '/dashboard',
  dashboard: '/dashboard',
  user: '/system/admins',
  role: '/system/roles',
  menu: '/system/menus',
  dict: '/system/dicts',
  log: '/system/logs',
  sysLog: '/system/logs',
  permission: '/system/permissions',
  perms: '/system/permissions',
  'sys/user': '/system/admins',
  'sys/role': '/system/roles',
  'sys/menu': '/system/menus',
  'sys/dict': '/system/dicts',
  'sys/config': '/system-configs',
  'sys/log': '/system/logs',
  userList: '/users',
  photoService: '/business/photo-services',
  photoTask: '/business/photo-tasks',
  photoRecord: '/business/photo-records',
  photoPrint: '/business/photo-print',
  photoInviteManage: '/business/photo-invite',
  photoOrder: '/business/photo-orders',
  photoRefundApply: '/business/photo-refund-apply',
  photoReview: '/business/photo-reviews',
  photoCase: '/business/photo-cases',
  photoContent: '/business/photo-content',
  photoMessageList: '/business/message-list',
  photoFeedback: '/business/photo-feedback',
  vipPlan: '/business/vip-plans',
  vipRights: '/business/vip-rights',
  vipOrder: '/business/vip-orders',
  smsTemplate: '/system/sms-templates',
  allocationList: '/system-configs',
  common: '/system-configs',
  financeWithdraw: '/finance/withdraw',
  userWallet: '/finance/user-wallet',
  userWalletTransaction: '/finance/wallet-transaction',
  withdrawRecord: '/finance/withdraw',
}

export function mapMenuUrlToPath(url) {
  const key = String(url || '').trim()
  return routePathMap[key] || ''
}

export function buildMissingPagePath(menuUrl = '', title = '') {
  const query = new URLSearchParams({
    menuUrl,
    title,
  })
  return `/404?${query.toString()}`
}

function isGarbledMenuName(name = '') {
  const text = String(name).trim()
  return !text || /^[?？]+$/.test(text)
}

export function normalizeMenuTree(menuList = []) {
  return menuList
    .map((item) => ({
      id: item.menuId,
      title: item.name,
      icon: item.icon,
      type: item.type,
      perms: item.perms || '',
      path: item.type === 1 ? mapMenuUrlToPath(item.url) || buildMissingPagePath(item.url, item.name) : '',
      children: normalizeMenuTree(item.list || []),
    }))
    .filter((item) => item.type !== 2 && !isGarbledMenuName(item.title))
}
