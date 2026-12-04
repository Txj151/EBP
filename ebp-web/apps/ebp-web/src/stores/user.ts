import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import {
  accessToken,
  clearSessionState,
  setAccessToken,
  setRefreshToken
} from '@/api/session/session-state'
import type { Id } from '@/api/contract/types'

export interface UserProfile {
  id: Id
  username: string
  displayName: string
  tenantId: Id
}

const PLATFORM_ADMIN_ROLE = 'platform_admin'

export const useUserStore = defineStore('user', () => {
  const profile = ref<UserProfile | null>(null)
  const permissions = ref<Set<string>>(new Set())
  const roles = ref<Set<string>>(new Set())
  const initialized = ref(false)

  const isAuthenticated = computed(() => Boolean(accessToken.value))

  /**
   * 平台管理员不依赖权限码，前端渲染按同一规则短路，与后端保持一致。
   */
  const isPlatformAdmin = computed(() => roles.value.has(PLATFORM_ADMIN_ROLE))

  function setProfile(value: UserProfile | null): void {
    profile.value = value
  }

  function setPermissions(codes: string[]): void {
    permissions.value = new Set(codes)
  }

  function setRoles(codes: string[]): void {
    roles.value = new Set(codes)
  }

  function hasPermission(code: string): boolean {
    if (isPlatformAdmin.value) {
      return true
    }
    return permissions.value.has(code)
  }

  function setTokens(access: string | null, refresh: string | null): void {
    setAccessToken(access)
    setRefreshToken(refresh)
  }

  function markInitialized(value: boolean): void {
    initialized.value = value
  }

  function reset(): void {
    profile.value = null
    permissions.value = new Set()
    roles.value = new Set()
    initialized.value = false
    clearSessionState()
  }

  return {
    profile,
    permissions,
    roles,
    initialized,
    isAuthenticated,
    isPlatformAdmin,
    setProfile,
    setPermissions,
    setRoles,
    hasPermission,
    setTokens,
    markInitialized,
    reset
  }
})
