import http, { unwrap } from './http'
import type { LoginRequest, LoginResponse, User } from '@/types'

export function loginApi(data: LoginRequest) {
  return unwrap<LoginResponse>(http.post('/api/auth/login', data))
}

export function getMeApi() {
  return unwrap<User>(http.get('/api/auth/me'))
}
