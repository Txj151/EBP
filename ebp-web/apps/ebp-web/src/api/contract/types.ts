// 前后端共享契约类型。仅类型，无运行时依赖。

export interface Result<T> {
  code: string
  message: string
  data: T
  traceId: string
}

export interface PageQuery {
  pageNum: number
  pageSize: number
  sort?: string
}

export interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
}

export type Id = string
