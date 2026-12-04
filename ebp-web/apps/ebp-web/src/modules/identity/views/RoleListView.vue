<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import RolePermissionDialog from '../components/RolePermissionDialog.vue'
import {
  createRole,
  deleteRole,
  pageRoles,
  updateRole,
  type RoleVO
} from '../api/role'
import { useLoading } from '@/composables/useLoading'
import { usePermission } from '@/composables/usePermission'
import { useDict } from '@/composables/useDict'

const { loading, withLoading } = useLoading()
const { has } = usePermission()
const statusDict = useDict('iam_role_status')
const scopeDict = useDict('iam_data_scope')

const list = ref<RoleVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const keyword = ref('')

const canCreate = computed(() => has('iam:role:create'))
const canUpdate = computed(() => has('iam:role:update'))
const canDelete = computed(() => has('iam:role:delete'))
const canAssign = computed(() => has('iam:role:assign-permission'))

const dialogVisible = ref(false)
const editing = ref<RoleVO | null>(null)
const formRef = ref<FormInstance>()
const submitting = ref(false)

const permissionVisible = ref(false)
const permissionRole = ref<RoleVO | null>(null)

const form = reactive({
  roleCode: '',
  roleName: '',
  dataScope: 1,
  status: 1,
  remark: ''
})

const rules: FormRules = {
  roleCode: [
    { required: true, message: '请输入角色编码', trigger: 'blur' },
    { pattern: /^[a-z0-9_-]{2,32}$/, message: '仅小写字母、数字、下划线和中划线', trigger: 'blur' }
  ],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const BUILTIN_ROLES = ['platform_admin', 'tenant_admin', 'viewer']

function isBuiltin(row: RoleVO): boolean {
  return BUILTIN_ROLES.includes(row.roleCode)
}

async function load(): Promise<void> {
  await withLoading(async () => {
    const result = await pageRoles(
      { pageNum: pageNum.value, pageSize: pageSize.value },
      keyword.value
    )
    list.value = result.list
    total.value = result.total
  })
}

function handleSearch(): void {
  pageNum.value = 1
  void load()
}

function openCreate(): void {
  editing.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: RoleVO): void {
  editing.value = row
  form.roleCode = row.roleCode
  form.roleName = row.roleName
  form.dataScope = row.dataScope ?? 1
  form.status = row.status ?? 1
  form.remark = row.remark ?? ''
  dialogVisible.value = true
}

function resetForm(): void {
  form.roleCode = ''
  form.roleName = ''
  form.dataScope = 1
  form.status = 1
  form.remark = ''
  formRef.value?.clearValidate()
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
      await updateRole(editing.value.id, { ...form })
    } else {
      await createRole({ ...form })
    }
    ElMessage.success(editing.value ? '保存成功' : '创建成功')
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function remove(row: RoleVO): Promise<void> {
  const confirmed = await ElMessageBox.confirm(
    `确认删除角色「${row.roleName}」？已分配该角色的用户将失去对应权限。`,
    '删除确认',
    { type: 'warning' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteRole(row.id)
  ElMessage.success('已删除')
  await load()
}

function openPermission(row: RoleVO): void {
  permissionRole.value = row
  permissionVisible.value = true
}

onMounted(load)
</script>

<template>
  <div class="ebp-page">
    <div class="ebp-page__header">
      <div>
        <h2 class="ebp-page__title">角色管理</h2>
        <p class="ebp-page__subtitle">角色定义与权限分配</p>
      </div>
      <div class="ebp-page__toolbar">
        <ElInput
          v-model="keyword"
          placeholder="角色名称 / 编码"
          clearable
          class="role-list__search"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <ElButton type="primary" @click="handleSearch">查询</ElButton>
        <ElButton v-if="canCreate" @click="openCreate">新建角色</ElButton>
      </div>
    </div>

    <ElTable v-loading="loading" :data="list" border class="role-list__table">
      <ElTableColumn prop="roleCode" label="角色编码" min-width="160" />
      <ElTableColumn prop="roleName" label="角色名称" min-width="140" />
      <ElTableColumn label="数据范围" min-width="130">
        <template #default="{ row }">{{ scopeDict.label(row.dataScope) }}</template>
      </ElTableColumn>
      <ElTableColumn label="状态" width="100">
        <template #default="{ row }">
          <ElTag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ statusDict.label(row.status) }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn prop="remark" label="备注" min-width="180" show-overflow-tooltip />
      <ElTableColumn label="操作" width="240" fixed="right">
        <template #default="scope">
          <template v-for="row in [scope.row as RoleVO]" :key="row.id">
            <ElButton v-if="canAssign" link type="primary" @click="openPermission(row)">
              分配权限
            </ElButton>
            <ElButton
              v-if="canUpdate"
              link
              type="primary"
              :disabled="isBuiltin(row)"
              @click="openEdit(row)"
            >
              编辑
            </ElButton>
            <ElButton
              v-if="canDelete"
              link
              type="danger"
              :disabled="isBuiltin(row)"
              @click="remove(row)"
            >
              删除
            </ElButton>
          </template>
        </template>
      </ElTableColumn>
    </ElTable>

    <div class="role-list__pagination">
      <ElPagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        @current-change="load"
        @size-change="handleSearch"
      />
    </div>

    <ElDialog
      v-model="dialogVisible"
      :title="editing ? '编辑角色' : '新建角色'"
      width="480px"
    >
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="88px">
        <ElFormItem label="角色编码" prop="roleCode">
          <ElInput v-model="form.roleCode" :disabled="Boolean(editing)" placeholder="如 auditor" />
        </ElFormItem>
        <ElFormItem label="角色名称" prop="roleName">
          <ElInput v-model="form.roleName" placeholder="如 审计员" />
        </ElFormItem>
        <ElFormItem label="数据范围">
          <ElSelect v-model="form.dataScope" class="role-list__full">
            <ElOption
              v-for="item in scopeDict.items.value"
              :key="item.value"
              :label="item.label"
              :value="Number(item.value)"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="状态">
          <ElSwitch v-model="form.status" :active-value="1" :inactive-value="0" />
        </ElFormItem>
        <ElFormItem label="备注">
          <ElInput v-model="form.remark" type="textarea" :rows="2" maxlength="255" show-word-limit />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" :loading="submitting" @click="submit">保存</ElButton>
      </template>
    </ElDialog>

    <RolePermissionDialog
      v-model="permissionVisible"
      :role-id="permissionRole?.id ?? null"
      :role-name="permissionRole?.roleName ?? ''"
    />
  </div>
</template>

<style scoped lang="scss">
.role-list {
  &__search {
    width: 220px;
  }

  &__table {
    border: 1px solid var(--ebp-color-border);
    border-radius: var(--ebp-radius-sm);
  }

  &__pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: var(--ebp-spacing-4);
  }

  &__full {
    width: 100%;
  }
}
</style>
