import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'
import {
  getCurrentUser,
  logout as logoutApi,
  type User,
  type LoginResultData
} from '@/api/user'

const TOKEN_KEY = 'cet_user_token'
const REMEMBER_KEY = 'cet_remember'
const USER_KEY = 'cet_user_info'

function readLS(key: string): string | null {
  try { return localStorage.getItem(key) } catch (e) { return null }
}
function writeLS(key: string, val: string | null) {
  try {
    if (val == null) localStorage.removeItem(key)
    else localStorage.setItem(key, val)
  } catch (e) {}
}
function readSS(key: string): string | null {
  try { return sessionStorage.getItem(key) } catch (e) { return null }
}
function writeSS(key: string, val: string | null) {
  try {
    if (val == null) sessionStorage.removeItem(key)
    else sessionStorage.setItem(key, val)
  } catch (e) {}
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(readLS(TOKEN_KEY) || readSS(TOKEN_KEY))
  const user = ref<User | null>(null)
  const remember = ref<boolean>(readLS(REMEMBER_KEY) === '1')

  const isLoggedIn = computed(() => !!token.value)

  watch(token, (val) => {
    if (remember.value) writeLS(TOKEN_KEY, val)
    else writeSS(TOKEN_KEY, val)
  }, { immediate: true })

  watch(remember, (val) => {
    writeLS(REMEMBER_KEY, val ? '1' : null)
    if (token.value) {
      if (val) {
        writeLS(TOKEN_KEY, token.value)
        writeSS(TOKEN_KEY, null)
      } else {
        writeSS(TOKEN_KEY, token.value)
        writeLS(TOKEN_KEY, null)
      }
    }
  })

  try {
    const cached = readLS(USER_KEY) || readSS(USER_KEY)
    if (cached) user.value = JSON.parse(cached)
  } catch (e) {}

  function persistUserCache() {
    const data = user.value ? JSON.stringify(user.value) : null
    if (remember.value) writeLS(USER_KEY, data)
    else writeSS(USER_KEY, data)
  }

  function setToken(t: string | null, rememberMe?: boolean) {
    if (typeof rememberMe === 'boolean') remember.value = rememberMe
    token.value = t
    if (!t) {
      writeLS(USER_KEY, null)
      writeSS(USER_KEY, null)
      user.value = null
    }
  }

  function setUser(u: User) {
    user.value = u
    persistUserCache()
  }

  async function fetchUser() {
    if (!token.value) return null
    try {
      const res = await getCurrentUser()
      if (res.data) {
        user.value = res.data
        persistUserCache()
      }
      return user.value
    } catch (e) {
      console.error('Failed to fetch user:', e)
      return null
    }
  }

  function onLoginSuccess(data: LoginResultData, rememberMe = true) {
    remember.value = rememberMe
    token.value = data.token
    if (data.user) {
      user.value = data.user
      persistUserCache()
    }
  }

  async function logout() {
    try { await logoutApi() } catch (e) {}
    token.value = null
    user.value = null
    writeLS(USER_KEY, null)
    writeSS(USER_KEY, null)
    writeLS(TOKEN_KEY, null)
    writeSS(TOKEN_KEY, null)
  }

  return {
    token,
    user,
    remember,
    isLoggedIn,
    setToken,
    setUser,
    fetchUser,
    onLoginSuccess,
    logout
  }
})
