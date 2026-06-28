import { request } from './client'
import type { CreateReportPayload, CreateReviewResponse, Review } from './types'

export function createReview(orderId: string | number, payload: { revieweeId: number; rating: number; content?: string }) {
  return request<CreateReviewResponse>(`/api/orders/${orderId}/reviews`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function listUserReviews(userId: string | number) {
  return request<Review[]>(`/api/users/${userId}/reviews`)
}

export function createReport(payload: CreateReportPayload) {
  return request('/api/reports', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
