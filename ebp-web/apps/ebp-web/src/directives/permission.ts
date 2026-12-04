import type { Directive } from 'vue'
import { usePermission } from '@/composables/usePermission'

export const permission: Directive<HTMLElement, string | string[]> = {
  mounted(el, binding) {
    const { has } = usePermission()
    if (!has(binding.value)) {
      el.parentNode?.removeChild(el)
    }
  }
}
