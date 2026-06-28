import { request } from './client'
import type { NotificationItem } from './types'

export function listNotifications() {
  return request<NotificationItem[]>('/api/notifications')
}

export function markNotificationRead(notificationId: number) {
  return request<void>(`/api/notifications/${notificationId}/read`, {
    method: 'PATCH',
  })
}
