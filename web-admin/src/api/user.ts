import http, { unwrap } from './http'
import type {
  CreateUserPayload,
  PageResult,
  UpdateUserPayload,
  User,
  UserQuery
} from '@/types'

export function listUsersApi(params: UserQuery) {
  return unwrap<PageResult<User>>(http.get('/api/users', { params }))
}

export function createUserApi(data: CreateUserPayload) {
  return unwrap<User>(http.post('/api/users', data))
}

export function updateUserApi(id: number, data: UpdateUserPayload) {
  return unwrap<User>(http.put(`/api/users/${id}`, data))
}

export function deleteUserApi(id: number) {
  return unwrap<null>(http.delete(`/api/users/${id}`))
}
