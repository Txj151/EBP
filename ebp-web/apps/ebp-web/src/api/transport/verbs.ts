// HTTP 动词封装，供各业务模块直接调用。

import type { AxiosRequestConfig } from 'axios'
import { execute, type RequestOptions } from './request'

export function get<T>(
  url: string,
  config: AxiosRequestConfig = {},
  options: RequestOptions = {}
): Promise<T> {
  return execute<T>({ ...config, url, method: 'GET' }, options)
}

export function post<T>(
  url: string,
  data?: unknown,
  config: AxiosRequestConfig = {},
  options: RequestOptions = {}
): Promise<T> {
  return execute<T>({ ...config, url, data, method: 'POST' }, options)
}

export function put<T>(
  url: string,
  data?: unknown,
  config: AxiosRequestConfig = {},
  options: RequestOptions = {}
): Promise<T> {
  return execute<T>({ ...config, url, data, method: 'PUT' }, options)
}

export function del<T>(
  url: string,
  config: AxiosRequestConfig = {},
  options: RequestOptions = {}
): Promise<T> {
  return execute<T>({ ...config, url, method: 'DELETE' }, options)
}
