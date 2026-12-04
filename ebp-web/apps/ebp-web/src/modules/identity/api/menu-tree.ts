import { get } from '@/api/transport/verbs'

export interface MenuNode {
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
  children: MenuNode[]
}

/**
 * 全部菜单树，供菜单管理页使用。
 */
export function menuTree(): Promise<MenuNode[]> {
  return get<MenuNode[]>('/api/identity/menus')
}
