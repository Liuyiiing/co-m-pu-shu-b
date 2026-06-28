export const roleLabels: Record<string, string> = {
  USER: '普通用户',
  ADMIN: '管理员',
}

export const auditStatusLabels: Record<string, string> = {
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已驳回',
}

export const reportStatusLabels: Record<string, string> = {
  PENDING: '待处理',
  RESOLVED: '已处理',
  REJECTED: '已驳回',
}

export const reportTargetTypeLabels: Record<string, string> = {
  TASK: '任务',
  REVIEW: '评价',
  USER: '用户',
  ORDER: '订单',
  REPORT: '举报',
}
