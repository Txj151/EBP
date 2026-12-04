import type { Router } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { usePermissionStore } from '@/stores/permission'
import { useTabsStore } from '@/stores/tabs'
import { accessToken } from '@/api/session/session-state'
import { canRestoreSession, restoreSession } from '@/modules/identity/composables/session-restore'
import { registerDynamicRoutes, removeDynamicRoutes, type NavItem } from '@/router/dynamic'
import { myMenusApi } from '@/modules/identity/api/menu'

/**
 * 登录后加载菜单并注册动态路由。
 * 必须在守卫中 await 完成，否则首次进入会命中通配 404。
 */
export async function loadDynamicRoutes(router: Router): Promise<void> {
  const permissionStore = usePermissionStore()
  if (permissionStore.registeredRoutes.length > 0) {
    return
  }
  const menus = await myMenusApi()
  permissionStore.setMenus(menus)
  permissionStore.setRegisteredRoutes(registerDynamicRoutes(router, menus))
}

/**
 * 找到第一个可直接跳转的叶子菜单，作为登录后的默认首页。
 */
function firstLeafPath(items: NavItem[]): string | null {
  for (const item of items) {
    if (item.children && item.children.length > 0) {
      const nested = firstLeafPath(item.children)
      if (nested) {
        return nested
      }
    } else if (item.path) {
      return item.path
    }
  }
  return null
}

/**
 * 退出登录时清理动态路由，避免切换账号后残留上一个用户的菜单。
 */
export function clearDynamicRoutes(router: Router): void {
  const permissionStore = usePermissionStore()
  removeDynamicRoutes(router, permissionStore.registeredRoutes)
  permissionStore.reset()
}

export function setupRouterGuards(router: Router): void {
  router.beforeEach(async (to) => {
    const user = useUserStore()

    if (to.meta.public) {
      return true
    }

    // 访问令牌只在内存，刷新页面后需要先用刷新令牌恢复会话
    if (!accessToken.value) {
      if (canRestoreSession() && (await restoreSession())) {
        user.markInitialized(true)
      } else {
        return { name: 'Login', query: { redirect: to.fullPath } }
      }
    }

    if (!user.initialized) {
      user.markInitialized(true)
    }

    // 动态路由未注册时先注册，再重新解析目标地址
    if (usePermissionStore().registeredRoutes.length === 0) {
      try {
        await loadDynamicRoutes(router)
      } catch (error) {
        console.error('[ebp] 加载菜单失败', error)
        return { name: 'Forbidden' }
      }
      // 根路径按第一个可见菜单重定向，避免写死首页地址
      if (to.path === '/') {
        const home = firstLeafPath(usePermissionStore().menus)
        if (home) {
          return { path: home, replace: true }
        }
      }
      return { path: to.fullPath, replace: true }
    }

    if (to.path === '/') {
      const home = firstLeafPath(usePermissionStore().menus)
      if (home) {
        return { path: home, replace: true }
      }
    }

    const permission = to.meta.permission
    if (typeof permission === 'string' && !user.hasPermission(permission)) {
      return { name: 'Forbidden' }
    }

    return true
  })

  router.afterEach((to) => {
    if (typeof to.meta.title === 'string') {
      document.title = `${to.meta.title} - EBP`
    }
    useTabsStore().addTab(to)
  })
}
