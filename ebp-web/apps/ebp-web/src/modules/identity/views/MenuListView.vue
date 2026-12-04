<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { usePermission } from '@/composables/usePermission'
import { useLoading } from '@/composables/useLoading'
import { menuTree, type MenuNode } from '../api/menu-tree'
import { resolveView } from '@/router/dynamic'

const { loading, withLoading } = useLoading()
const { has } = usePermission()

const tree = ref<MenuNode[]>([])

/**
 * 校验组件路径能否被前端解析。
 * 后端存的是文件路径，前端目录重构会导致失效，因此提供即时反馈。
 */
interface CheckResult {
  total: number
  broken: string[]
}

const checkResult = ref<CheckResult | null>(null)

function collectRoutes(nodes: MenuNode[], out: MenuNode[] = []): MenuNode[] {
  for (const node of nodes) {
    if (node.menuType !== 3 && node.component) {
      out.push(node)
    }
    collectRoutes(node.children ?? [], out)
  }
  return out
}

function verifyComponents(): void {
  const routes = collectRoutes(tree.value)
  const broken: string[] = []
  for (const node of routes) {
    try {
      resolveView(node.component)
    } catch {
      broken.push(`${node.menuName}（${node.component}）`)
    }
  }
  checkResult.value = { total: routes.length, broken }
}

function menuTypeLabel(type: number): string {
  if (type === 1) {
    return '目录'
  }
  if (type === 2) {
    return '菜单'
  }
  return '按钮'
}

onMounted(async () => {
  await withLoading(async () => {
    tree.value = await menuTree()
  })
})
</script>

<template>
  <div class="ebp-page">
    <div class="ebp-page__header">
      <div>
        <h2 class="ebp-page__title">菜单管理</h2>
        <p class="ebp-page__subtitle">菜单结构决定前端动态路由与导航</p>
      </div>
      <div class="ebp-page__toolbar">
        <ElButton @click="verifyComponents">校验组件路径</ElButton>
      </div>
    </div>

    <ElAlert
      v-if="checkResult"
      :type="checkResult.broken.length === 0 ? 'success' : 'warning'"
      :closable="true"
      show-icon
      @close="checkResult = null"
    >
      <template v-if="checkResult.broken.length === 0">
        共 {{ checkResult.total }} 个路由节点，组件路径全部可解析。
      </template>
      <template v-else>
        共 {{ checkResult.total }} 个路由节点，{{ checkResult.broken.length }} 个无法解析：
        {{ checkResult.broken.join('；') }}
      </template>
    </ElAlert>

    <ElTable
      v-loading="loading"
      :data="tree"
      row-key="id"
      border
      default-expand-all
      :tree-props="{ children: 'children' }"
      class="menu-list__table"
    >
      <ElTableColumn prop="menuName" label="菜单名称" min-width="180" />
      <ElTableColumn prop="menuCode" label="菜单编码" min-width="180" />
      <ElTableColumn label="类型" width="90">
        <template #default="{ row }">
          <ElTag :type="row.menuType === 1 ? 'info' : row.menuType === 2 ? 'primary' : 'warning'" size="small">
            {{ menuTypeLabel(row.menuType) }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="path" label="路由路径" min-width="140" />
      <ElTableColumn prop="component" label="组件路径" min-width="260" show-overflow-tooltip />
      <ElTableColumn prop="permissionCode" label="权限码" min-width="170" />
      <ElTableColumn prop="sortNo" label="排序" width="70" />
    </ElTable>

    <p class="menu-list__hint">
      提示：菜单由数据库驱动，当前版本暂不提供界面编辑，新增页面需同时更新菜单表与前端组件。
      <span v-if="!has('iam:menu:update')">（当前账号无编辑权限）</span>
    </p>
  </div>
</template>

<style scoped lang="scss">
.menu-list {
  &__table {
    border: 1px solid var(--ebp-color-border);
    border-radius: var(--ebp-radius-sm);
  }

  &__hint {
    margin-top: var(--ebp-spacing-3);
    color: var(--ebp-color-text-tertiary);
    font-size: var(--ebp-font-size-xs);
  }
}
</style>
