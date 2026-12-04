import { getRuntimeConfig } from '@/app/runtime-config'
import { buildStorageKey, setStorageScopeEnv } from '@/api/scope/storage-scope'

export function initializeStorageScope(): void {
  setStorageScopeEnv(getRuntimeConfig().env)
}

export function scopedStorageKey(key: string): string {
  return buildStorageKey(key)
}

export function readScopedStorage<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(scopedStorageKey(key))
    return raw ? (JSON.parse(raw) as T) : fallback
  } catch {
    return fallback
  }
}

export function writeScopedStorage(key: string, value: unknown): void {
  try {
    localStorage.setItem(scopedStorageKey(key), JSON.stringify(value))
  } catch {
    // ignore storage quota / privacy mode errors
  }
}

export function removeScopedStorage(key: string): void {
  localStorage.removeItem(scopedStorageKey(key))
}
