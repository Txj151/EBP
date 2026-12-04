// 把任意响应归一成 ApiError，避免各层重复判断结构。

import { AxiosError } from 'axios'
import { ApiError } from '@/api/contract/error'
import type { Result } from '@/api/contract/types'

function isResult(value: unknown): value is Result<unknown> {
  return typeof value === 'object' && value !== null && 'code' in value && 'message' in value
}

export function toApiErrorFromBody(body: unknown, status: number): ApiError | null {
  if (!isResult(body)) {
    return null
  }
  return new ApiError({ code: body.code, message: body.message, traceId: body.traceId, status })
}

export function toApiError(error: unknown): ApiError | null {
  if (error instanceof ApiError) {
    return error
  }
  if (!(error instanceof AxiosError)) {
    return null
  }
  const status = error.response?.status ?? 0
  const normalized = toApiErrorFromBody(error.response?.data, status)
  if (normalized) {
    return normalized
  }
  return new ApiError({
    code: status ? `HTTP_${status}` : 'NETWORK_ERROR',
    message: error.message,
    status
  })
}
