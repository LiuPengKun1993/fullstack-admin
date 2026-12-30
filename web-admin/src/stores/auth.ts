import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getMeApi, loginApi } from '@/api/auth'
import { clearAuthStorage, TOKEN_KEY, USER_KEY } from '@/api/http'
import type { LoginRequest, User } from '@/types'

function readStoredUser(): User | null {
  if (!localStorage.getItem(TOKEN_KEY)) {
    localStorage.removeItem(USER_KEY)
    return null
  }
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) {
    return null
  }
  try {
    const parsed = JSON.parse(raw) as Partial<User>
    if (
      typeof parsed.id !== 'number' ||
      typeof parsed.username !== 'string' ||
      (parsed.role !== 'ADMIN' && parsed.role !== 'USER')
    ) {
      throw new Error('invalid stored user')
    }
    return parsed as User
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref<User | null>(readStoredUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function persist(tokenValue: string, userValue: User) {
    token.value = tokenValue
    user.value = userValue
    localStorage.setItem(TOKEN_KEY, tokenValue)
    localStorage.setItem(USER_KEY, JSON.stringify(userValue))
  }

  async function login(form: LoginRequest) {
    const result = await loginApi(form)
    persist(result.token, result.user)
    return result
  }

  async function fetchMe() {
    if (!token.value) {
      return null
    }
    const me = await getMeApi()
    user.value = me
    localStorage.setItem(USER_KEY, JSON.stringify(me))
    return me
  }

  function logout() {
    token.value = ''
    user.value = null
    clearAuthStorage()
  }

  return { token, user, isLoggedIn, isAdmin, login, fetchMe, logout }
})
