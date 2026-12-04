export default {
  app: {
    title: '企业业务平台',
    loading: '加载中'
  },
  layout: {
    theme: '切换主题',
    fullscreen: '全屏',
    notifications: '通知',
    tenant: '当前租户'
  },
  common: {
    confirm: '确定',
    cancel: '取消',
    save: '保存',
    create: '新建',
    edit: '编辑',
    delete: '删除',
    search: '查询',
    reset: '重置',
    refresh: '刷新',
    export: '导出',
    detail: '详情',
    empty: '暂无数据',
    total: '共 {total} 条',
    traceId: 'Trace ID',
    copyTraceId: '复制 Trace ID',
    version: '版本',
    modulePlaceholder: '模块骨架已就绪，业务功能将在后续阶段接入。'
  },
  error: {
    network: '网络异常，请稍后重试',
    system: '系统异常，请稍后重试',
    forbidden: '无权限访问该页面',
    notFound: '页面不存在'
  },
  login: {
    title: '登录企业业务平台',
    subtitle: '使用企业账号登录，进入你的工作空间',
    username: '账号',
    password: '密码',
    usernamePlaceholder: '请输入账号或企业邮箱',
    passwordPlaceholder: '请输入密码',
    remember: '记住登录状态',
    forgot: '忘记密码',
    submit: '登录',
    submitting: '登录中',
    ssoHint: '企业 SSO 与 MFA 将在阶段 2 接入',
    support: '无法登录？',
    contact: '联系管理员',
    logout: '退出登录',
    success: '登录成功',
    failed: '登录失败，请检查账号或密码',
    usernameRequired: '请输入账号',
    passwordRequired: '请输入密码',
    anonymous: '未登录',
    brandHeadline: '一套系统承载企业全部核心业务',
    brandDescription:
      '从租户与权限，到交易、工作流与数据分析，EBP 用统一的模块边界和数据所有权，把复杂业务收敛到一个可演进的平台里。',
    capability: {
      identity: '权限中心',
      tenant: '多租户',
      transaction: '交易供应',
      workflow: '工作流',
      analytics: '数据分析'
    },
    statModules: '业务中心',
    statIsolation: '数据隔离',
    statIsolationValue: '多租户'
  },
  menu: {
    identity: '权限中心',
    tenant: '租户中心',
    organization: '组织管理',
    transaction: '交易中心',
    workflow: '工作流',
    notification: '消息中心',
    analytics: '数据分析',
    integration: '开放平台',
    platform: '系统管理'
  }
}
