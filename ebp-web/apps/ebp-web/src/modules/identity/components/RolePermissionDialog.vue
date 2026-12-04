<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { replaceRolePermissions, rolePermissionCodes } from '../api/role'
import { menuTree, type MenuNode } from '../api/menu-tree'

const props = defineProps<{
  modelValue: boolean
  roleId: string | null
  roleName: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const treeRef = ref()
const loading = ref(false)
const submitting = ref(false)
const tree = ref<TreeNode[]>([])
const nodeIndex = ref<Map<string, TreeNode>>(new Map())

const treeProps = { label: 'menuName', children: 'children' }

/**
 * node-key 只支持字段名，不能用函数。
 * 因此给每个节点补一个唯一且稳定的 key：有权限码用权限码，目录用菜单编码。
 */
interface TreeNode extends MenuNode {
  treeKey: string
}

const dialogTitle = computed(() => `分配权限 · ${props.roleName}`)

function toTreeData(nodes: MenuNode[]): TreeNode[] {
  return nodes.map((node) => ({
    ...node,
    treeKey: node.permissionCode || node.menuCode,
    children: toTreeData(node.children ?? []) as unknown as MenuNode[]
  }))
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible || !props.roleId) {
      return
    }
    loading.value = true
    try {
      const [treeData, checked] = await Promise.all([
        menuTree(),
        rolePermissionCodes(props.roleId)
      ])
      tree.value = toTreeData(treeData)
      const index = new Map<string, TreeNode>()
      collectIndex(tree.value, index)
      nodeIndex.value = index
      // 等树渲染完成再回显勾选，否则节点尚未生成导致勾选丢失
      await nextTick()
      treeRef.value?.setCheckedKeys(checked, false)
    } finally {
      loading.value = false
    }
  }
)

async function submit(): Promise<void> {
  if (!props.roleId || submitting.value) {
    return
  }
  submitting.value = true
  try {
    const checked: string[] = treeRef.value?.getCheckedKeys(false) ?? []
    const halfChecked: string[] = treeRef.value?.getHalfCheckedKeys() ?? []
    const codes = [...checked, ...halfChecked]
      .map((key) => nodeIndex.value.get(key)?.permissionCode)
      .filter((code): code is string => Boolean(code))
    await replaceRolePermissions(props.roleId, Array.from(new Set(codes)))
    ElMessage.success('权限已更新')
    emit('update:modelValue', false)
  } finally {
    submitting.value = false
  }
}

function collectIndex(nodes: TreeNode[], index: Map<string, TreeNode>): void {
  for (const node of nodes) {
    index.set(node.treeKey, node)
    collectIndex((node.children ?? []) as unknown as TreeNode[], index)
  }
}
</script>

<template>
  <ElDialog
    :model-value="modelValue"
    :title="dialogTitle"
    width="480px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div v-loading="loading" class="role-permission">
      <ElTree
        ref="treeRef"
        :data="tree"
        :props="treeProps"
        node-key="treeKey"
        show-checkbox
        default-expand-all
      />
    </div>

    <template #footer>
      <ElButton @click="emit('update:modelValue', false)">取消</ElButton>
      <ElButton type="primary" :loading="submitting" @click="submit">保存</ElButton>
    </template>
  </ElDialog>
</template>

<style scoped lang="scss">
.role-permission {
  max-height: 420px;
  overflow: auto;
}
</style>
