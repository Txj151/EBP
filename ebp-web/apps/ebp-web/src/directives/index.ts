import type { App } from 'vue'
import { ElLoading } from 'element-plus'
import { permission } from './permission'

export function setupDirectives(app: App): void {
  app.directive('permission', permission)
  app.use(ElLoading)
}
