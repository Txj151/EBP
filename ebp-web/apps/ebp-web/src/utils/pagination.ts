export interface PaginationState {
  pageNum: number
  pageSize: number
}

export function computePagination(
  current: PaginationState,
  patch: Partial<PaginationState>
): PaginationState {
  const pageSize = patch.pageSize ?? current.pageSize
  if (patch.pageSize !== undefined && patch.pageSize !== current.pageSize) {
    return { pageNum: patch.pageNum ?? 1, pageSize }
  }
  return { pageNum: patch.pageNum ?? current.pageNum, pageSize }
}
