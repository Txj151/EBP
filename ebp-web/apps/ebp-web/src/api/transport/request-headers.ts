// 请求头组装：只关心"该带哪些头"，不关心重试与错误处理。

import { getRuntimeConfig } from '@/app/runtime-config'
import { currentLocale, currentTenantId, accessToken } from '@/api/session/session-state'

export function buildRequestHeaders(): Record<string, string> {
  const config = getRuntimeConfig()
  const headers: Record<string, string> = {
    'X-Tenant-Id': currentTenantId.value,
    'Accept-Language': currentLocale.value,
    'X-Client-Version': config.appVersion,
    'Request-Id': crypto.randomUUID()
  }
  if (accessToken.value) {
    headers.Authorization = `Bearer ${accessToken.value}`
  }
  return headers
}
