<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { RouterView, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import {
  ElAvatar,
  ElBadge,
  ElDropdown,
  ElDropdownItem,
  ElDropdownMenu,
  ElIcon,
  ElTooltip
} from 'element-plus'
import {
  Bell,
  Expand,
  Fold,
  FullScreen,
  Moon,
  ScaleToOriginal,
  Sunny
} from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { refreshToken as refreshTokenState } from '@/api/session/session-state'
import { logoutApi } from '@/modules/identity/api/identity'
import { clearDynamicRoutes } from '@/router/guard'
import AppSidebar from './components/AppSidebar.vue'
import AppTabs from './components/AppTabs.vue'
import AppBreadcrumb from './components/AppBreadcrumb.vue'
import TenantSwitcher from './components/TenantSwitcher.vue'

const { t } = useI18n()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const isNarrow = ref(false)
const drawerOpen = ref(false)

const MOBILE_QUERY = '(max-width: 900px)'
let mediaQuery: MediaQueryList | null = null

function syncViewport(event?: MediaQueryListEvent): void {
  isNarrow.value = event ? event.matches : (mediaQuery?.matches ?? false)
  if (!isNarrow.value) {
    drawerOpen.value = false
  }
}

const asideVisible = computed(() => !isNarrow.value || drawerOpen.value)

function closeDrawer(): void {
  drawerOpen.value = false
}

function toggleSidebar(): void {
  if (isNarrow.value) {
    drawerOpen.value = !drawerOpen.value
    return
  }
  appStore.toggleSidebar()
}

const isFullscreen = ref(false)

function toggleFullscreen(): void {
  if (document.fullscreenElement) {
    void document.exitFullscreen()
    return
  }
  void document.documentElement.requestFullscreen().catch(() => undefined)
}

function handleFullscreenChange(): void {
  isFullscreen.value = Boolean(document.fullscreenElement)
}

const userInitial = computed(() => userStore.profile?.displayName?.charAt(0) ?? 'U')

async function handleCommand(command: string): Promise<void> {
  if (command !== 'logout') {
    return
  }
  try {
    await logoutApi(refreshTokenState.value ? { refreshToken: refreshTokenState.value } : null)
  } catch {
    // 服务端撤销失败不应阻塞本地退出
  }
  userStore.reset()
  clearDynamicRoutes(router)
  void router.replace({ name: 'Login' })
}

onMounted(() => {
  mediaQuery = window.matchMedia(MOBILE_QUERY)
  syncViewport()
  mediaQuery.addEventListener('change', syncViewport)
  document.addEventListener('fullscreenchange', handleFullscreenChange)
})

onBeforeUnmount(() => {
  mediaQuery?.removeEventListener('change', syncViewport)
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
})
</script>

<template>
  <div
    class="ebp-layout"
    :class="{
      'is-collapsed': appStore.sidebarCollapsed && !isNarrow,
      'is-narrow': isNarrow,
      'is-drawer-open': drawerOpen
    }"
  >
    <Transition name="ebp-mask">
      <div
        v-if="isNarrow && drawerOpen"
        class="ebp-layout__mask"
        aria-hidden="true"
        @click="closeDrawer"
      />
    </Transition>

    <aside class="ebp-layout__aside" :aria-hidden="!asideVisible">
      <AppSidebar :collapsed="appStore.sidebarCollapsed && !isNarrow" />
    </aside>

    <div class="ebp-layout__body">
      <header class="ebp-layout__header">
        <div class="ebp-layout__header-start">
          <button type="button" class="ebp-layout__icon-button" @click="toggleSidebar">
            <ElIcon>
              <Expand v-if="appStore.sidebarCollapsed || isNarrow" />
              <Fold v-else />
            </ElIcon>
            <span class="ebp-visually-hidden">切换导航</span>
          </button>

          <div class="ebp-layout__context">
            <AppBreadcrumb />
            <div class="ebp-layout__tenant">
              <TenantSwitcher />
            </div>
          </div>
        </div>

        <div class="ebp-layout__header-end">
          <ElTooltip :content="t('layout.theme')" placement="bottom" :show-after="400">
            <button type="button" class="ebp-layout__icon-button" @click="appStore.toggleTheme()">
              <ElIcon>
                <Moon v-if="appStore.theme === 'light'" />
                <Sunny v-else />
              </ElIcon>
              <span class="ebp-visually-hidden">{{ t('layout.theme') }}</span>
            </button>
          </ElTooltip>

          <ElTooltip :content="t('layout.fullscreen')" placement="bottom" :show-after="400">
            <button type="button" class="ebp-layout__icon-button" @click="toggleFullscreen">
              <ElIcon>
                <ScaleToOriginal v-if="isFullscreen" />
                <FullScreen v-else />
              </ElIcon>
              <span class="ebp-visually-hidden">{{ t('layout.fullscreen') }}</span>
            </button>
          </ElTooltip>

          <ElTooltip :content="t('layout.notifications')" placement="bottom" :show-after="400">
            <button type="button" class="ebp-layout__icon-button">
              <ElBadge :value="0" :hidden="true">
                <ElIcon><Bell /></ElIcon>
              </ElBadge>
              <span class="ebp-visually-hidden">{{ t('layout.notifications') }}</span>
            </button>
          </ElTooltip>

          <div class="ebp-layout__divider" aria-hidden="true" />

          <ElDropdown trigger="click" @command="handleCommand">
            <button type="button" class="ebp-layout__user">
              <ElAvatar :size="28" class="ebp-layout__avatar">{{ userInitial }}</ElAvatar>
              <span class="ebp-layout__user-name">
                {{ userStore.profile?.displayName ?? t('login.anonymous') }}
              </span>
            </button>
            <template #dropdown>
              <ElDropdownMenu>
                <ElDropdownItem command="logout">{{ t('login.logout') }}</ElDropdownItem>
              </ElDropdownMenu>
            </template>
          </ElDropdown>
        </div>
      </header>

      <AppTabs />

      <main class="ebp-layout__content" @click="isNarrow && closeDrawer()">
        <div class="ebp-content">
          <RouterView v-slot="{ Component, route }">
            <KeepAlive :max="10">
              <component :is="Component" v-if="route.meta.keepAlive" :key="String(route.name)" />
            </KeepAlive>
            <component v-if="!route.meta.keepAlive" :is="Component" :key="String(route.name)" />
          </RouterView>
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped lang="scss">
.ebp-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--ebp-color-bg-page);

  &__aside {
    width: var(--ebp-sidebar-width);
    flex: 0 0 var(--ebp-sidebar-width);
    overflow: hidden;
    transition: flex-basis var(--ebp-duration-base) var(--ebp-ease-out);
  }

  &.is-collapsed &__aside {
    flex-basis: var(--ebp-sidebar-width-collapsed);
  }

  &.is-narrow &__aside {
    position: fixed;
    z-index: 30;
    inset-block: 0;
    inset-inline-start: 0;
    width: var(--ebp-sidebar-width);
    flex-basis: var(--ebp-sidebar-width);
    transform: translate3d(-100%, 0, 0);
    transition: transform var(--ebp-duration-base) var(--ebp-ease-out);
  }

  &.is-narrow.is-drawer-open &__aside {
    transform: translate3d(0, 0, 0);
    box-shadow: var(--ebp-shadow-overlay);
  }

  &__mask {
    position: fixed;
    z-index: 20;
    inset: 0;
    background: var(--ebp-color-bg-mask);
  }

  &__body {
    display: flex;
    min-width: 0;
    flex: 1;
    flex-direction: column;
  }

  &__header {
    display: flex;
    height: var(--ebp-header-height);
    flex: 0 0 var(--ebp-header-height);
    align-items: center;
    justify-content: space-between;
    gap: var(--ebp-spacing-4);
    padding-inline: var(--ebp-spacing-4);
    border-bottom: 1px solid var(--ebp-color-border);
    background: var(--ebp-color-bg-container);
  }

  &__header-start {
    display: flex;
    min-width: 0;
    align-items: center;
    gap: var(--ebp-spacing-3);
  }

  &__context {
    display: flex;
    min-width: 0;
    align-items: center;
    gap: var(--ebp-spacing-4);
  }

  &__tenant {
    padding-inline-start: var(--ebp-spacing-4);
    border-inline-start: 1px solid var(--ebp-color-border);
  }

  &__header-end {
    display: flex;
    align-items: center;
    gap: var(--ebp-spacing-1);
  }

  &__icon-button {
    display: grid;
    width: 32px;
    height: 32px;
    padding: 0;
    border: 0;
    border-radius: var(--ebp-radius-sm);
    background: transparent;
    color: var(--ebp-color-text-secondary);
    cursor: pointer;
    place-items: center;
    transition: background-color var(--ebp-duration-fast) var(--ebp-ease-out);

    &:hover {
      background: var(--ebp-color-bg-subtle);
      color: var(--ebp-color-primary);
    }

    :deep(.el-icon) {
      font-size: var(--ebp-font-size-lg);
    }
  }

  &__divider {
    width: 1px;
    height: 20px;
    margin-inline: var(--ebp-spacing-2);
    background: var(--ebp-color-border);
  }

  &__user {
    display: inline-flex;
    align-items: center;
    gap: var(--ebp-spacing-2);
    padding: var(--ebp-spacing-1) var(--ebp-spacing-2);
    border: 0;
    border-radius: var(--ebp-radius-sm);
    background: transparent;
    cursor: pointer;
    transition: background-color var(--ebp-duration-fast) var(--ebp-ease-out);

    &:hover {
      background: var(--ebp-color-bg-subtle);
    }
  }

  &__avatar {
    background: var(--ebp-color-primary);
    font-size: var(--ebp-font-size-sm);
    font-weight: 600;
  }

  &__user-name {
    font-size: var(--ebp-font-size-sm);
    color: var(--ebp-color-text-primary);
  }

  &__content {
    flex: 1;
    min-height: 0;
    overflow: auto;
    padding: var(--ebp-content-padding);
  }

  @media (max-width: 900px) {
    &__context {
      gap: var(--ebp-spacing-2);
    }

    &__tenant {
      display: none;
    }

    &__user-name {
      display: none;
    }

    &__content {
      padding: var(--ebp-spacing-3);
    }
  }
}

.ebp-mask-enter-active,
.ebp-mask-leave-active {
  transition: opacity var(--ebp-duration-base) var(--ebp-ease-out);
}

.ebp-mask-enter-from,
.ebp-mask-leave-to {
  opacity: 0;
}
</style>
