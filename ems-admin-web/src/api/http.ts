import axios from 'axios'

interface ApiEnvelope<T = unknown> {
  code: string
  message: string
  data: T
}

export class ApiError extends Error {
  readonly code: string
  readonly status?: number

  constructor(message: string, code: string, status?: number) {
    super(message)
    this.name = 'ApiError'
    this.code = code
    this.status = status
  }
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const token = window.localStorage.getItem('ems_access_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const payload = response.data as ApiEnvelope | undefined
    if (payload && typeof payload.code === 'string' && payload.code !== '0') {
      return Promise.reject(new ApiError(payload.message || '请求失败', payload.code, response.status))
    }
    return response
  },
  (error) => {
    if (error.response?.status === 401) {
      window.localStorage.removeItem('ems_access_token')
      window.dispatchEvent(new Event('ems:unauthorized'))
      return Promise.reject(new ApiError('登录状态已失效，请重新登录', '20003', 401))
    }
    const payload = error.response?.data as ApiEnvelope | undefined
    if (payload?.code) {
      return Promise.reject(new ApiError(payload.message || '请求失败', payload.code, error.response?.status))
    }
    return Promise.reject(new ApiError('请求失败，请稍后重试', 'NETWORK_ERROR', error.response?.status))
  },
)
