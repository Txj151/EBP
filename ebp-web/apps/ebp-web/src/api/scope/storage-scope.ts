// 环境与租户维度的缓存键。与 HTTP 传输层无关，故独立于 transport 目录。

let env = 'dev'
let tenantId = '0'

export function setStorageScopeEnv(value: string): void {
  env = value
}

export function setStorageScopeTenant(value: string): void {
  tenantId = value
}

export function buildStorageKey(key: string): string {
  return `ebp:${env}:${tenantId}:${key}`
}
