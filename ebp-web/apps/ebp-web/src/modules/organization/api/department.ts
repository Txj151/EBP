import { del, get, post, put } from '@/api/transport/verbs'

export interface DepartmentNode {
  id: string
  parentId: string
  deptCode: string
  deptName: string
  leaderId: string
  sortNo: number
  status: number
  children: DepartmentNode[]
}

export interface DepartmentSavePayload {
  deptCode: string
  deptName: string
  parentId: string
  leaderId: string
  sortNo: number
  status: number
}

export function departmentTree(): Promise<DepartmentNode[]> {
  return get<DepartmentNode[]>('/api/organization/departments/tree')
}

export function createDepartment(payload: DepartmentSavePayload): Promise<string> {
  return post<string>('/api/organization/departments', payload)
}

export function updateDepartment(id: string, payload: DepartmentSavePayload): Promise<void> {
  return put<void>(`/api/organization/departments/${id}`, payload)
}

export function deleteDepartment(id: string): Promise<void> {
  return del<void>(`/api/organization/departments/${id}`)
}
