// 会话失效信号：HTTP 层只广播事件，不直接操作路由与 store。

export const SESSION_EXPIRED_EVENT = 'ebp:session-expired'

export function emitSessionExpired(): void {
  window.dispatchEvent(new CustomEvent(SESSION_EXPIRED_EVENT))
}

export function onSessionExpired(handler: () => void): () => void {
  window.addEventListener(SESSION_EXPIRED_EVENT, handler)
  return () => window.removeEventListener(SESSION_EXPIRED_EVENT, handler)
}
