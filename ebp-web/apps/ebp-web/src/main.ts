import { createApp, watch } from 'vue'
import App from './App.vue'
import { createEbpRouter } from './router'
import { createEbpPinia } from './stores'
import { useAppStore } from './stores/app'
import { useUserStore } from './stores/user'
import { usePermissionStore } from './stores/permission'
import { useTabsStore } from './stores/tabs'
import { setupI18n } from './locales'
import { setupDirectives } from './directives'
import { setupErrorHandler } from './app/error-handler'
import { loadRuntimeConfig } from './app/runtime-config'
import { initializeStorageScope } from './utils/storage'
import { onSessionExpired } from './api/session/session-events'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import './styles/index.scss'

async function bootstrap(): Promise<void> {
  await loadRuntimeConfig()
  initializeStorageScope()

  const app = createApp(App)
  app.use(createEbpPinia())

  const appStore = useAppStore()
  appStore.initialize()

  const i18n = setupI18n()
  i18n.global.locale.value = appStore.locale
  app.use(i18n)
  watch(
    () => appStore.locale,
    (locale) => {
      i18n.global.locale.value = locale
    }
  )

  const router = createEbpRouter()
  app.use(router)

  onSessionExpired(() => {
    const redirect = router.currentRoute.value.fullPath
    useUserStore().reset()
    usePermissionStore().reset()
    useTabsStore().reset()
    void router.replace({ name: 'Login', query: { redirect } })
  })

  setupDirectives(app)
  setupErrorHandler(app)

  app.mount('#app')
}

void bootstrap()
