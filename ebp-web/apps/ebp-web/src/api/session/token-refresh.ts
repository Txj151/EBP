// 会话刷新：只负责"用刷新令牌换访问令牌"，不负责跳转与界面提示。

import axios from 'axios'
import { getRuntimeConfig } from '@/app/runtime-config'
import { refreshToken, setAccessToken, setRefreshToken } from '@/api/session/session-state'

export interface RefreshResult {
  accessToken: string
  refreshToken?: string
}

let pendingRefresh: Promise<string | null> | null = null

/**
 * 并发调用只会触发一次刷新，其余调用复用同一个 Promise。
 */
export function refreshAccessToken(): Promise<string | null> {
  pendingRefresh ??= performRefresh().finally(() => {
    pendingRefresh = null
  })
  return pendingRefresh
}

async function performRefresh(): Promise<string | null> {
  if (!refreshToken.value) {
    return null
  }
  try {
    const config = getRuntimeConfig()
    const response = await axios.post(
      `${config.apiBaseUrl}/api/identity/auth/refresh`,
      { refreshToken: refreshToken.value },
      { timeout: 15_000 }
    )
    const body = response.data as { code?: string; data?: RefreshResult }
    if (body.code !== 'SUCCESS' || !body.data?.accessToken) {
      failRefresh()
      return null
    }
    setAccessToken(body.data.accessToken)
    return body.data.accessToken
  } catch {
    failRefresh()
    return null
  }
}

/**
 * 刷新失败说明会话已不可恢复，清除刷新令牌避免后续重复尝试。
 */
function failRefresh(): void {
  setAccessToken(null)
  setRefreshToken(null)
}
