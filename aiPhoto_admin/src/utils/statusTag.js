export const taskStatusTextMap = {
  CREATED: '已创建',
  WAITING: '排队中',
  PROCESSING: '处理中',
  SUCCESS: '成功',
  FAILED: '失败',
  CANCELED: '已取消',
}

export const reviewStatusTextMap = {
  pending_review: '待审核',
  approved: '已通过',
  rejected: '已驳回',
  hidden: '已隐藏',
}

export function formatTaskStatus(row) {
  return row?.taskStatusText || taskStatusTextMap[row?.taskStatus || row?.status] || row?.taskStatus || row?.status || '-'
}

export function getTaskStatusTagType(status) {
  if (status === 'PROCESSING') return 'primary'
  if (status === 'SUCCESS') return 'success'
  if (status === 'FAILED') return 'danger'
  if (status === 'CANCELED') return 'info'
  if (status === 'WAITING') return 'warning'
  return 'info'
}

export function formatReviewStatus(row) {
  return row?.statusText || reviewStatusTextMap[row?.status] || row?.status || '-'
}

export function getReviewStatusTagType(status) {
  if (status === 'pending_review') return 'warning'
  if (status === 'approved') return 'success'
  if (status === 'rejected') return 'danger'
  if (status === 'hidden') return 'info'
  return 'info'
}
