export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  items: T[]
  page: number
  size: number
  total: number
  totalPages: number
}

export type Role = 'ADMIN' | 'USER'
export type UserStatus = 'ACTIVE' | 'DISABLED'

export interface User {
  id: number
  username: string
  nickname: string
  email: string
  role: Role
  status: UserStatus
  createdAt: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  tokenType: string
  expiresIn: number
  user: User
}

export interface CreateUserPayload {
  username: string
  password: string
  nickname: string
  email: string
  role: Role
}

export interface UpdateUserPayload {
  nickname: string
  email: string
  role: Role
  status: UserStatus
  password?: string
}

export type OrderStatus = 'CREATED' | 'PAID' | 'SHIPPED' | 'COMPLETED' | 'CANCELLED'

export interface Order {
  id: number
  orderNo: string
  userId: number
  productName: string
  amount: number
  status: OrderStatus
  createdAt: string
  updatedAt: string
}

export interface CreateOrderPayload {
  userId?: number
  productName: string
  amount: number
}

export interface OrderStats {
  totalOrders: number
  created: number
  paid: number
  shipped: number
  completed: number
  cancelled: number
  totalAmount: number
}

export interface UserQuery {
  keyword?: string
  role?: Role | ''
  page?: number
  size?: number
}

export interface OrderQuery {
  keyword?: string
  status?: OrderStatus | ''
  page?: number
  size?: number
}
