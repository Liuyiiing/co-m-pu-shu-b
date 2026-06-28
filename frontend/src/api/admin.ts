import { buildQuery, request } from './client'
import type {
  AdminDisputeSummary,
  AdminReportSummary,
  AdminTaskSummary,
  AuditStatus,
  PageResponse,
  ReportStatus,
} from './types'

export function listAdminTasks(params: { auditStatus?: AuditStatus | ''; keyword?: string; pageNum?: number; pageSize?: number } = {}) {
  return request<PageResponse<AdminTaskSummary>>(
    `/api/admin/tasks${buildQuery({
      auditStatus: params.auditStatus,
      keyword: params.keyword,
      pageNum: params.pageNum ?? 1,
      pageSize: params.pageSize ?? 20,
    })}`,
  )
}

export function auditTask(taskId: number | string, payload: { auditStatus: AuditStatus; remark?: string }) {
  return request<void>(`/api/admin/tasks/${taskId}/audit`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function listAdminDisputes(pageNum = 1, pageSize = 20) {
  return request<PageResponse<AdminDisputeSummary>>(`/api/admin/disputes${buildQuery({ pageNum, pageSize })}`)
}

export function resolveDispute(orderId: number | string, payload: { providerAtFault: boolean; resolution: string }) {
  return request<void>(`/api/admin/disputes/${orderId}/resolve`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function listAdminReports(params: { reportStatus?: ReportStatus | ''; pageNum?: number; pageSize?: number } = {}) {
  return request<PageResponse<AdminReportSummary>>(
    `/api/admin/reports${buildQuery({
      reportStatus: params.reportStatus,
      pageNum: params.pageNum ?? 1,
      pageSize: params.pageSize ?? 20,
    })}`,
  )
}

export function handleAdminReport(reportId: number | string, payload: { reportStatus: ReportStatus; handleResult?: string }) {
  return request(`/api/admin/reports/${reportId}/handle`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
