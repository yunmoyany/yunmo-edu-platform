import axios from 'axios'
import { clearAuthSession, getToken, isDemoMode } from '@/utils/auth'
import { handleMockRequest } from './mockAdapter'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers = config.headers || {}
    config.headers.token = token
  }
  return config
})

export async function request(config) {
  if (isDemoMode() && !config.forceReal) {
    const res = await handleMockRequest(config)
    if (res.code !== 1) {
      throw new Error(res.msg || '操作失败，请稍后重试')
    }
    return res.data
  }

  try {
    const response = await http(config)
    const body = response.data
    if (body && typeof body.code !== 'undefined') {
      if (body.code === 1) {
        return body.data
      }
      throw new Error(body.msg || '请求处理失败，请检查输入信息')
    }
    return body
  } catch (err) {
    if (err.response?.status === 401) {
      clearAuthSession()
      if (window.location.pathname !== '/login') {
        window.location.href = '/login?expired=1'
      }
      throw new Error('登录状态已失效，请重新登录')
    }
    if (err.code === 'ECONNABORTED') {
      throw new Error('请求超时，请检查后端服务（8080 端口）是否正常运行')
    }
    if (!err.response && err.message === 'Network Error') {
      throw new Error('无法连接后端服务，请确认 yunmo-edu-server 已启动或切换演示模式体验')
    }
    throw err
  }
}
