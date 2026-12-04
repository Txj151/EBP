import { computed, reactive } from 'vue'
import { defineStore } from 'pinia'
import { fetchDicts, type DictItem, type DictResult } from '@/api/modules/dict'

interface DictEntry {
  items: DictItem[]
  version: string
}

/**
 * 字典缓存。
 * <p>按字典编码缓存，并记录后端返回的版本号；版本变化时自动失效重载。</p>
 * <p>缓存随租户切换清空。</p>
 */
export const useDictStore = defineStore('dict', () => {
  const cache = reactive<Record<string, DictEntry>>({})
  const loading = reactive<Record<string, boolean>>({})

  const entries = computed(() => cache)

  function get(dictCode: string): DictItem[] {
    return cache[dictCode]?.items ?? []
  }

  /**
   * 确保指定字典已加载。已缓存且版本一致时不重复请求。
   */
  async function ensure(codes: string[]): Promise<void> {
    const missing = codes.filter((code) => !cache[code] && !loading[code])
    if (missing.length === 0) {
      return
    }
    missing.forEach((code) => {
      loading[code] = true
    })
    try {
      const results = await fetchDicts(missing)
      results.forEach(apply)
    } finally {
      missing.forEach((code) => {
        loading[code] = false
      })
    }
  }

  /**
   * 强制刷新，用于版本校验后重新加载。
   */
  async function reload(codes: string[]): Promise<void> {
    codes.forEach((code) => {
      delete cache[code]
    })
    await ensure(codes)
  }

  function apply(result: DictResult): void {
    cache[result.dictCode] = { items: result.items, version: result.version }
  }

  /**
   * 用后端最新版本号比对，返回发生变化的字典编码。
   */
  function changedCodes(results: DictResult[]): string[] {
    return results
      .filter((result) => {
        const cached = cache[result.dictCode]
        return cached && cached.version !== result.version
      })
      .map((result) => result.dictCode)
  }

  function reset(): void {
    Object.keys(cache).forEach((key) => delete cache[key])
  }

  return {
    cache,
    entries,
    loading,
    get,
    ensure,
    reload,
    changedCodes,
    reset
  }
})
