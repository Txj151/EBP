// 令牌与租户上下文的内存状态。
// 访问令牌只驻留内存；刷新令牌存入 sessionStorage，用于刷新页面后恢复会话。
// sessionStorage 按标签页隔离，关闭标签页即失效。

import { ref } from 'vue'
import type { Id } from '@/api/contract/types'
import { setStorageScopeTenant } from '@/api/scope/storage-scope'

const REFRESH_STORAGE_KEY = 'ebp:refresh-token'

function readStoredRefreshToken(): string | null {
  try {
    return sessionStorage.getItem(REFRESH_STORAGE_KEY)
  } catch {
    return null
  }
}

function writeStoredRefreshToken(token: string | null): void {
  try {
    if (token) {
      sessionStorage.setItem(REFRESH_STORAGE_KEY, token)
    } else {
      sessionStorage.removeItem(REFRESH_STORAGE_KEY)
    }
  } catch {
    // 隐私模式下 sessionStorage 可能不可用，降级为仅内存
  }
}

export const accessToken = ref<string | null>(null)

export const refreshToken = ref<string | null>(readStoredRefreshToken())

export const currentTenantId = ref<Id>('0')

export const currentLocale = ref<string>('zh-CN')

export function setAccessToken(token: string | null): void {
  accessToken.value = token
}

export function setRefreshToken(token: string | null): void {
  refreshToken.value = token
  writeStoredRefreshToken(token)
}

export function setTenantId(tenantId: Id): void {
  currentTenantId.value = tenantId
  setStorageScopeTenant(tenantId)
}

export function setLocale(locale: string): void {
  currentLocale.value = locale
}

export function clearSessionState(): void {
  accessToken.value = null
  setRefreshToken(null)
}
