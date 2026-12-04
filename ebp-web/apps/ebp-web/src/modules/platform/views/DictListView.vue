<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { fetchDicts, listDictTypes, type DictItem, type DictTypeVO } from '../api/dict'
import { useLoading } from '@/composables/useLoading'

const { t } = useI18n()
const { loading, withLoading } = useLoading()

const types = ref<DictTypeVO[]>([])
const selected = ref<string>('')
const items = ref<DictItem[]>([])

async function loadTypes(): Promise<void> {
  await withLoading(async () => {
    types.value = await listDictTypes()
    if (types.value.length > 0) {
      await selectType(types.value[0]!.dictCode)
    }
  })
}

async function selectType(dictCode: string): Promise<void> {
  selected.value = dictCode
  const results = await fetchDicts([dictCode])
  items.value = results[0]?.items ?? []
}

onMounted(loadTypes)
</script>

<template>
  <div class="ebp-page">
    <div class="ebp-page__header">
      <div>
        <h2 class="ebp-page__title">{{ t('menu.platform') }}</h2>
        <p class="ebp-page__subtitle">字典驱动状态与类型，业务代码不硬编码枚举</p>
      </div>
    </div>

    <div v-loading="loading" class="dict-list">
      <aside class="dict-list__types">
        <button
          v-for="type in types"
          :key="type.dictCode"
          type="button"
          class="dict-list__type"
          :class="{ 'is-active': selected === type.dictCode }"
          @click="selectType(type.dictCode)"
        >
          <span class="dict-list__type-name">{{ type.dictName }}</span>
          <span class="dict-list__type-code">{{ type.dictCode }}</span>
        </button>
        <p v-if="types.length === 0" class="ebp-text-muted">暂无字典类型</p>
      </aside>

      <section class="dict-list__items">
        <ElTable :data="items" border>
          <ElTableColumn prop="value" label="字典值" width="140" />
          <ElTableColumn prop="label" label="显示名称" min-width="180" />
          <ElTableColumn prop="sortNo" label="排序" width="90" />
        </ElTable>
        <p v-if="items.length === 0" class="dict-list__empty ebp-text-muted">该字典暂无字典项</p>
      </section>
    </div>
  </div>
</template>

<style scoped lang="scss">
.dict-list {
  display: grid;
  min-height: 320px;
  grid-template-columns: 240px minmax(0, 1fr);
  gap: var(--ebp-spacing-4);

  &__types {
    display: flex;
    flex-direction: column;
    gap: var(--ebp-spacing-1);
    padding: var(--ebp-spacing-2);
    border: 1px solid var(--ebp-color-border);
    border-radius: var(--ebp-radius-sm);
    background: var(--ebp-color-bg-container);
  }

  &__type {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 2px;
    padding: var(--ebp-spacing-2) var(--ebp-spacing-3);
    border: 0;
    border-radius: var(--ebp-radius-sm);
    background: transparent;
    text-align: start;
    cursor: pointer;

    &:hover {
      background: var(--ebp-color-bg-subtle);
    }

    &.is-active {
      background: var(--ebp-color-primary-soft);
      color: var(--ebp-color-primary);
    }
  }

  &__type-name {
    font-size: var(--ebp-font-size-sm);
    font-weight: 500;
  }

  &__type-code {
    font-size: var(--ebp-font-size-xs);
    color: var(--ebp-color-text-tertiary);
  }

  &__items {
    min-width: 0;
  }

  &__empty {
    margin-top: var(--ebp-spacing-3);
    font-size: var(--ebp-font-size-sm);
  }

  @media (max-width: 900px) {
    grid-template-columns: 1fr;
  }
}
</style>
