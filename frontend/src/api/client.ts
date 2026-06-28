import type { ApiResponse } from './types'
import { clearSession, getAccessToken } from '../state/session'

export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)

  if (!(init.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json')
  }

  const token = getAccessToken()
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  const response = await fetch(path, { ...init, headers })
  const body = (await response.json()) as ApiResponse<T>

  if (!response.ok || body.code !== 'SUCCESS') {
    if (response.status === 401) {
      clearSession()
    }
    throw new Error(body.message || '请求失败')
  }

  return body.data
}

export function buildQuery(params: Record<string, string | number | undefined | null>) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.set(key, String(value))
    }
  })
  const query = search.toString()
  return query ? `?${query}` : ''
}
