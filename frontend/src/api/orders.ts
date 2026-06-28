import { buildQuery, request } from './client'
import type {
  CompletionProof,
  OrderDetail,
  PageResponse,
  ProviderTaskOrderSummary,
  RequesterTaskOrderSummary,
} from './types'

export function getOrder(orderId: string | number) {
  return request<OrderDetail>(`/api/orders/${orderId}`)
}

export function listRequesterTaskOrders(pageNum = 1, pageSize = 10) {
  return request<PageResponse<RequesterTaskOrderSummary>>(
    `/api/me/requester-tasks${buildQuery({ pageNum, pageSize })}`,
  )
}

export function listProviderTaskOrders(pageNum = 1, pageSize = 10) {
  return request<PageResponse<ProviderTaskOrderSummary>>(
    `/api/me/provider-orders${buildQuery({ pageNum, pageSize })}`,
  )
}

export function submitCompletion(orderId: string | number, payload: { proofs: CompletionProof[]; remark?: string }) {
  return request<OrderDetail>(`/api/orders/${orderId}/completion`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function confirmCompletion(
  orderId: string | number,
  payload: { approved: boolean; remark?: string; disputeReason?: string },
) {
  return request<OrderDetail>(`/api/orders/${orderId}/confirmation`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
