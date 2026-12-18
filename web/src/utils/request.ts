import axios, { AxiosError } from 'axios'

/** 业务错误：code 为后端错误码，message 为可展示的中文提示 */
export class ApiError extends Error {
  code: number
  constructor(code: number, message: string) {
    super(message)
    this.code = code
    this.name = 'ApiError'
  }
}

const TOKEN_KEY = 'photospot_token'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 15000
})

// 请求拦截器：自动带上 JWT
request.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一拆包 { code, message, data }，异常统一转 ApiError
request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && body.code === 0) {
      return body.data
    }
    return Promise.reject(new ApiError(body?.code ?? -1, body?.message || '请求失败'))
  },
  (error: AxiosError<any>) => {
    const body = error.response?.data
    if (body && typeof body.code === 'number') {
      if (body.code === 11001) {
        localStorage.removeItem(TOKEN_KEY)
        if (!location.pathname.startsWith('/login')) {
          location.href = `/login?redirect=${encodeURIComponent(location.pathname + location.search)}`
        }
      }
      return Promise.reject(new ApiError(body.code, body.message || '请求失败'))
    }
    if (error.code === 'ECONNABORTED') {
      return Promise.reject(new ApiError(-2, '请求超时，请稍后重试'))
    }
    return Promise.reject(new ApiError(-3, '网络异常，请确认后端已启动'))
  }
)

export default request
