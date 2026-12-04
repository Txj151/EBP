<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { createUser, updateUser, type RoleOption, type UserVO } from '../api/user'

const props = defineProps<{
  modelValue: boolean
  editing: UserVO | null
  roleOptions: RoleOption[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  saved: []
}>()

const { t } = useI18n()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = reactive({
  username: '',
  password: '',
  displayName: '',
  mobile: '',
  email: '',
  status: 1,
  roleIds: [] as string[]
})

const isEdit = computed(() => Boolean(props.editing))

const rules = computed<FormRules>(() => ({
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  displayName: [{ required: true, message: '请输入显示名称', trigger: 'blur' }],
  password: isEdit.value
    ? []
    : [
        { required: true, message: '请输入初始密码', trigger: 'blur' },
        { min: 8, message: '密码至少 8 位', trigger: 'blur' }
      ],
  roleIds: [{ required: true, message: '至少选择一个角色', trigger: 'change' }]
}))

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) {
      return
    }
    resetForm()
  }
)

function resetForm(): void {
  const editing = props.editing
  form.username = editing?.username ?? ''
  form.password = ''
  form.displayName = editing?.displayName ?? ''
  form.mobile = editing?.mobile ?? ''
  form.email = editing?.email ?? ''
  form.status = editing?.status ?? 1
  form.roleIds = editing
    ? props.roleOptions.filter((role) => editing.roleCodes.includes(role.roleCode)).map((r) => r.id)
    : []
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
    const payload = {
      username: form.username,
      displayName: form.displayName,
      mobile: form.mobile,
      email: form.email,
      status: form.status,
      roleIds: form.roleIds,
      ...(isEdit.value ? {} : { password: form.password })
    }
    if (isEdit.value && props.editing) {
      await updateUser(props.editing.id, payload)
    } else {
      await createUser(payload)
    }
    ElMessage.success(isEdit.value ? '保存成功' : '创建成功')
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <ElDialog
    :model-value="modelValue"
    :title="isEdit ? '编辑用户' : '新建用户'"
    width="520px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <ElForm ref="formRef" :model="form" :rules="rules" label-width="88px">
      <ElFormItem label="账号" prop="username">
        <ElInput v-model="form.username" :disabled="isEdit" placeholder="登录账号" />
      </ElFormItem>
      <ElFormItem v-if="!isEdit" label="初始密码" prop="password">
        <ElInput v-model="form.password" type="password" show-password placeholder="至少 8 位" />
      </ElFormItem>
      <ElFormItem label="显示名称" prop="displayName">
        <ElInput v-model="form.displayName" placeholder="用于界面展示" />
      </ElFormItem>
      <ElFormItem label="手机号">
        <ElInput v-model="form.mobile" placeholder="选填" />
      </ElFormItem>
      <ElFormItem label="邮箱">
        <ElInput v-model="form.email" placeholder="选填" />
      </ElFormItem>
      <ElFormItem label="状态">
        <ElSwitch v-model="form.status" :active-value="1" :inactive-value="0" />
      </ElFormItem>
      <ElFormItem label="角色" prop="roleIds">
        <ElSelect v-model="form.roleIds" multiple placeholder="至少选择一个角色" class="user-form__roles">
          <ElOption
            v-for="role in roleOptions"
            :key="role.id"
            :label="role.roleName"
            :value="role.id"
          />
        </ElSelect>
      </ElFormItem>
    </ElForm>

    <template #footer>
      <ElButton @click="emit('update:modelValue', false)">{{ t('common.cancel') }}</ElButton>
      <ElButton type="primary" :loading="submitting" @click="submit">
        {{ t('common.save') }}
      </ElButton>
    </template>
  </ElDialog>
</template>

<style scoped lang="scss">
.user-form__roles {
  width: 100%;
}
</style>
