<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import {
  ElButton,
  ElCheckbox,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  type FormInstance,
  type FormRules
} from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{ loading?: boolean }>(), { loading: false })

const emit = defineEmits<{
  submit: [payload: { username: string; password: string; remember: boolean }]
}>()

const { t } = useI18n()
const formRef = ref<FormInstance>()

const form = reactive({
  username: '',
  password: '',
  remember: true
})

const rules: FormRules = {
  username: [{ required: true, message: t('login.usernameRequired'), trigger: 'blur' }],
  password: [{ required: true, message: t('login.passwordRequired'), trigger: 'blur' }]
}

async function handleSubmit(): Promise<void> {
  if (!formRef.value || props.loading) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  emit('submit', { username: form.username, password: form.password, remember: form.remember })
}
</script>

<template>
  <ElForm
    ref="formRef"
    :model="form"
    :rules="rules"
    label-position="top"
    size="large"
    class="ebp-login-form"
    @submit.prevent="handleSubmit"
  >
    <ElFormItem :label="t('login.username')" prop="username">
      <ElInput
        v-model="form.username"
        autocomplete="username"
        :placeholder="t('login.usernamePlaceholder')"
        :disabled="loading"
      >
        <template #prefix>
          <ElIcon><User /></ElIcon>
        </template>
      </ElInput>
    </ElFormItem>

    <ElFormItem :label="t('login.password')" prop="password">
      <ElInput
        v-model="form.password"
        type="password"
        show-password
        autocomplete="current-password"
        :placeholder="t('login.passwordPlaceholder')"
        :disabled="loading"
        @keyup.enter="handleSubmit"
      >
        <template #prefix>
          <ElIcon><Lock /></ElIcon>
        </template>
      </ElInput>
    </ElFormItem>

    <div class="ebp-login-form__row">
      <ElCheckbox v-model="form.remember" :disabled="loading">
        {{ t('login.remember') }}
      </ElCheckbox>
      <a class="ebp-login-form__link" href="#" @click.prevent>{{ t('login.forgot') }}</a>
    </div>

    <ElButton
      type="primary"
      native-type="submit"
      :loading="loading"
      class="ebp-login-form__submit"
    >
      {{ loading ? t('login.submitting') : t('login.submit') }}
    </ElButton>

    <p class="ebp-login-form__hint">{{ t('login.ssoHint') }}</p>
  </ElForm>
</template>

<style scoped lang="scss">
.ebp-login-form {
  display: flex;
  flex-direction: column;
  gap: var(--ebp-spacing-1);

  :deep(.el-form-item) {
    margin-bottom: var(--ebp-spacing-5);
  }

  :deep(.el-form-item__label) {
    padding-bottom: var(--ebp-spacing-1);
    font-size: var(--ebp-font-size-sm);
    font-weight: 500;
  }

  :deep(.el-input__prefix) {
    color: var(--ebp-color-text-tertiary);
  }

  &__row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: var(--ebp-spacing-3);
    margin-bottom: var(--ebp-spacing-6);
  }

  &__link {
    font-size: var(--ebp-font-size-sm);
    color: var(--ebp-color-primary);
  }

  &__submit {
    width: 100%;
    height: 42px;
    font-size: var(--ebp-font-size-base);
    font-weight: 600;
    letter-spacing: 0.02em;
  }

  &__hint {
    margin-top: var(--ebp-spacing-4);
    color: var(--ebp-color-text-tertiary);
    font-size: var(--ebp-font-size-xs);
    text-align: center;
  }
}
</style>
