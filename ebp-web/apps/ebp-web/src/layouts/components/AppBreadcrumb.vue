<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

interface Crumb {
  title: string
  path: string
}

const route = useRoute()

const crumbs = computed<Crumb[]>(() => {
  const items: Crumb[] = []
  for (const record of route.matched) {
    const title = record.meta.title
    if (typeof title !== 'string' || title === '') {
      continue
    }
    items.push({ title, path: record.path })
  }
  return items
})
</script>

<template>
  <nav class="ebp-breadcrumb" aria-label="面包屑">
    <ol class="ebp-breadcrumb__list">
      <li v-for="(crumb, index) in crumbs" :key="crumb.path" class="ebp-breadcrumb__item">
        <span v-if="index === crumbs.length - 1" aria-current="page">{{ crumb.title }}</span>
        <span v-else>{{ crumb.title }}</span>
        <span v-if="index < crumbs.length - 1" class="ebp-breadcrumb__sep" aria-hidden="true">
          /
        </span>
      </li>
    </ol>
  </nav>
</template>

<style scoped lang="scss">
.ebp-breadcrumb {
  min-width: 0;

  &__list {
    display: flex;
    align-items: center;
    gap: var(--ebp-spacing-2);
    margin: 0;
    padding: 0;
    list-style: none;
  }

  &__item {
    display: inline-flex;
    align-items: center;
    gap: var(--ebp-spacing-2);
    font-size: var(--ebp-font-size-sm);
    color: var(--ebp-color-text-tertiary);
    white-space: nowrap;

    &:last-child {
      color: var(--ebp-color-text-primary);
      font-weight: 500;
    }
  }

  &__sep {
    color: var(--ebp-color-border-strong);
  }
}
</style>
