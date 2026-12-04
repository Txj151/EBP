import dayjs from 'dayjs'
import Decimal from 'decimal.js'

export function formatDateTime(value: string | number | Date | null | undefined): string {
  if (!value) {
    return '-'
  }
  const parsed = dayjs(value)
  return parsed.isValid() ? parsed.format('YYYY-MM-DD HH:mm:ss') : '-'
}

export function formatAmount(value: string | number | null | undefined, scale = 2): string {
  if (value === null || value === undefined || value === '') {
    return '-'
  }
  return new Decimal(value).toFixed(scale)
}

export function formatAmountWithCurrency(
  value: string | number | null | undefined,
  currency = 'CNY',
  scale = 2
): string {
  const amount = formatAmount(value, scale)
  return amount === '-' ? amount : `${currency} ${amount}`
}

export function maskMobile(value: string | null | undefined): string {
  if (!value || value.length < 7) {
    return value ?? ''
  }
  return `${value.slice(0, 3)}****${value.slice(-4)}`
}

export function maskEmail(value: string | null | undefined): string {
  if (!value) {
    return ''
  }
  const [name, domain] = value.split('@')
  if (!name || !domain) {
    return value
  }
  return `${name.slice(0, 2)}***@${domain}`
}
