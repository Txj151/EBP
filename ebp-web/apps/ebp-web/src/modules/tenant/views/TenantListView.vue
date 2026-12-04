<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useI18n } from 'vue-i18n'
import {
  createTenant,
  deleteTenant,
  pageTenants,
  updateTenant,
  updateTenantStatus
} from '../api/tenant'
import type { TenantVO } from '../types'
import { useLoading } from '@/composables/useLoading'
import { usePermission } from '@/composables/usePermission'
import { useDict } from '@/composables/useDict'
import { formatDateTime } from '@/utils/format'

const { t } = useI18n()
const { loading, withLoading } = useLoading()
const { has } = usePermission()
const statusDict = useDict('tenant_status')

const list = ref<TenantVO[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const keyword = ref('')

const dialogVisible = ref(false)
const editing = ref<TenantVO | null>(null)
const formRef = ref<FormInstance>()
const submitting = ref(false)

const canCreate = computed(() => has('tenant:info:create'))
const canUpdate = computed(() => has('tenant:info:update'))
const canToggle = computed(() => has('tenant:info:toggle'))
const canDelete = computed(() => has('tenant:info:delete'))

const form = reactive({
  tenantCode: '',
  tenantName: '',
  contactName: '',
  contactPhone: ''
})

const rules: FormRules = {
  tenantCode: [
    { required: true, message: '请输入租户编码', trigger: 'blur' },
    {
      pattern: /^[a-z0-9-]{2,32}$/,
      message: '仅小写字母、数字和中划线，长度 2-32',
      trigger: 'blur'
    }
  ],
  tenantName: [{ required: true, message: '请输入租户名称', trigger: 'blur' }]
}

async function load(): Promise<void> {
  await withLoading(async () => {
    const result = await pageTenants(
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
  form.tenantCode = ''
  form.tenantName = ''
  form.contactName = ''
  form.contactPhone = ''
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

function openEdit(row: TenantVO): void {
  editing.value = row
  form.tenantCode = row.tenantCode
  form.tenantName = row.tenantName
  form.contactName = row.contactName
  form.contactPhone = row.contactPhone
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
      await updateTenant(editing.value.id, {
        tenantName: form.tenantName,
        contactName: form.contactName,
        contactPhone: form.contactPhone
      })
    } else {
      await createTenant({ ...form })
    }
    ElMessage.success(editing.value ? '保存成功' : '创建成功')
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row: TenantVO): Promise<void> {
  const next = row.status === 1 ? 2 : 1
  await updateTenantStatus(row.id, next)
  ElMessage.success(next === 1 ? '已启用' : '已停用')
  await load()
}

async function remove(row: TenantVO): Promise<void> {
  const confirmed = await ElMessageBox.confirm(
    `确认删除租户「${row.tenantName}」？该操作不可撤销。`,
    '删除确认',
    { type: 'warning' }
  ).catch(() => false)
  if (!confirmed) {
    return
  }
  await deleteTenant(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="ebp-page">
    <div class="ebp-page__header">
      <div>
        <h2 class="ebp-page__title">{{ t('menu.tenant') }}</h2>
        <p class="ebp-page__subtitle">租户编码、订阅与配额</p>
      </div>
      <div class="ebp-page__toolbar">
        <ElInput
          v-model="keyword"
          placeholder="租户名称 / 编码"
          clearable
          class="tenant-list__search"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <ElButton type="primary" @click="handleSearch">{{ t('common.search') }}</ElButton>
        <ElButton v-if="canCreate" @click="openCreate">{{ t('common.create') }}</ElButton>
      </div>
    </div>

    <ElTable v-loading="loading" :data="list" border class="tenant-list__table">
      <ElTableColumn prop="tenantCode" label="租户编码" min-width="140" />
      <ElTableColumn prop="tenantName" label="租户名称" min-width="180" />
      <ElTableColumn prop="contactName" label="联系人" min-width="120" />
      <ElTableColumn prop="contactPhone" label="联系电话" min-width="140" />
      <ElTableColumn label="状态" width="100">
        <template #default="{ row }">
          <ElTag :type="row.status === 1 ? 'success' : row.status === 2 ? 'info' : 'warning'" size="small">
            {{ statusDict.label(row.status) }}
          </ElTag>
        </template>
      </ElTableColumn>
      <ElTableColumn label="创建时间" min-width="170">
        <template #default="{ row }">
          <span class="ebp-num">{{ formatDateTime(row.createdAt) }}</span>
        </template>
      </ElTableColumn>
      <ElTableColumn label="操作" width="220" fixed="right">
        <template #default="scope">
          <template v-for="row in [scope.row as TenantVO]" :key="row.id">
            <ElButton v-if="canUpdate" link type="primary" @click="openEdit(row)">编辑</ElButton>
            <ElButton v-if="canToggle" link type="primary" @click="toggleStatus(row)">
              {{ row.status === 1 ? '停用' : '启用' }}
            </ElButton>
            <ElButton v-if="canDelete" link type="danger" @click="remove(row)">删除</ElButton>
          </template>
        </template>
      </ElTableColumn>
    </ElTable>

    <div class="tenant-list__pagination">
      <ElPagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50, 100]"
        @current-change="load"
        @size-change="handleSearch"
      />
    </div>

    <ElDialog
      v-model="dialogVisible"
      :title="editing ? '编辑租户' : '新建租户'"
      width="480px"
    >
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="88px">
        <ElFormItem label="租户编码" prop="tenantCode">
          <ElInput
            v-model="form.tenantCode"
            :disabled="Boolean(editing)"
            placeholder="如 acme-corp"
          />
        </ElFormItem>
        <ElFormItem label="租户名称" prop="tenantName">
          <ElInput v-model="form.tenantName" placeholder="企业全称" />
        </ElFormItem>
        <ElFormItem label="联系人">
          <ElInput v-model="form.contactName" placeholder="选填" />
        </ElFormItem>
        <ElFormItem label="联系电话">
          <ElInput v-model="form.contactPhone" placeholder="选填" />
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
.tenant-list {
  &__search {
    width: 240px;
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
}
</style>
