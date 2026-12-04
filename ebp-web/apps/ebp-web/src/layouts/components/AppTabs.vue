<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElIcon } from 'element-plus'
import { Close } from '@element-plus/icons-vue'
import { useTabsStore } from '@/stores/tabs'

const router = useRouter()
const tabsStore = useTabsStore()

function activate(path: string): void {
  if (router.currentRoute.value.path !== path) {
    void router.push(path)
  }
}

function close(name: string): void {
  const isActive = router.currentRoute.value.name === name
  const index = tabsStore.tabs.findIndex((tab) => tab.name === name)
  tabsStore.removeTab(name)
  if (!isActive) {
    return
  }
  const next = tabsStore.tabs[index] ?? tabsStore.tabs[index - 1] ?? tabsStore.tabs.at(-1)
  void router.push(next ? next.path : '/')
}
</script>

<template>
  <div class="ebp-tabs">
    <div class="ebp-tabs__scroll">
      <div
        v-for="tab in tabsStore.tabs"
        :key="tab.name"
        class="ebp-tabs__item"
        :class="{ 'is-active': router.currentRoute.value.name === tab.name }"
      >
        <button
          type="button"
          class="ebp-tabs__label"
          :aria-current="router.currentRoute.value.name === tab.name ? 'page' : undefined"
          @click="activate(tab.path)"
        >
          {{ tab.title }}
        </button>
        <button
          v-if="tabsStore.tabs.length > 1"
          type="button"
          class="ebp-tabs__close"
          :aria-label="`关闭 ${tab.title}`"
          @click="close(tab.name)"
        >
          <ElIcon><Close /></ElIcon>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.ebp-tabs {
  display: flex;
  height: var(--ebp-tabs-height);
  flex: 0 0 var(--ebp-tabs-height);
  align-items: stretch;
  border-bottom: 1px solid var(--ebp-color-border);
  background: var(--ebp-color-bg-container);

  &__scroll {
    display: flex;
    min-width: 0;
    flex: 1;
    align-items: stretch;
    overflow-x: auto;
    scrollbar-width: none;

    &::-webkit-scrollbar {
      height: 0;
    }
  }

  &__item {
    position: relative;
    display: inline-flex;
    flex: 0 0 auto;
    align-items: stretch;
    border-inline-end: 1px solid var(--ebp-color-border);
    transition: background-color var(--ebp-duration-fast) var(--ebp-ease-out);

    &:hover {
      background: var(--ebp-color-bg-subtle);
    }

    &.is-active {
      background: var(--ebp-color-primary-soft);

      &::after {
        position: absolute;
        inset-inline: 0;
        bottom: -1px;
        height: 2px;
        background: var(--ebp-color-primary);
        content: '';
      }
    }
  }

  &__label {
    padding: 0 var(--ebp-spacing-3) 0 var(--ebp-spacing-4);
    border: 0;
    background: transparent;
    color: var(--ebp-color-text-secondary);
    font-family: inherit;
    font-size: var(--ebp-font-size-sm);
    white-space: nowrap;
    cursor: pointer;

    &:hover {
      color: var(--ebp-color-text-primary);
    }
  }

  &__item.is-active &__label {
    color: var(--ebp-color-primary);
    font-weight: 600;
  }

  &__close {
    display: grid;
    width: 20px;
    height: 20px;
    align-self: center;
    margin-inline-end: var(--ebp-spacing-2);
    padding: 0;
    border: 0;
    border-radius: 2px;
    background: transparent;
    color: var(--ebp-color-text-tertiary);
    cursor: pointer;
    opacity: 0;
    place-items: center;
    transition: opacity var(--ebp-duration-fast) var(--ebp-ease-out);

    &:hover {
      background: var(--ebp-color-border);
      color: var(--ebp-color-text-primary);
    }

    &:focus-visible {
      opacity: 1;
    }

    :deep(.el-icon) {
      font-size: 11px;
    }
  }

  &__item:hover &__close,
  &__item.is-active &__close {
    opacity: 1;
  }
}
</style>
