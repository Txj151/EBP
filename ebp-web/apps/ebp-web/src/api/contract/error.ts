export class ApiError extends Error {
  readonly code: string
  readonly traceId: string
  readonly status: number

  constructor(params: { code: string; message: string; traceId?: string; status?: number }) {
    super(params.message)
    this.name = 'ApiError'
    this.code = params.code
    this.traceId = params.traceId ?? ''
    this.status = params.status ?? 0
  }

  get isUnauthorized(): boolean {
    return this.status === 401 || this.code === 'AUTH_UNAUTHORIZED'
  }

  get isForbidden(): boolean {
    return this.status === 403 || this.code === 'AUTH_FORBIDDEN'
  }
}
