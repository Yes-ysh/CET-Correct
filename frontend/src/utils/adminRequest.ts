import axios, { AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import router from '@/router'
import { useAdminStore } from '@/stores/admin'
import type { ApiResult } from '@/utils/request'

const ADMIN_TOKEN_KEY = 'cet_admin_token'

const service: AxiosInstance = axios.create({
  baseURL: '/api/admin',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

service.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = sessionStorage.getItem(ADMIN_TOKEN_KEY)
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})

service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data as ApiResult
    if (res.code && res.code !== 200) {
      if (res.code === 401) {
        sessionStorage.removeItem(ADMIN_TOKEN_KEY)
        if (router.currentRoute.value.path.startsWith('/admin')) {
          router.replace('/login')
        }
      }
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    if (error?.response?.status === 401) {
      sessionStorage.removeItem(ADMIN_TOKEN_KEY)
      if (router.currentRoute.value.path.startsWith('/admin')) {
        router.replace('/login')
      }
    }
    return Promise.reject(error)
  }
)

export { ADMIN_TOKEN_KEY }
export default service
