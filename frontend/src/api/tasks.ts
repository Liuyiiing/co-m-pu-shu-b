import { buildQuery, request } from './client'
import type {
  AcceptTaskResponse,
  CreateTaskPayload,
  CreateTaskResponse,
  PageResponse,
  TaskDetail,
  TaskStatus,
  TaskSummary,
} from './types'

export type TaskFilters = {
  keyword?: string
  category?: string
  status?: TaskStatus | ''
  pageNum?: number
  pageSize?: number
}

export function listTasks(filters: TaskFilters = {}) {
  return request<PageResponse<TaskSummary>>(
    `/api/tasks${buildQuery({
      keyword: filters.keyword,
      category: filters.category,
      status: filters.status,
      pageNum: filters.pageNum ?? 1,
      pageSize: filters.pageSize ?? 10,
    })}`,
  )
}

export function createTask(payload: CreateTaskPayload) {
  return request<CreateTaskResponse>('/api/tasks', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function getTask(taskId: string | number) {
  return request<TaskDetail>(`/api/tasks/${taskId}`)
}

export function acceptTask(taskId: string | number) {
  return request<AcceptTaskResponse>(`/api/tasks/${taskId}/accept`, {
    method: 'POST',
  })
}
