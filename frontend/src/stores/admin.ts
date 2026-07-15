import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import adminRequest, { ADMIN_TOKEN_KEY } from '@/utils/adminRequest'
import type { ApiResult } from '@/utils/request'

export const useAdminStore = defineStore('admin', () => {
  const token = ref<string | null>(sessionStorage.getItem(ADMIN_TOKEN_KEY))

  const isAdminLoggedIn = computed(() => !!token.value)

  function setToken(t: string) {
    token.value = t
    sessionStorage.setItem(ADMIN_TOKEN_KEY, t)
  }

  function logout() {
    token.value = null
    sessionStorage.removeItem(ADMIN_TOKEN_KEY)
  }

  async function login(password: string) {
    const res = await adminRequest.post<any, ApiResult<{ token: string }>>('/auth/login', { password })
    if (res.data?.token) {
      setToken(res.data.token)
      return true
    }
    return false
  }

  return { token, isAdminLoggedIn, setToken, logout, login }
})
