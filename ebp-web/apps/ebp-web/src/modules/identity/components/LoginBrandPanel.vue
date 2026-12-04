<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElIcon } from 'element-plus'
import {
  Connection,
  DataLine,
  OfficeBuilding,
  ShoppingCart,
  User
} from '@element-plus/icons-vue'
import type { Component } from 'vue'
import { getRuntimeConfig } from '@/app/runtime-config'

const { t } = useI18n()

const config = computed(() => getRuntimeConfig())

interface Capability {
  icon: Component
  label: string
}

const capabilities = computed<Capability[]>(() => [
  { icon: User, label: t('login.capability.identity') },
  { icon: OfficeBuilding, label: t('login.capability.tenant') },
  { icon: ShoppingCart, label: t('login.capability.transaction') },
  { icon: Connection, label: t('login.capability.workflow') },
  { icon: DataLine, label: t('login.capability.analytics') }
])
</script>

<template>
  <aside class="ebp-brand-panel">
    <div class="ebp-brand-panel__grid" aria-hidden="true" />

    <div class="ebp-brand-panel__top">
      <span class="ebp-brand-panel__mark" aria-hidden="true">E</span>
      <span class="ebp-brand-panel__name">EBP</span>
    </div>

    <div class="ebp-brand-panel__body">
      <p class="ebp-brand-panel__eyebrow">Enterprise Business Platform</p>
      <h2 class="ebp-brand-panel__headline">{{ t('login.brandHeadline') }}</h2>
      <p class="ebp-brand-panel__desc">{{ t('login.brandDescription') }}</p>

      <ul class="ebp-brand-panel__capabilities">
        <li v-for="item in capabilities" :key="item.label" class="ebp-brand-panel__capability">
          <ElIcon class="ebp-brand-panel__capability-icon">
            <component :is="item.icon" />
          </ElIcon>
          <span>{{ item.label }}</span>
        </li>
      </ul>
    </div>

    <div class="ebp-brand-panel__foot">
      <span class="ebp-brand-panel__stat">
        <span class="ebp-brand-panel__stat-value">8</span>
        <span class="ebp-brand-panel__stat-label">{{ t('login.statModules') }}</span>
      </span>
      <span class="ebp-brand-panel__rule" aria-hidden="true" />
      <span class="ebp-brand-panel__stat">
        <span class="ebp-brand-panel__stat-value">{{ t('login.statIsolationValue') }}</span>
        <span class="ebp-brand-panel__stat-label">{{ t('login.statIsolation') }}</span>
      </span>
      <span class="ebp-brand-panel__version">
        {{ t('common.version') }} {{ config.appVersion }}
      </span>
    </div>
  </aside>
</template>

<style scoped lang="scss">
.ebp-brand-panel {
  position: relative;
  display: flex;
  overflow: hidden;
  flex-direction: column;
  justify-content: space-between;
  padding: 40px;
  background: var(--ebp-color-sidebar-bg);
  color: var(--ebp-color-sidebar-text);

  // 极细网格替代常见渐变光斑，保持扁平且不喧宾夺主
  &__grid {
    position: absolute;
    inset: 0;
    background-image:
      linear-gradient(to right, rgb(255 255 255 / 4%) 1px, transparent 1px),
      linear-gradient(to bottom, rgb(255 255 255 / 4%) 1px, transparent 1px);
    background-size: 32px 32px;
    mask-image: radial-gradient(circle at 20% 15%, #000 0%, transparent 72%);
    pointer-events: none;
  }

  &__top {
    position: relative;
    display: flex;
    align-items: center;
    gap: var(--ebp-spacing-3);
  }

  &__mark {
    display: grid;
    width: 32px;
    height: 32px;
    border-radius: var(--ebp-radius-sm);
    background: var(--ebp-color-sidebar-accent);
    color: var(--ebp-color-sidebar-bg);
    font-size: var(--ebp-font-size-lg);
    font-weight: 700;
    place-items: center;
  }

  &__name {
    font-size: var(--ebp-font-size-lg);
    font-weight: 600;
    color: var(--ebp-color-sidebar-text-active);
    letter-spacing: 0.06em;
  }

  &__body {
    position: relative;
    max-width: 460px;
    margin-block: var(--ebp-spacing-8);
  }

  &__eyebrow {
    margin-bottom: var(--ebp-spacing-4);
    color: var(--ebp-color-sidebar-accent);
    font-size: var(--ebp-font-size-xs);
    font-weight: 500;
    letter-spacing: 0.16em;
    text-transform: uppercase;
  }

  &__headline {
    margin-bottom: var(--ebp-spacing-4);
    font-size: var(--ebp-font-size-3xl);
    font-weight: 600;
    line-height: 1.3;
    color: var(--ebp-color-sidebar-text-active);
    letter-spacing: -0.01em;
  }

  &__desc {
    color: var(--ebp-color-sidebar-text);
    font-size: var(--ebp-font-size-base);
    line-height: var(--ebp-line-height-relaxed);
  }

  &__capabilities {
    display: flex;
    flex-wrap: wrap;
    gap: var(--ebp-spacing-2);
    margin: var(--ebp-spacing-8) 0 0;
    padding: 0;
    list-style: none;
  }

  &__capability {
    display: inline-flex;
    align-items: center;
    gap: var(--ebp-spacing-2);
    padding: 6px 10px;
    border: 1px solid var(--ebp-color-sidebar-border);
    border-radius: var(--ebp-radius-sm);
    background: var(--ebp-color-sidebar-hover);
    color: var(--ebp-color-sidebar-text);
    font-size: var(--ebp-font-size-xs);
  }

  &__capability-icon {
    font-size: 13px;
    color: var(--ebp-color-sidebar-accent);
  }

  &__foot {
    position: relative;
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: var(--ebp-spacing-6);
  }

  &__stat {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  &__stat-value {
    font-size: var(--ebp-font-size-xl);
    font-weight: 600;
    color: var(--ebp-color-sidebar-text-active);
    font-variant-numeric: tabular-nums;
  }

  &__stat-label {
    font-size: var(--ebp-font-size-xs);
    color: var(--ebp-color-text-tertiary);
  }

  &__rule {
    width: 1px;
    height: 28px;
    background: var(--ebp-color-sidebar-border);
  }

  &__version {
    margin-inline-start: auto;
    color: var(--ebp-color-text-tertiary);
    font-size: var(--ebp-font-size-xs);
    font-variant-numeric: tabular-nums;
  }

  @media (max-width: 1180px) {
    padding: var(--ebp-spacing-6);

    &__headline {
      font-size: var(--ebp-font-size-2xl);
    }
  }
}
</style>
