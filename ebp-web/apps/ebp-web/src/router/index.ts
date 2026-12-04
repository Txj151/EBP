import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import { publicRoutes } from './public-routes'
import { setupRouterGuards } from './guard'

/**
 * 业务路由全部由后端菜单下发，此处只保留公开页面与布局骨架。
 * <p>根路径重定向在守卫中按菜单动态决定，避免写死某个业务地址。</p>
 */
export function createEbpRouter() {
  const routes: RouteRecordRaw[] = [
    ...publicRoutes,
    {
      path: '/',
      name: 'Root',
      component: DefaultLayout,
      children: []
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'CatchAll',
      component: () => import('@/views/error/NotFoundView.vue')
    }
  ]

  const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior: () => ({ top: 0 })
  })

  setupRouterGuards(router)

  return router
}
