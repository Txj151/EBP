import { describe, expect, it } from 'vitest'
import { computePagination } from '@/utils/pagination'

describe('computePagination', () => {
  it('resets to first page when page size changes', () => {
    expect(computePagination({ pageNum: 5, pageSize: 20 }, { pageSize: 50 })).toEqual({
      pageNum: 1,
      pageSize: 50
    })
  })

  it('keeps page when only page number changes', () => {
    expect(computePagination({ pageNum: 1, pageSize: 20 }, { pageNum: 3 })).toEqual({
      pageNum: 3,
      pageSize: 20
    })
  })
})
