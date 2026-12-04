import { get, post } from '@/api/transport/verbs'
import type { Id } from '@/api/contract/types'

export interface LoginPayload {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string | null
  userId: Id
  displayName: string
  tenantId: Id
  permissions: string[]
  roles: string[]
}

export interface CurrentUserResult {
  id: Id
  username: string
  displayName: string
  tenantId: Id
  permissions: string[]
  roles: string[]
}

export interface RefreshPayload {
  refreshToken: string
}

export function loginApi(payload: LoginPayload): Promise<LoginResult> {
  return post<LoginResult>('/api/identity/auth/login', payload, {}, { silent: true })
}

export function refreshTokenApi(payload: RefreshPayload): Promise<LoginResult> {
  return post<LoginResult>('/api/identity/auth/refresh', payload)
}

export function logoutApi(payload: RefreshPayload | null): Promise<void> {
  return post<void>('/api/identity/auth/logout', payload ?? {}, {}, { silent: true })
}

export function currentUserApi(): Promise<CurrentUserResult> {
  return get<CurrentUserResult>('/api/identity/auth/me', {}, { silent: true })
}
