import { describe, expect, it } from 'vitest'
import { formatAmount, formatDateTime, maskEmail, maskMobile } from '@/utils/format'

describe('formatAmount', () => {
  it('keeps decimal precision without floating point error', () => {
    expect(formatAmount('0.1')).toBe('0.10')
    expect(formatAmount('1234.5678')).toBe('1234.57')
    expect(formatAmount(null)).toBe('-')
  })
})

describe('formatDateTime', () => {
  it('formats valid values and falls back for empty input', () => {
    expect(formatDateTime('2026-12-03T10:20:30')).toBe('2026-12-03 10:20:30')
    expect(formatDateTime(null)).toBe('-')
  })
})

describe('mask', () => {
  it('masks mobile and email', () => {
    expect(maskMobile('13800138000')).toBe('138****8000')
    expect(maskEmail('tester@ebp.com')).toBe('te***@ebp.com')
  })
})
