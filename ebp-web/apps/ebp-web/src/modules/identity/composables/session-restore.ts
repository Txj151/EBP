// 会话恢复：应用启动或路由守卫首次进入时，用刷新令牌换取访问令牌并加载用户信息。

import { refreshToken } from '@/api/session/session-state'
import { refreshAccessToken } from '@/api/session/token-refresh'
import { currentUserApi, type CurrentUserResult } from '@/modules/identity/api/identity'
import { useUserStore } from '@/stores/user'

let restoring: Promise<boolean> | null = null

/**
 * 尝试用已持久化的刷新令牌恢复会话。
 * 并发调用复用同一次恢复过程，避免重复请求。
 */
export function restoreSession(): Promise<boolean> {
  restoring ??= performRestore().finally(() => {
    restoring = null
  })
  return restoring
}

export function canRestoreSession(): boolean {
  return Boolean(refreshToken.value)
}

async function performRestore(): Promise<boolean> {
  const token = await refreshAccessToken()
  if (!token) {
    return false
  }
  try {
    const user = await currentUserApi()
    applyUser(user)
    return true
  } catch {
    return false
  }
}

function applyUser(user: CurrentUserResult): void {
  const userStore = useUserStore()
  userStore.setProfile({
    id: user.id,
    username: user.username,
    displayName: user.displayName,
    tenantId: user.tenantId
  })
  userStore.setPermissions(user.permissions)
  userStore.setRoles(user.roles)
}
