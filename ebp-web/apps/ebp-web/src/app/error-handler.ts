import type { App } from 'vue'

export function setupErrorHandler(app: App): void {
  app.config.errorHandler = (error, _instance, info) => {
    console.error('[ebp] unhandled error', { error, info })
  }

  window.addEventListener('unhandledrejection', (event) => {
    console.error('[ebp] unhandled rejection', event.reason)
  })
}
