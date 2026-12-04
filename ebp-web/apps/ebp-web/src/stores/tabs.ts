import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import type { RouteLocationNormalized } from 'vue-router'

export interface TabItem {
  name: string
  title: string
  path: string
  keepAlive: boolean
}

const MAX_TABS = 10

export const useTabsStore = defineStore('tabs', () => {
  const tabs = ref<TabItem[]>([])

  const cachedViews = computed(() =>
    tabs.value.filter((tab) => tab.keepAlive).map((tab) => tab.name)
  )

  function addTab(route: RouteLocationNormalized): void {
    if (!route.name || route.meta.public) {
      return
    }
    const name = String(route.name)
    if (!tabs.value.some((tab) => tab.name === name)) {
      tabs.value.push({
        name,
        title: String(route.meta.title ?? name),
        path: route.fullPath,
        keepAlive: route.meta.keepAlive !== false
      })
      if (tabs.value.length > MAX_TABS) {
        tabs.value.shift()
      }
    }
  }

  function removeTab(name: string): void {
    tabs.value = tabs.value.filter((tab) => tab.name !== name)
  }

  function reset(): void {
    tabs.value = []
  }

  return {
    tabs,
    cachedViews,
    addTab,
    removeTab,
    reset
  }
})
