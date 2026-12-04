export default {
  app: {
    title: 'Enterprise Business Platform',
    loading: 'Loading'
  },
  layout: {
    theme: 'Toggle theme',
    fullscreen: 'Fullscreen',
    notifications: 'Notifications',
    tenant: 'Current tenant'
  },
  common: {
    confirm: 'Confirm',
    cancel: 'Cancel',
    save: 'Save',
    create: 'Create',
    edit: 'Edit',
    delete: 'Delete',
    search: 'Search',
    reset: 'Reset',
    refresh: 'Refresh',
    export: 'Export',
    detail: 'Detail',
    empty: 'No data',
    total: '{total} items',
    traceId: 'Trace ID',
    copyTraceId: 'Copy Trace ID',
    version: 'Version',
    modulePlaceholder: 'The module skeleton is ready. Business features will follow.'
  },
  error: {
    network: 'Network error, please retry later',
    system: 'System error, please retry later',
    forbidden: 'You have no permission to access this page',
    notFound: 'Page not found'
  },
  login: {
    title: 'Sign in to EBP',
    subtitle: 'Use your enterprise account to enter your workspace',
    username: 'Account',
    password: 'Password',
    usernamePlaceholder: 'Enter account or work email',
    passwordPlaceholder: 'Enter password',
    remember: 'Keep me signed in',
    forgot: 'Forgot password',
    submit: 'Sign in',
    submitting: 'Signing in',
    ssoHint: 'Enterprise SSO and MFA arrive in phase 2',
    support: 'Cannot sign in?',
    contact: 'Contact administrator',
    logout: 'Sign out',
    success: 'Signed in',
    failed: 'Sign-in failed, please check your credentials',
    usernameRequired: 'Please enter your account',
    passwordRequired: 'Please enter your password',
    anonymous: 'Guest',
    brandHeadline: 'One platform for every core business process',
    brandDescription:
      'From tenants and permissions to transactions, workflows and analytics, EBP keeps complex business inside one platform with clear module boundaries and data ownership.',
    capability: {
      identity: 'Identity',
      tenant: 'Multi-tenant',
      transaction: 'Supply chain',
      workflow: 'Workflow',
      analytics: 'Analytics'
    },
    statModules: 'Business centers',
    statIsolation: 'Data isolation',
    statIsolationValue: 'Multi-tenant'
  },
  menu: {
    identity: 'Identity',
    tenant: 'Tenant',
    organization: 'Organization',
    transaction: 'Transaction',
    workflow: 'Workflow',
    notification: 'Notification',
    analytics: 'Analytics',
    integration: 'Integration',
    platform: 'System'
  }
}
