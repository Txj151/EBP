import { get } from '@/api/transport/verbs'
import type { BackendMenu } from '@/router/dynamic'

/**
 * 当前用户可见菜单。登录即可访问，不分权限。
 */
export function myMenusApi(): Promise<BackendMenu[]> {
  return get<BackendMenu[]>('/api/identity/menus/mine', {}, { silent: true })
}
