import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    public?: boolean
    title?: string
    icon?: string
    order?: number
    permission?: string
    keepAlive?: boolean
    hidden?: boolean
  }
}
