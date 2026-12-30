import type { OrderStatus, Role, UserStatus } from '@/types'

export const ORDER_STATUS_LABEL: Record<OrderStatus, string> = {
  CREATED: '待支付',
  PAID: '已支付',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  CANCELLED: '已取消'
}

export type TagType = 'primary' | 'success' | 'warning' | 'info' | 'danger'

export const ORDER_STATUS_TAG: Record<OrderStatus, TagType> = {
  CREATED: 'warning',
  PAID: 'primary',
  SHIPPED: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'info'
}

/** 与后端 OrderService.ALLOWED_TRANSITIONS 保持一致 */
export const ORDER_NEXT_STATUS: Record<OrderStatus, OrderStatus[]> = {
  CREATED: ['PAID', 'CANCELLED'],
  PAID: ['SHIPPED', 'CANCELLED'],
  SHIPPED: ['COMPLETED'],
  COMPLETED: [],
  CANCELLED: []
}

export const ORDER_STATUS_OPTIONS: Array<{ label: string; value: OrderStatus }> = (
  Object.keys(ORDER_STATUS_LABEL) as OrderStatus[]
).map((value) => ({ label: ORDER_STATUS_LABEL[value], value }))

export const ROLE_LABEL: Record<Role, string> = {
  ADMIN: '管理员',
  USER: '普通用户'
}

export const USER_STATUS_LABEL: Record<UserStatus, string> = {
  ACTIVE: '启用',
  DISABLED: '禁用'
}

export function formatMoney(value: number | string | null | undefined): string {
  const numberValue = Number(value ?? 0)
  if (Number.isNaN(numberValue)) {
    return '¥0.00'
  }
  return `¥${numberValue.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`
}

export function formatDateTime(value: string | null | undefined): string {
  if (!value) {
    return '-'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }
  return date.toLocaleString('zh-CN', { hour12: false })
}
