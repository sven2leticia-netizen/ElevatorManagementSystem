const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

export interface ApiResponse<T> {
  code: string
  message: string
  data: T
  traceId?: string
}

export function request<T>(options: UniApp.RequestOptions): Promise<ApiResponse<T>> {
  const token = uni.getStorageSync('ems_access_token')

  return new Promise((resolve, reject) => {
    uni.request({
      ...options,
      url: `${API_BASE_URL}${options.url}`,
      header: {
        ...(options.header || {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      success: (response) => {
        resolve(response.data as ApiResponse<T>)
      },
      fail: reject,
    })
  })
}
