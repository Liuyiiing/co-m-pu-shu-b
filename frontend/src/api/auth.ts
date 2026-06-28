import { request } from './client'
import type { CurrentUser, LoginResponse, RegisterResponse, Role } from './types'

export type LoginPayload = {
  studentNo: string
  password: string
  role: Role
}

export type RegisterPayload = LoginPayload & {
  nickname: string
  college?: string
  phone?: string
}

export function login(payload: LoginPayload) {
  return request<LoginResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function register(payload: RegisterPayload) {
  return request<RegisterResponse>('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export function fetchCurrentUser() {
  return request<CurrentUser>('/api/users/me')
}
