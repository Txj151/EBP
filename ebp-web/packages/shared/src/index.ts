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

export interface Result<T> {
  code: string
  message: string
  data: T
  traceId: string
}

export type Id = string
