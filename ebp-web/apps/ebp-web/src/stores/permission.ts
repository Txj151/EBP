import { ref } from 'vue'
import { defineStore } from 'pinia'
import { type BackendMenu, toNavItems, type NavItem } from '@/router/dynamic'

/**
 * 菜单与动态路由状态。
 * <p>菜单完全由后端下发，前端不再本地构建。</p>
 */
export const usePermissionStore = defineStore('permission', () => {
  const menus = ref<NavItem[]>([])
  const rawMenus = ref<BackendMenu[]>([])
  const registeredRoutes = ref<string[]>([])

  function setMenus(items: BackendMenu[]): void {
    rawMenus.value = items
    menus.value = toNavItems(items)
  }

  function setRegisteredRoutes(names: string[]): void {
    registeredRoutes.value = names
  }

  function reset(): void {
    menus.value = []
    rawMenus.value = []
    registeredRoutes.value = []
  }

  return {
    menus,
    rawMenus,
    registeredRoutes,
    setMenus,
    setRegisteredRoutes,
    reset
  }
})
