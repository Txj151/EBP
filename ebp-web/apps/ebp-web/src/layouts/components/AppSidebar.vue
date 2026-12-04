<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMenu, ElMenuItem, ElSubMenu, ElIcon } from 'element-plus'
import {
  Bell,
  Connection,
  DataLine,
  Link,
  OfficeBuilding,
  Setting,
  Share,
  ShoppingCart,
  User
} from '@element-plus/icons-vue'
import type { Component } from 'vue'
import { usePermissionStore } from '@/stores/permission'

defineProps<{ collapsed: boolean }>()

const route = useRoute()
const permissionStore = usePermissionStore()

const ICONS: Record<string, Component> = {
  User,
  OfficeBuilding,
  Share,
  ShoppingCart,
  Connection,
  Bell,
  DataLine,
  Link,
  Setting
}

function resolveIcon(name?: string): Component | undefined {
  return name ? ICONS[name] : undefined
}

const activePath = computed(() => route.path)
</script>

<template>
  <div class="ebp-sidebar">
    <div class="ebp-sidebar__brand">
      <span class="ebp-sidebar__mark" aria-hidden="true">E</span>
      <span v-if="!collapsed" class="ebp-sidebar__brand-text">
        <span class="ebp-sidebar__brand-name">EBP</span>
        <span class="ebp-sidebar__brand-sub">Enterprise Platform</span>
      </span>
    </div>

    <nav class="ebp-sidebar__nav" aria-label="主导航">
      <ElMenu
        :collapse="collapsed"
        :collapse-transition="false"
        :default-active="activePath"
        unique-opened
        router
      >
        <template v-for="menu in permissionStore.menus" :key="menu.name">
          <ElSubMenu v-if="menu.children?.length" :index="menu.path">
            <template #title>
              <ElIcon v-if="resolveIcon(menu.icon)">
                <component :is="resolveIcon(menu.icon)" />
              </ElIcon>
              <span class="ebp-sidebar__label">{{ menu.title }}</span>
            </template>
            <ElMenuItem v-for="child in menu.children" :key="child.name" :index="child.path">
              {{ child.title }}
            </ElMenuItem>
          </ElSubMenu>

          <ElMenuItem v-else :index="menu.path">
            <ElIcon v-if="resolveIcon(menu.icon)">
              <component :is="resolveIcon(menu.icon)" />
            </ElIcon>
            <span class="ebp-sidebar__label">{{ menu.title }}</span>
          </ElMenuItem>
        </template>
      </ElMenu>
    </nav>

    <div v-if="!collapsed" class="ebp-sidebar__foot">
      <span class="ebp-sidebar__foot-dot" aria-hidden="true" />
      <span>开发环境</span>
    </div>
  </div>
</template>

<style scoped lang="scss">
.ebp-sidebar {
  display: flex;
  height: 100%;
  flex-direction: column;
  background: var(--ebp-color-sidebar-bg);
  color: var(--ebp-color-sidebar-text);

  &__brand {
    display: flex;
    height: var(--ebp-header-height);
    flex: 0 0 var(--ebp-header-height);
    align-items: center;
    gap: var(--ebp-spacing-3);
    padding-inline: var(--ebp-spacing-4);
    border-bottom: 1px solid var(--ebp-color-sidebar-border);
  }

  &__mark {
    display: grid;
    width: 28px;
    height: 28px;
    flex: 0 0 28px;
    border-radius: var(--ebp-radius-sm);
    background: var(--ebp-color-sidebar-accent);
    color: #0b1119;
    font-size: var(--ebp-font-size-lg);
    font-weight: 700;
    place-items: center;
  }

  &__brand-text {
    display: flex;
    min-width: 0;
    flex-direction: column;
    line-height: 1.2;
  }

  &__brand-name {
    font-size: var(--ebp-font-size-lg);
    font-weight: 600;
    color: var(--ebp-color-sidebar-text-active);
    letter-spacing: 0.04em;
  }

  &__brand-sub {
    font-size: 11px;
    color: var(--ebp-color-text-tertiary);
    letter-spacing: 0.02em;
  }

  &__nav {
    flex: 1;
    min-height: 0;
    padding-block: var(--ebp-spacing-3);
    overflow-y: auto;
  }

  &__label {
    margin-inline-start: var(--ebp-spacing-1);
  }

  &__foot {
    display: flex;
    align-items: center;
    gap: var(--ebp-spacing-2);
    padding: var(--ebp-spacing-3) var(--ebp-spacing-4);
    border-top: 1px solid var(--ebp-color-sidebar-border);
    font-size: var(--ebp-font-size-xs);
    color: var(--ebp-color-text-tertiary);
  }

  &__foot-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: var(--ebp-color-sidebar-accent);
  }

  :deep(.el-menu) {
    border-inline-end: none;
    background: transparent;
  }

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    height: 40px;
    margin-inline: var(--ebp-spacing-2);
    border-radius: var(--ebp-radius-sm);
    color: var(--ebp-color-sidebar-text);
    line-height: 40px;

    &:hover {
      background: var(--ebp-color-sidebar-hover);
      color: var(--ebp-color-sidebar-text-active);
    }
  }

  :deep(.el-menu-item.is-active) {
    background: var(--ebp-color-sidebar-active);
    color: var(--ebp-color-sidebar-text-active);
    font-weight: 500;
    box-shadow: inset 2px 0 0 var(--ebp-color-sidebar-accent);
  }

  :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
    color: var(--ebp-color-sidebar-text-active);
  }

  :deep(.el-menu--inline) {
    background: transparent;
  }

  :deep(.el-menu--inline .el-menu-item) {
    min-width: 0;
    padding-inline-start: var(--ebp-spacing-8);
    font-size: var(--ebp-font-size-sm);
  }

  :deep(.el-sub-menu__icon-arrow) {
    color: var(--ebp-color-text-tertiary);
  }
}
</style>
