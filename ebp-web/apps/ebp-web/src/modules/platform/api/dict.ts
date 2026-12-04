import { get } from '@/api/transport/verbs'
import { fetchDicts, type DictItem } from '@/api/modules/dict'

export interface DictTypeVO {
  id: string
  dictCode: string
  dictName: string
  remark: string
}

export function listDictTypes(): Promise<DictTypeVO[]> {
  return get<DictTypeVO[]>('/api/platform/dicts/types')
}

export { fetchDicts }
export type { DictItem }
