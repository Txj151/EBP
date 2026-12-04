import type { Component } from 'vue'
import type { RouteRecordRaw } from 'vue-router'

const viewModules = import.meta.glob([
  '/src/modules/**/views/**/*.vue',
  '/src/layouts/components/RouteGroup.vue'
])

/**
 * 后端下发的菜单节点。
 * <p>component 为相对路径，例如 {@code tenant/views/TenantListView}。</p>
 */
export interface BackendMenu {
  id: string
  menuCode: string
  menuName: string
  menuType: number
  path: string
  component: string
  icon: string
  permissionCode: string
  sortNo: number
  keepAlive: boolean
  children: BackendMenu[]
}

export const MENU_TYPE_DIRECTORY = 1
export const MENU_TYPE_MENU = 2

const ROUTE_GROUP_COMPONENT = 'layouts/components/RouteGroup'

/**
 * 把组件相对路径解析成动态导入函数。
 * 映射失败必须抛错，避免菜单静默打不开却无提示。
 */
export function resolveView(component: string): () => Promise<{ default: Component }> {
  const key = component.startsWith('layouts/')
    ? `/src/${component}.vue`
    : `/src/modules/${component}.vue`
  const loader = viewModules[key]
  if (!loader) {
    throw new Error(`未找到页面组件: ${component}（查找路径 ${key}）`)
  }
  return loader as unknown as () => Promise<{ default: Component }>
}

/**
 * 目录节点使用统一的路由容器，其余节点按组件路径解析。
 */
function resolveComponent(menu: BackendMenu): () => Promise<{ default: Component }> {
  const component = menu.component || (menu.menuType === MENU_TYPE_DIRECTORY
    ? ROUTE_GROUP_COMPONENT
    : '')
  if (!component) {
    throw new Error(`菜单 ${menu.menuCode} 缺少组件路径`)
  }
  return resolveView(component)
}

function toRouteName(menu: BackendMenu): string {
  return menu.menuCode
}

export function toRouteRecord(menu: BackendMenu): RouteRecordRaw {
  const children = (menu.children ?? [])
    .filter((child) => child.menuType !== 3)
    .map(toRouteRecord)

  const record: RouteRecordRaw = {
    path: menu.path,
    name: toRouteName(menu),
    component: resolveComponent(menu),
    meta: {
      title: menu.menuName,
      icon: menu.icon,
      permission: menu.permissionCode || undefined,
      keepAlive: menu.keepAlive
    },
    children
  } as RouteRecordRaw

  return record
}

/**
 * 注册动态路由，返回已注册的路由名，便于登出时清理。
 */
export function registerDynamicRoutes(
  router: import('vue-router').Router,
  menus: BackendMenu[]
): string[] {
  const registered: string[] = []
  for (const menu of menus) {
    if (router.hasRoute(menu.menuCode)) {
      router.removeRoute(menu.menuCode)
    }
    router.addRoute('Root', toRouteRecord(menu))
    registered.push(menu.menuCode)
  }
  return registered
}

export function removeDynamicRoutes(
  router: import('vue-router').Router,
  registered: string[]
): void {
  for (const name of registered) {
    if (router.hasRoute(name)) {
      router.removeRoute(name)
    }
  }
}

/**
 * 转换侧边栏菜单结构。
 */
export interface NavItem {
  name: string
  title: string
  path: string
  icon?: string
  children?: NavItem[]
}

export function toNavItems(menus: BackendMenu[], parentPath = ''): NavItem[] {
  return [...menus]
    .filter((menu) => menu.menuType !== 3)
    .sort((left, right) => left.sortNo - right.sortNo)
    .map((menu) => {
      const fullPath = menu.path.startsWith('/')
        ? menu.path
        : `${parentPath.replace(/\/$/, '')}/${menu.path}`
      const children = toNavItems(menu.children ?? [], fullPath)
      return {
        name: menu.menuCode,
        title: menu.menuName,
        path: fullPath,
        icon: menu.icon || undefined,
        children: children.length > 0 ? children : undefined
      }
    })
}
