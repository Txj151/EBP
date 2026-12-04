import { ref, watch } from 'vue'
import { defineStore } from 'pinia'
import { readScopedStorage, writeScopedStorage } from '@/utils/storage'

export const useAppStore = defineStore('app', () => {
  const theme = ref<'light' | 'dark'>(readScopedStorage('app.theme', 'light'))
  const locale = ref<'zh-CN' | 'en-US'>(readScopedStorage('app.locale', 'zh-CN'))
  const sidebarCollapsed = ref(readScopedStorage('app.sidebarCollapsed', false))

  function applyTheme(): void {
    document.documentElement.classList.toggle('dark', theme.value === 'dark')
  }

  function initialize(): void {
    applyTheme()
    document.documentElement.lang = locale.value
  }

  function setTheme(value: 'light' | 'dark'): void {
    theme.value = value
  }

  function toggleTheme(): void {
    theme.value = theme.value === 'light' ? 'dark' : 'light'
  }

  function setLocale(value: 'zh-CN' | 'en-US'): void {
    locale.value = value
  }

  function toggleSidebar(): void {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function reset(): void {
    theme.value = 'light'
    locale.value = 'zh-CN'
    sidebarCollapsed.value = false
  }

  watch(theme, (value) => {
    writeScopedStorage('app.theme', value)
    applyTheme()
  })
  watch(locale, (value) => {
    writeScopedStorage('app.locale', value)
    document.documentElement.lang = value
  })
  watch(sidebarCollapsed, (value) => writeScopedStorage('app.sidebarCollapsed', value))

  return {
    theme,
    locale,
    sidebarCollapsed,
    initialize,
    setTheme,
    toggleTheme,
    setLocale,
    toggleSidebar,
    reset
  }
})
