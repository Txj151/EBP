import { get } from '@/api/transport/verbs'

export interface DictItem {
  value: string
  label: string
  sortNo: number
}

export interface DictResult {
  dictCode: string
  items: DictItem[]
  version: string
}

/**
 * 批量查询字典。一次取多个，避免按字典逐个请求。
 */
export function fetchDicts(codes: string[]): Promise<DictResult[]> {
  if (codes.length === 0) {
    return Promise.resolve([])
  }
  return get<DictResult[]>('/api/platform/dicts', {
    params: { codes: codes.join(',') }
  })
}
