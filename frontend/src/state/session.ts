import type { Role } from '../api/types'

const STORAGE_KEY = 'campushub.session'
const SESSION_EVENT = 'campushub:session'

export type SessionSnapshot = {
  accessToken: string | null
  refreshToken: string | null
  userId: number | null
  role: Role | null
}

export type SaveSessionInput = {
  accessToken: string
  refreshToken: string
  userId: number
  role?: Role | null
}

const emptySession: SessionSnapshot = {
  accessToken: null,
  refreshToken: null,
  userId: null,
  role: null,
}

function canUseStorage() {
  return typeof window !== 'undefined' && typeof window.localStorage !== 'undefined'
}

function emitSessionChange() {
  if (typeof window !== 'undefined') {
    window.dispatchEvent(new Event(SESSION_EVENT))
  }
}

export function saveSession(input: SaveSessionInput) {
  if (!canUseStorage()) {
    return
  }

  const snapshot: SessionSnapshot = {
    accessToken: input.accessToken,
    refreshToken: input.refreshToken,
    userId: input.userId,
    role: input.role ?? 'USER',
  }

  localStorage.setItem(STORAGE_KEY, JSON.stringify(snapshot))
  emitSessionChange()
}

export function clearSession() {
  if (!canUseStorage()) {
    return
  }

  localStorage.removeItem(STORAGE_KEY)
  emitSessionChange()
}

export function getSessionSnapshot(): SessionSnapshot {
  if (!canUseStorage()) {
    return emptySession
  }

  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) {
    return emptySession
  }

  try {
    const parsed = JSON.parse(raw) as Partial<SessionSnapshot>
    return {
      accessToken: parsed.accessToken ?? null,
      refreshToken: parsed.refreshToken ?? null,
      userId: typeof parsed.userId === 'number' ? parsed.userId : null,
      role: parsed.role ?? null,
    }
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return emptySession
  }
}

export function getAccessToken() {
  return getSessionSnapshot().accessToken
}

export function getRefreshToken() {
  return getSessionSnapshot().refreshToken
}

export function getCurrentUserId() {
  return getSessionSnapshot().userId
}

export function onSessionChange(listener: () => void) {
  window.addEventListener(SESSION_EVENT, listener)
  window.addEventListener('storage', listener)
  return () => {
    window.removeEventListener(SESSION_EVENT, listener)
    window.removeEventListener('storage', listener)
  }
}
