export type ApiResponse<T> = {
  code: string
  message: string
  data: T
  requestId: string
}

export type PageResponse<T> = {
  total: number
  pageNum: number
  pageSize: number
  records: T[]
}

export type Role = 'USER' | 'ADMIN'
export type TaskStatus = 'PENDING_AUDIT' | 'OPEN' | 'IN_PROGRESS' | 'PENDING_CONFIRM' | 'COMPLETED' | 'CANCELLED' | 'DISPUTED'
export type OrderStatus = 'ACCEPTED' | 'PENDING_CONFIRM' | 'COMPLETED' | 'CANCELLED' | 'DISPUTED'
export type AuditStatus = 'PENDING' | 'APPROVED' | 'REJECTED'
export type ProofType = 'IMAGE' | 'TEXT' | 'FILE'
export type ReportTargetType = 'TASK' | 'REVIEW' | 'USER'
export type RelatedResourceType = 'TASK' | 'ORDER' | 'REVIEW' | 'REPORT' | 'USER'

export type LoginResponse = {
  userId: number
  role: Role
  accessToken: string
  expiresIn: number
  refreshToken: string
  refreshExpiresIn: number
}

export type RegisterResponse = {
  userId: number
  studentNo: string
  nickname: string
  role: Role
}

export type CurrentUser = {
  userId: number
  studentNo: string
  nickname: string
  college?: string | null
  role: Role
  campusVerified?: boolean | null
  creditScore?: number | null
  phoneMasked?: string | null
  completedTaskCount?: number | null
  positiveReviewCount?: number | null
  negativeReviewCount?: number | null
}

export type TaskSummary = {
  taskId: number
  title: string
  category: string
  reward: number | string
  businessStatus: TaskStatus
  requesterNickname?: string | null
}

export type TaskDetail = {
  taskId: number
  requesterId: number
  title: string
  description: string
  category: string
  location?: string | null
  expectedTime?: string | null
  reward: number | string
  businessStatus: TaskStatus
  auditStatus?: AuditStatus | null
}

export type CreateTaskPayload = {
  title: string
  description: string
  category: string
  location?: string
  expectedTime?: string | null
  reward: number
}

export type CreateTaskResponse = {
  taskId: number
  businessStatus: TaskStatus
}

export type AcceptTaskResponse = {
  orderId: number
  taskId: number
  orderStatus: OrderStatus
  taskStatus: TaskStatus
}

export type CompletionProof = {
  proofType: ProofType
  storageUrl?: string | null
  contentText?: string | null
}

export type TaskStatusLog = {
  fromStatus?: TaskStatus | null
  toStatus: TaskStatus
  actionType: string
  createdAt?: string | null
}

export type OrderDetail = {
  orderId: number
  taskId: number
  requesterId: number
  providerId: number
  orderStatus: OrderStatus
  taskStatus: TaskStatus
  completionProofs: CompletionProof[]
  statusLogs: TaskStatusLog[]
}

export type RequesterTaskOrderSummary = {
  taskId: number
  orderId?: number | null
  title: string
  category: string
  reward: number | string
  taskStatus: TaskStatus
  orderStatus?: OrderStatus | null
  providerId?: number | null
  providerNickname?: string | null
  expectedTime?: string | null
  acceptedAt?: string | null
  updatedAt?: string | null
}

export type ProviderTaskOrderSummary = {
  taskId: number
  orderId: number
  title: string
  category: string
  reward: number | string
  taskStatus: TaskStatus
  orderStatus: OrderStatus
  requesterId: number
  requesterNickname?: string | null
  location?: string | null
  expectedTime?: string | null
  acceptedAt?: string | null
  updatedAt?: string | null
}

export type Review = {
  reviewId: number
  orderId: number
  reviewerId: number
  revieweeId: number
  rating: number
  content?: string | null
  createdAt?: string | null
}

export type CreateReviewResponse = {
  reviewId: number
  orderId: number
  rating: number
}

export type NotificationItem = {
  notificationId: number
  notificationType: string
  title: string
  content: string
  relatedType?: RelatedResourceType | null
  relatedId?: number | null
  isRead: boolean
  createdAt?: string | null
}

export type CreateReportPayload = {
  targetType: ReportTargetType
  targetId: number
  reasonType: string
  reasonDetail?: string
}

export type AdminTaskSummary = {
  taskId: number
  requesterId: number
  requesterNickname?: string | null
  title: string
  category: string
  reward: number | string
  businessStatus: TaskStatus
  auditStatus: AuditStatus
  createdAt?: string | null
}

export type AdminReportSummary = {
  reportId: number
  reporterId: number
  targetType: ReportTargetType
  targetId: number
  reasonType: string
  reasonDetail?: string | null
  reportStatus: ReportStatus
  handleResult?: string | null
  createdAt?: string | null
  handledAt?: string | null
}

export type ReportStatus = 'PENDING' | 'RESOLVED' | 'REJECTED'

export type AdminDisputeSummary = {
  orderId: number
  taskId: number
  taskTitle: string
  reward: number | string
  taskStatus: TaskStatus
  orderStatus: OrderStatus
  requesterId: number
  requesterNickname?: string | null
  providerId: number
  providerNickname?: string | null
  disputeReason?: string | null
  updatedAt?: string | null
  completionProofs: CompletionProof[]
}
