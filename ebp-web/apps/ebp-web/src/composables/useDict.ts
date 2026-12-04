import { computed, type ComputedRef } from 'vue'
import { useDictStore } from '@/stores/dict'
import type { DictItem } from '@/api/modules/dict'

export interface UseDictReturn {
  items: ComputedRef<DictItem[]>
  label: (value: string | number | null | undefined) => string
}

/**
 * 字典读取组合式函数。
 * <p>调用时自动确保字典已加载；页面渲染期间同步返回缓存内容。</p>
 */
export function useDict(dictCode: string): UseDictReturn {
  const dictStore = useDictStore()
  void dictStore.ensure([dictCode])

  const items = computed(() => dictStore.get(dictCode))

  function label(value: string | number | null | undefined): string {
    if (value === null || value === undefined) {
      return '-'
    }
    const target = String(value)
    return items.value.find((item) => item.value === target)?.label ?? target
  }

  return { items, label }
}
