import { getAppUserInfo } from '@/api/modules/app-user'

export const TRANSACTION_TYPE_TEXT = {
  1: '充值',
  2: '消费',
  3: '退款',
  4: '提现',
  5: '系统调整',
  6: '退保证金',
}

export const DIRECTION_TEXT = {
  1: '收入',
  2: '支出',
}

export const TRANSACTION_STATUS_TEXT = {
  1: '待处理',
  2: '已完成',
  3: '已取消',
  4: '失败',
}

export function formatTransactionType(row) {
  return row?.transactionTypeText || TRANSACTION_TYPE_TEXT[row?.transactionType] || '-'
}

export function formatDirection(row) {
  return row?.directionText || DIRECTION_TEXT[row?.direction] || '-'
}

export function formatTransactionStatus(row) {
  return row?.statusText || TRANSACTION_STATUS_TEXT[row?.status] || '-'
}

export function formatUserName(row) {
  const name = row?.userName || row?.userEntity?.userName
  if (name) {
    return name
  }
  return row?.userPhone || row?.userEntity?.phone || '-'
}

export function formatUserPhone(row) {
  const name = row?.userName || row?.userEntity?.userName
  const phone = row?.userPhone || row?.userEntity?.phone
  if (name) {
    return phone || '-'
  }
  return phone ? '' : '-'
}

export async function enrichRowsWithUserInfo(rows = []) {
  const userIds = [...new Set(rows.map((row) => row.userId).filter(Boolean))]
  if (!userIds.length) {
    return rows
  }

  const userMap = new Map()
  await Promise.all(
    userIds.map(async (userId) => {
      try {
        const user = await getAppUserInfo(userId)
        userMap.set(userId, user)
      } catch {
        // ignore single user load failure
      }
    }),
  )

  return rows.map((row) => {
    const user = userMap.get(row.userId)
    return {
      ...row,
      userName: row.userName || user?.userName || '',
      userPhone: row.userPhone || user?.phone || '',
    }
  })
}
