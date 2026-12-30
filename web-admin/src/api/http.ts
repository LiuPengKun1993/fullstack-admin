import axios, { type AxiosError } from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from '@/types'

export const TOKEN_KEY = 'fullstack_admin_token'
export const USER_KEY = 'fullstack_admin_user'

let redirectingToLogin = false

export function clearAuthStorage() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

function redirectToLogin(message: string) {
  if (window.location.pathname === '/login') {
    ElMessage.error(message)
    return
  }
  if (redirectingToLogin) {
    return
  }
  redirectingToLogin = true
  ElMessage.error(message)
  const current = `${window.location.pathname}${window.location.search}`
  const query = current !== '/' ? `?redirect=${encodeURIComponent(current)}` : ''
  window.location.href = `/login${query}`
}

const http = axios.create({
  baseURL: '/',
  timeout: 10000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiResponse<unknown>>) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '请求失败'
    const requestUrl = String(error.config?.url || '')
    const isLoginRequest = requestUrl.includes('/api/auth/login')

    // 登录接口的 401 是账号密码错误，交给登录页提示；其他 401 统一清理登录态
    if (status === 401 && !isLoginRequest) {
      clearAuthStorage()
      redirectToLogin(message)
      return Promise.reject(new Error(message))
    }

    ElMessage.error(message)
    return Promise.reject(new Error(message))
  }
)

export async function unwrap<T>(promise: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  const response = await promise
  return response.data.data
}

export default http
