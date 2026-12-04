// 传输层入口：组装请求、发送、归一错误。
// 只做"发一个请求并返回 data"，不涉及跳转、提示、状态同步。

import axios, { type AxiosInstance, type AxiosRequestConfig } from 'axios'
import { ApiError } from '@/api/contract/error'
import type { Result } from '@/api/contract/types'
import { getRuntimeConfig } from '@/app/runtime-config'
import { buildRequestHeaders } from './request-headers'
import { toApiError, toApiErrorFromBody } from './error-mapper'
import { emitSessionExpired } from '@/api/session/session-events'
import { refreshAccessToken } from '@/api/session/token-refresh'

export interface RequestOptions {
  silent?: boolean
  retryOnUnauthorized?: boolean
}

let client: AxiosInstance | null = null

function getClient(): AxiosInstance {
  if (client) {
    return client
  }
  const config = getRuntimeConfig()
  client = axios.create({
    baseURL: config.apiBaseUrl || '',
    timeout: 15_000,
    withCredentials: true
  })
  client.interceptors.request.use((request) => {
    Object.entries(buildRequestHeaders()).forEach(([name, value]) => {
      request.headers.set(name, value)
    })
    return request
  })
  return client
}

export async function execute<T>(
  config: AxiosRequestConfig,
  options: RequestOptions = {}
): Promise<T> {
  try {
    const response = await getClient().request<Result<T>>(config)
    const body = response.data
    const contractError = toApiErrorFromBody(body, response.status)
    if (contractError && body.code !== 'SUCCESS') {
      throw contractError
    }
    if (!contractError) {
      throw new ApiError({
        code: 'SYSTEM_ERROR',
        message: '响应格式不符合契约',
        status: response.status
      })
    }
    return body.data
  } catch (error) {
    const apiError = toApiError(error)
    if (!apiError) {
      throw error
    }

    if (apiError.isUnauthorized && options.retryOnUnauthorized !== false) {
      const token = await refreshAccessToken()
      if (token) {
        return execute<T>(config, { ...options, retryOnUnauthorized: false })
      }
      emitSessionExpired()
    }

    throw apiError
  }
}
