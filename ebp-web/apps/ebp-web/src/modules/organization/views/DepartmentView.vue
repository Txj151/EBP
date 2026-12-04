<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useI18n } from 'vue-i18n'
import {
  createDepartment,
  deleteDepartment,
  departmentTree,
  updateDepartment,
  type DepartmentNode
} from '../api/department'
import { useLoading } from '@/composables/useLoading'
import { usePermission } from '@/composables/usePermission'

const { t } = useI18n()
const { loading, withLoading } = useLoading()
const { has } = usePermission()

const tree = ref<DepartmentNode[]>([])
const flat = ref<DepartmentNode[]>([])

const dialogVisible = ref(false)
const editing = ref<DepartmentNode | null>(null)
const formRef = ref<FormInstance>()
const submitting = ref(false)

const canCreate = computed(() => has('org:department:create'))
const canUpdate = computed(() => has('org:department:update'))
const canDelete = computed(() => has('org:department:delete'))

const form = reactive({
  deptCode: '',
  deptName: '',
  parentId: '0',
  leaderId: '0',
  sortNo: 0,
  status: 1
})

const rules: FormRules = {
  deptCode: [
    { required: true, message: '请输入部门编码', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_-]{2,64}$/, message: '仅字母、数字、下划线和中划线', trigger: 'blur' }
  ],
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

/**
 * 上级部门选项：编辑时排除自身及其子树，避免形成环。
 */
const parentOptions = computed(() => {
  const current = editing.value
  if (!current) {
    return flat.value
  }
  const excluded = new Set<string>()
  const collect = (nodes: DepartmentNode[]): void => {
    for (const node of nodes) {
      excluded.add(node.id)
      collect(node.children ?? [])
    }
  }
  const findSelf = (nodes: DepartmentNode[]): DepartmentNode | null => {
    for (const node of nodes) {
      if (node.id === current.id) {
        return node
      }
      const nested = findSelf(node.children ?? [])
      if (nested) {
        return nested
      }
    }
    return null
  }
  const self = findSelf(tree.value)
  if (self) {
    collect([self])
  }
  return flat.value.filter((node) => !excluded.has(node.id))
})

function flatten(nodes: DepartmentNode[], out: DepartmentNode[] = []): DepartmentNode[] {
  for (const node of nodes) {
    out.push(node)
    flatten(node.children ?? [], out)
  }
  return out
}

async function load(): Promise<void> {
  await withLoading(async () => {
    tree.value = await departmentTree()
    flat.value = flatten(tree.value)
  })
}

function openCreate(parent?: DepartmentNode): void {
  editing.value = null
  form.deptCode = ''
  form.deptName = ''
  form.parentId = parent?.id ?? '0'
  form.leaderId = '0'
  form.sortNo = 0
  form.status = 1
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

function openEdit(row: DepartmentNode): void {
  editing.value = row
  form.deptCode = row.deptCode
  form.deptName = row.deptName
  form.parentId = row.parentId
  form.leaderId = row.leaderId
  form.sortNo = row.sortNo
  form.status = row.status
  dialogVisible.value = true
}

async function submit(): Promise<void> {
  if (!formRef.value || submitting.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    if (editing.value) {
      await updateDepartment(editing.value.id, { ...form })
    } else {
      await createDepartment({ ...form })
    }
    ElMessage.success(editing.value ? '保存成功' : '创建成功')
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function remove(row: DepartmentNode): Promise<void> {
  const confirmed = await ElMessageBox.confirm(
    `确认删除部门「${row.deptName}」？存在下级部门或成员时无法删除。`,
    '删除确认',
    { type: 'warning' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteDepartment(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="ebp-page">
    <div class="ebp-page__header">
      <div>
        <h2 class="ebp-page__title">{{ t('menu.organization') }}</h2>
        <p class="ebp-page__subtitle">部门层级决定数据权限范围</p>
      </div>
      <div class="ebp-page__toolbar">
        <ElButton v-if="canCreate" @click="openCreate()">新建部门</ElButton>
      </div>
    </div>

    <ElTable
      v-loading="loading"
      :data="tree"
      row-key="id"
      border
      default-expand-all
      :tree-props="{ children: 'children' }"
      class="dept-list__table"
    >
      <ElTableColumn prop="deptName" label="部门名称" min-width="200" />
      <ElTableColumn prop="deptCode" label="部门编码" min-width="150" />
      <ElTableColumn prop="sortNo" label="排序" width="80" />
      <ElTableColumn label="状态" width="100">
        <template #default="{ row }">
          <ElTag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="260" fixed="right">
        <template #default="scope">
          <template v-for="row in [scope.row as DepartmentNode]" :key="row.id">
            <ElButton v-if="canCreate" link type="primary" @click="openCreate(row)">
              新增下级
            </ElButton>
            <ElButton v-if="canUpdate" link type="primary" @click="openEdit(row)">编辑</ElButton>
            <ElButton v-if="canDelete" link type="danger" @click="remove(row)">删除</ElButton>
          </template>
        </template>
      </ElTableColumn>
    </ElTable>

    <ElDialog v-model="dialogVisible" :title="editing ? '编辑部门' : '新建部门'" width="480px">
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="88px">
        <ElFormItem label="上级部门">
          <ElSelect v-model="form.parentId" class="dept-list__full">
            <ElOption label="（顶级）" value="0" />
            <ElOption
              v-for="item in parentOptions"
              :key="item.id"
              :label="item.deptName"
              :value="item.id"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="部门编码" prop="deptCode">
          <ElInput v-model="form.deptCode" placeholder="如 TECH" />
        </ElFormItem>
        <ElFormItem label="部门名称" prop="deptName">
          <ElInput v-model="form.deptName" placeholder="如 技术部" />
        </ElFormItem>
        <ElFormItem label="排序">
          <ElInputNumber v-model="form.sortNo" :min="0" :max="9999" />
        </ElFormItem>
        <ElFormItem label="状态">
          <ElSwitch v-model="form.status" :active-value="1" :inactive-value="0" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">{{ t('common.cancel') }}</ElButton>
        <ElButton type="primary" :loading="submitting" @click="submit">
          {{ t('common.save') }}
        </ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<style scoped lang="scss">
.dept-list {
  &__table {
    border: 1px solid var(--ebp-color-border);
    border-radius: var(--ebp-radius-sm);
  }

  &__full {
    width: 100%;
  }
}
</style>
