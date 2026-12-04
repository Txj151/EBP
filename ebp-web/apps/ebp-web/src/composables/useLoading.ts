import { onScopeDispose, ref } from 'vue'

export function useLoading() {
  const loading = ref(false)

  async function withLoading<T>(task: () => Promise<T>): Promise<T | undefined> {
    if (loading.value) {
      return undefined
    }
    loading.value = true
    try {
      return await task()
    } finally {
      loading.value = false
    }
  }

  return { loading, withLoading }
}

export function useSafeTimeout() {
  const timer = ref<ReturnType<typeof setTimeout> | null>(null)

  function schedule(callback: () => void, delay: number): void {
    cancel()
    timer.value = setTimeout(callback, delay)
  }

  function cancel(): void {
    if (timer.value) {
      clearTimeout(timer.value)
      timer.value = null
    }
  }

  onScopeDispose(cancel)

  return { schedule, cancel }
}
