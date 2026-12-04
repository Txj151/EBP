import { del, get, post, put } from '@/api/transport/verbs'
import type { PageQuery, PageResult } from '@/api/contract/types'
import type { TenantVO } from '../types'

export interface TenantCreatePayload {
  tenantCode: string
  tenantName: string
  contactName?: string
  contactPhone?: string
}

export interface TenantUpdatePayload {
  tenantName: string
  contactName?: string
  contactPhone?: string
}

export function pageTenants(query: PageQuery, keyword?: string): Promise<PageResult<TenantVO>> {
  return get<PageResult<TenantVO>>('/api/tenants', { params: { ...query, keyword } })
}

export function getTenant(id: string): Promise<TenantVO> {
  return get<TenantVO>(`/api/tenants/${id}`)
}

export function tenantOptions(): Promise<Array<{ id: string; name: string }>> {
  return get<Array<{ id: string; name: string }>>('/api/tenants/options')
}

export function createTenant(payload: TenantCreatePayload): Promise<string> {
  return post<string>('/api/tenants', payload)
}

export function updateTenant(id: string, payload: TenantUpdatePayload): Promise<void> {
  return put<void>(`/api/tenants/${id}`, payload)
}

export function updateTenantStatus(id: string, status: number): Promise<void> {
  return put<void>(`/api/tenants/${id}/status`, { status })
}

export function deleteTenant(id: string): Promise<void> {
  return del<void>(`/api/tenants/${id}`)
}
