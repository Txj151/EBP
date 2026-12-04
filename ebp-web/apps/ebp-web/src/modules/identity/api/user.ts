import { del, get, post, put } from '@/api/transport/verbs'
import type { PageQuery, PageResult } from '@/api/contract/types'

export interface UserVO {
  id: string
  username: string
  displayName: string
  mobile: string
  email: string
  status: number
  lastLoginAt: string | null
  roleCodes: string[]
  roleNames: string[]
}

export interface RoleOption {
  id: string
  roleCode: string
  roleName: string
}

export interface UserSavePayload {
  username: string
  password?: string
  displayName: string
  mobile?: string
  email?: string
  status: number
  roleIds: string[]
}

export function pageUsers(query: PageQuery, keyword?: string): Promise<PageResult<UserVO>> {
  return get<PageResult<UserVO>>('/api/identity/users', { params: { ...query, keyword } })
}

export function createUser(payload: UserSavePayload): Promise<string> {
  return post<string>('/api/identity/users', payload)
}

export function updateUser(id: string, payload: UserSavePayload): Promise<void> {
  return put<void>(`/api/identity/users/${id}`, payload)
}

export function updateUserStatus(id: string, status: number): Promise<void> {
  return put<void>(`/api/identity/users/${id}/status`, { status })
}

export function resetUserPassword(id: string, newPassword: string): Promise<void> {
  return put<void>(`/api/identity/users/${id}/password`, { newPassword })
}

export function assignUserRoles(id: string, roleIds: string[]): Promise<void> {
  return put<void>(`/api/identity/users/${id}/roles`, { roleIds })
}

export function deleteUser(id: string): Promise<void> {
  return del<void>(`/api/identity/users/${id}`)
}

export function roleOptions(): Promise<RoleOption[]> {
  return get<RoleOption[]>('/api/identity/roles/options')
}
