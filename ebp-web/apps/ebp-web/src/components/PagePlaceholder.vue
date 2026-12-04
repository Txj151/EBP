<script setup lang="ts">
withDefaults(
  defineProps<{
    title: string
    description?: string
  }>(),
  { description: '' }
)
</script>

<template>
  <div class="ebp-page ebp-placeholder">
    <div class="ebp-placeholder__body">
      <span class="ebp-placeholder__tag" aria-hidden="true" />
      <h2 class="ebp-placeholder__title">{{ title }}</h2>
      <p class="ebp-placeholder__desc">{{ description }}</p>
      <slot />
    </div>
  </div>
</template>

<style scoped lang="scss">
.ebp-placeholder {
  min-height: 320px;
  justify-content: center;

  &__body {
    display: flex;
    max-width: 520px;
    flex-direction: column;
    gap: var(--ebp-spacing-2);
  }

  &__tag {
    width: 32px;
    height: 3px;
    margin-bottom: var(--ebp-spacing-3);
    background: var(--ebp-color-primary);
  }

  &__title {
    font-size: var(--ebp-font-size-lg);
    font-weight: 600;
  }

  &__desc {
    color: var(--ebp-color-text-tertiary);
    font-size: var(--ebp-font-size-sm);
    line-height: var(--ebp-line-height-relaxed);
  }
}
</style>
