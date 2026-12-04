import { del, get, post, put } from '@/api/transport/verbs'
import type { PageQuery, PageResult } from '@/api/contract/types'

export interface RoleVO {
  id: string
  roleCode: string
  roleName: string
  dataScope: number
  status: number
  remark: string
}

export interface RoleSavePayload {
  roleCode: string
  roleName: string
  dataScope: number
  status: number
  remark: string
}

export interface PermissionVO {
  permissionCode: string
  permissionName: string
  resourceType: number
  parentCode: string
  sortNo: number
}

export function pageRoles(query: PageQuery, keyword?: string): Promise<PageResult<RoleVO>> {
  return get<PageResult<RoleVO>>('/api/identity/roles', { params: { ...query, keyword } })
}

export function createRole(payload: RoleSavePayload): Promise<string> {
  return post<string>('/api/identity/roles', payload)
}

export function updateRole(id: string, payload: RoleSavePayload): Promise<void> {
  return put<void>(`/api/identity/roles/${id}`, payload)
}

export function deleteRole(id: string): Promise<void> {
  return del<void>(`/api/identity/roles/${id}`)
}

export function rolePermissionCodes(id: string): Promise<string[]> {
  return get<string[]>(`/api/identity/roles/${id}/permissions`)
}

export function replaceRolePermissions(id: string, permissionCodes: string[]): Promise<void> {
  return put<void>(`/api/identity/roles/${id}/permissions`, { permissionCodes })
}
