import { useUserStore } from '@/stores/user'

export function usePermission() {
  const userStore = useUserStore()

  function has(code: string | string[]): boolean {
    if (!userStore.isAuthenticated) {
      return false
    }
    if (Array.isArray(code)) {
      return code.some((item) => userStore.hasPermission(item))
    }
    return userStore.hasPermission(code)
  }

  return {
    has,
    isPlatformAdmin: userStore.isPlatformAdmin,
    permissions: userStore.permissions
  }
}
