<script setup lang="ts">
import { ElOption, ElSelect } from 'element-plus'
import { OfficeBuilding } from '@element-plus/icons-vue'
import { useTenantStore } from '@/stores/tenant'

const tenantStore = useTenantStore()

function onChange(value: string): void {
  tenantStore.setCurrentTenant(value)
}
</script>

<template>
  <ElSelect
    :model-value="tenantStore.currentTenant"
    class="ebp-tenant-switcher"
    size="small"
    :teleported="true"
    @change="onChange"
  >
    <template #prefix>
      <OfficeBuilding />
    </template>
    <ElOption
      v-for="tenant in tenantStore.tenants"
      :key="tenant.id"
      :label="tenant.name"
      :value="tenant.id"
    />
    <ElOption v-if="tenantStore.tenants.length === 0" label="平台（全部租户）" value="0" />
  </ElSelect>
</template>

<style scoped lang="scss">
.ebp-tenant-switcher {
  width: 168px;

  :deep(.el-select__wrapper) {
    box-shadow: none;
    background: transparent;
    font-size: var(--ebp-font-size-sm);
  }

  :deep(.el-select__wrapper:hover) {
    box-shadow: 0 0 0 1px var(--ebp-color-border) inset;
  }
}
</style>
