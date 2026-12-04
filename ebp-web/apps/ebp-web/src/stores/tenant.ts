import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Id } from '@/api/contract/types'
import { setTenantId } from '@/api/session/session-state'

const STORAGE_KEY = 'ebp:current-tenant'

export interface TenantOption {
  id: Id
  name: string
}

export const useTenantStore = defineStore('tenant', () => {
  const currentTenant = ref<Id>(localStorage.getItem(STORAGE_KEY) ?? '0')
  const tenants = ref<TenantOption[]>([])

  setTenantId(currentTenant.value)

  function setCurrentTenant(tenantId: Id): void {
    currentTenant.value = tenantId
    setTenantId(tenantId)
    localStorage.setItem(STORAGE_KEY, tenantId)
  }

  function setTenants(options: TenantOption[]): void {
    tenants.value = options
  }

  function reset(): void {
    setCurrentTenant('0')
    tenants.value = []
  }

  return {
    currentTenant,
    tenants,
    setCurrentTenant,
    setTenants,
    reset
  }
})
