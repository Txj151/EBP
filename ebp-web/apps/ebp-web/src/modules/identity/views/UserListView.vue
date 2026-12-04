<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useI18n } from 'vue-i18n'
import UserEditDialog from '../components/UserEditDialog.vue'
import {
  deleteUser,
  pageUsers,
  resetUserPassword,
  roleOptions,
  updateUserStatus,
  type RoleOption,
  type UserVO
} from '../api/user'
import { useLoading } from '@/composables/useLoading'
import { usePermission } from '@/composables/usePermission'
import { useDict } from '@/composables/useDict'
import { formatDateTime } from '@/utils/format'

const { t } = useI18n()
const { loading, withLoading } = useLoading()
const { has } = usePermission()
const statusDict = useDict('iam_user_status')

const list = ref<UserVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const keyword = ref('')
const roles = ref<RoleOption[]>([])

const dialogVisible = ref(false)
const editing = ref<UserVO | null>(null)

const canCreate = computed(() => has('iam:user:create'))
const canUpdate = computed(() => has('iam:user:update'))
const canDelete = computed(() => has('iam:user:delete'))
const canResetPassword = computed(() => has('iam:user:reset-password'))

async function load(): Promise<void> {
  await withLoading(async () => {
    const result = await pageUsers(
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
  dialogVisible.value = true
}

function openEdit(row: UserVO): void {
  editing.value = row
  dialogVisible.value = true
}

async function toggleStatus(row: UserVO): Promise<void> {
  const next = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, next)
  ElMessage.success(next === 1 ? '已启用' : '已停用')
  await load()
}

async function resetPassword(row: UserVO): Promise<void> {
  const result = await ElMessageBox.prompt(
    `为 ${row.displayName || row.username} 设置新密码`,
    '重置密码',
    {
      inputType: 'password',
      inputPlaceholder: '至少 8 位',
      inputValidator: (value) => (value && value.length >= 8 ? true : '密码至少 8 位')
    }
  ).catch(() => null)
  if (!result) {
    return
  }
  await resetUserPassword(row.id, result.value)
  ElMessage.success('密码已重置')
}

async function remove(row: UserVO): Promise<void> {
  const confirmed = await ElMessageBox.confirm(
    `确认删除用户「${row.displayName || row.username}」？该账号将立即无法登录。`,
    '删除确认',
    { type: 'warning' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteUser(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(async () => {
  if (has('iam:user:assign-role')) {
    roles.value = await roleOptions()
  }
  await load()
})
</script>

<template>
  <div class="ebp-page">
    <div class="ebp-page__header">
      <div>
        <h2 class="ebp-page__title">{{ t('menu.identity') }}</h2>
        <p class="ebp-page__subtitle">账号、角色与访问控制</p>
      </div>
      <div class="ebp-page__toolbar">
        <ElInput
          v-model="keyword"
          placeholder="账号 / 显示名称"
          clearable
          class="user-list__search"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <ElButton type="primary" @click="handleSearch">{{ t('common.search') }}</ElButton>
        <ElButton v-if="canCreate" @click="openCreate">新建用户</ElButton>
      </div>
    </div>

    <ElTable v-loading="loading" :data="list" border class="user-list__table">
      <ElTableColumn prop="username" label="账号" min-width="140" />
      <ElTableColumn prop="displayName" label="显示名称" min-width="140" />
      <ElTableColumn label="角色" min-width="180">
        <template #default="{ row }">
          <ElTag v-for="name in row.roleNames" :key="name" size="small" class="user-list__tag">
            {{ name }}
          </ElTag>
          <span v-if="!row.roleNames?.length" class="ebp-text-muted">-</span>
        </template>
      </ElTableColumn>
      <ElTableColumn label="状态" width="100">
        <template #default="{ row }">
          <ElTag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ statusDict.label(row.status) }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="最后登录" min-width="170">
        <template #default="{ row }">
          <span class="ebp-num">{{ formatDateTime(row.lastLoginAt) }}</span>
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="240" fixed="right">
        <template #default="scope">
          <template v-for="row in [scope.row as UserVO]" :key="row.id">
            <ElButton v-if="canUpdate" link type="primary" @click="openEdit(row)">编辑</ElButton>
            <ElButton v-if="canUpdate" link type="primary" @click="toggleStatus(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </ElButton>
            <ElButton v-if="canResetPassword" link type="primary" @click="resetPassword(row)">
              重置密码
            </ElButton>
            <ElButton v-if="canDelete" link type="danger" @click="remove(row)">删除</ElButton>
          </template>
        </template>
      </ElTableColumn>
    </ElTable>

    <div class="user-list__pagination">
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

    <UserEditDialog
      v-model="dialogVisible"
      :editing="editing"
      :role-options="roles"
      @saved="load"
    />
  </div>
</template>

<style scoped lang="scss">
.user-list {
  &__search {
    width: 220px;
  }

  &__table {
    border: 1px solid var(--ebp-color-border);
    border-radius: var(--ebp-radius-sm);
  }

  &__tag {
    margin-inline-end: var(--ebp-spacing-1);
  }

  &__pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: var(--ebp-spacing-4);
  }
}
</style>
