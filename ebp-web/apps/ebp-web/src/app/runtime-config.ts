export interface EbpRuntimeConfig {
  env: 'dev' | 'test' | 'prod'
  apiBaseUrl: string
  wsUrl: string
  sentryDsn: string
  tenantMode: 'single' | 'multi'
  appVersion: string
}

declare global {
  interface Window {
    __EBP_CONFIG__?: Partial<EbpRuntimeConfig>
  }
}

const REQUIRED_KEYS: Array<keyof EbpRuntimeConfig> = ['env', 'tenantMode']

let cached: EbpRuntimeConfig | null = null

export async function loadRuntimeConfig(): Promise<EbpRuntimeConfig> {
  if (cached) {
    return cached
  }

  const raw = window.__EBP_CONFIG__ ?? {}
  const missing = REQUIRED_KEYS.filter((key) => raw[key] === undefined || raw[key] === '')
  if (missing.length > 0) {
    throw new Error(`缺少运行时配置: ${missing.join(', ')}，请检查 public/config.js`)
  }

  cached = {
    env: raw.env ?? 'dev',
    apiBaseUrl: raw.apiBaseUrl ?? '',
    wsUrl: raw.wsUrl ?? '',
    sentryDsn: raw.sentryDsn ?? '',
    tenantMode: raw.tenantMode ?? 'multi',
    appVersion: raw.appVersion ?? '0.0.0'
  }
  return cached
}

export function getRuntimeConfig(): EbpRuntimeConfig {
  if (!cached) {
    throw new Error('运行时配置尚未加载')
  }
  return cached
}
