import { createI18n } from 'vue-i18n'
import zhCN from '@/locales/zh-CN'
import enUS from '@/locales/en-US'

export type AppLocale = 'zh-CN' | 'en-US'

export function setupI18n() {
  return createI18n({
    legacy: false,
    locale: 'zh-CN' as AppLocale,
    fallbackLocale: 'zh-CN' as AppLocale,
    messages: {
      'zh-CN': zhCN,
      'en-US': enUS
    }
  })
}
