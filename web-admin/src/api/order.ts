import http, { unwrap } from './http'
import type {
  CreateOrderPayload,
  Order,
  OrderQuery,
  OrderStats,
  OrderStatus,
  PageResult
} from '@/types'

export function listOrdersApi(params: OrderQuery) {
  return unwrap<PageResult<Order>>(http.get('/api/orders', { params }))
}

export function getOrderStatsApi() {
  return unwrap<OrderStats>(http.get('/api/orders/stats'))
}

export function createOrderApi(data: CreateOrderPayload) {
  return unwrap<Order>(http.post('/api/orders', data))
}

export function updateOrderStatusApi(id: number, status: OrderStatus) {
  return unwrap<Order>(http.put(`/api/orders/${id}/status`, { status }))
}

export function deleteOrderApi(id: number) {
  return unwrap<null>(http.delete(`/api/orders/${id}`))
}
