import axios, { AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import router from '@/router'
import { useUserStore } from '@/stores/user'

const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    try {
      const userStore = useUserStore()
      if (userStore.token) {
        config.headers.Authorization = 'Bearer ' + userStore.token
      }
    } catch (e) {}
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    if (res.code && res.code !== 200) {
      if (res.code === 401) {
        try {
          const userStore = useUserStore()
          if (userStore.isLoggedIn) userStore.logout()
        } catch (e) {}
        if (router.currentRoute.value.name !== 'Login') {
          router.replace({
            name: 'Login',
            query: { redirect: router.currentRoute.value.fullPath }
          })
        }
      }
      console.error('API Error:', res.message)
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  (error) => {
    const status = error?.response?.status
    if (status === 401) {
      try {
        const userStore = useUserStore()
        if (userStore.isLoggedIn) userStore.logout()
      } catch (e) {}
      if (router.currentRoute.value.name !== 'Login') {
        router.replace({
          name: 'Login',
          query: { redirect: router.currentRoute.value.fullPath }
        })
      }
    }
    console.error('Request Error:', error.message)
    return Promise.reject(error)
  }
)

export interface ApiResult<T = any> {
  code: number
  message: string
  data: T
}

export default service
