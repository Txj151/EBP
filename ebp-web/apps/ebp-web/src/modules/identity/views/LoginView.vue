<script setup lang="ts">
import { ref } from 'vue'
import { ElAlert, ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import LoginBrandPanel from '../components/LoginBrandPanel.vue'
import LoginForm from '../components/LoginForm.vue'
import { loginApi } from '../api/identity'
import { useUserStore } from '@/stores/user'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const errorMessage = ref('')

async function handleSubmit(payload: { username: string; password: string }): Promise<void> {
  loading.value = true
  errorMessage.value = ''
  try {
    const result = await loginApi(payload)
    userStore.setTokens(result.accessToken, result.refreshToken)
    userStore.setProfile({
      id: result.userId,
      username: payload.username,
      displayName: result.displayName,
      tenantId: result.tenantId
    })
    userStore.setPermissions(result.permissions)
    userStore.setRoles(result.roles)

    ElMessage.success(t('login.success'))
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    await router.replace(redirect)
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : t('login.failed')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="ebp-login">
    <LoginBrandPanel class="ebp-login__brand" />

    <section class="ebp-login__panel">
      <div class="ebp-login__inner">
        <div class="ebp-login__mobile-brand">
          <span class="ebp-login__mobile-mark" aria-hidden="true">E</span>
          <span>EBP</span>
        </div>

        <header class="ebp-login__head">
          <h1 class="ebp-login__title">{{ t('login.title') }}</h1>
          <p class="ebp-login__subtitle">{{ t('login.subtitle') }}</p>
        </header>

        <ElAlert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          :closable="false"
          show-icon
          class="ebp-login__alert"
        />

        <LoginForm :loading="loading" @submit="handleSubmit" />

        <footer class="ebp-login__foot">
          <span>{{ t('login.support') }}</span>
          <a class="ebp-login__foot-link" href="#" @click.prevent>{{ t('login.contact') }}</a>
        </footer>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.ebp-login {
  display: grid;
  min-height: 100vh;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr);
  background: var(--ebp-color-bg-page);

  &__brand {
    min-height: 100vh;
  }

  &__panel {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: var(--ebp-spacing-8);
    background: var(--ebp-color-bg-container);
  }

  &__inner {
    width: 100%;
    max-width: 380px;
  }

  &__mobile-brand {
    display: none;
    align-items: center;
    gap: var(--ebp-spacing-2);
    margin-bottom: var(--ebp-spacing-8);
    font-size: var(--ebp-font-size-lg);
    font-weight: 600;
    letter-spacing: 0.06em;
    color: var(--ebp-color-text-primary);
  }

  &__mobile-mark {
    display: grid;
    width: 28px;
    height: 28px;
    border-radius: var(--ebp-radius-sm);
    background: var(--ebp-color-primary);
    color: var(--ebp-color-text-inverse);
    font-size: var(--ebp-font-size-base);
    font-weight: 700;
    place-items: center;
  }

  &__head {
    margin-bottom: var(--ebp-spacing-8);
  }

  &__title {
    font-size: var(--ebp-font-size-2xl);
    font-weight: 600;
    color: var(--ebp-color-text-primary);
    letter-spacing: -0.01em;
  }

  &__subtitle {
    margin-top: var(--ebp-spacing-2);
    color: var(--ebp-color-text-tertiary);
    font-size: var(--ebp-font-size-sm);
  }

  &__alert {
    margin-bottom: var(--ebp-spacing-5);
  }

  &__foot {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: var(--ebp-spacing-2);
    margin-top: var(--ebp-spacing-8);
    padding-top: var(--ebp-spacing-4);
    border-top: 1px solid var(--ebp-color-border);
    color: var(--ebp-color-text-tertiary);
    font-size: var(--ebp-font-size-xs);
  }

  &__foot-link {
    font-size: var(--ebp-font-size-xs);
  }

  @media (max-width: 1024px) {
    grid-template-columns: minmax(0, 0.9fr) minmax(0, 1fr);

    &__panel {
      padding: var(--ebp-spacing-6);
    }
  }

  @media (max-width: 860px) {
    grid-template-columns: 1fr;

    &__brand {
      display: none;
    }

    &__mobile-brand {
      display: flex;
    }

    &__panel {
      min-height: 100vh;
      padding: var(--ebp-spacing-6) var(--ebp-spacing-4);
    }

    &__title {
      font-size: var(--ebp-font-size-xl);
    }
  }
}
</style>
