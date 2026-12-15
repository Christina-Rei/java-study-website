// 统一请求封装（基于原生 fetch，无额外依赖）
// 后端统一返回 { code, message, data }：code=0 成功，非 0 失败，1002 未登录。
import { ElMessage } from 'element-plus'

const BASE = '/api'
const AUTH_KEY = 'zhixue-auth'

export function getAuth() {
  try {
    return JSON.parse(localStorage.getItem(AUTH_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export function setAuth(auth) {
  localStorage.setItem(AUTH_KEY, JSON.stringify(auth))
}

export function clearAuthStorage() {
  localStorage.removeItem(AUTH_KEY)
}

function redirectToLogin() {
  // 使用 hash 路由，直接改 hash 避免循环依赖 router
  if (!window.location.hash.startsWith('#/login')) {
    window.location.hash = '#/login'
  }
}

async function request(method, url, body) {
  const headers = { 'Content-Type': 'application/json' }
  const auth = getAuth()
  if (auth && auth.token) {
    headers.Authorization = 'Bearer ' + auth.token
  }

  const opts = { method, headers }
  if (body !== undefined) {
    opts.body = JSON.stringify(body)
  }

  let res
  try {
    res = await fetch(BASE + url, opts)
  } catch (e) {
    ElMessage.error('无法连接后端服务，请确认后端已启动（http://localhost:8080）')
    throw e
  }

  const data = await res.json().catch(() => null)

  if (data && typeof data === 'object' && 'code' in data) {
    if (data.code === 0) {
      return data.data
    }
    if (data.code === 1002) {
      // 未登录/登录过期：清除本地凭证并跳转登录页
      clearAuthStorage()
      window.dispatchEvent(new CustomEvent('zhixue:unauthorized'))
      redirectToLogin()
      ElMessage.error(data.message || '请先登录')
      throw new Error(data.message)
    }
    ElMessage.error(data.message || '请求失败')
    throw new Error(data.message)
  }
  return data
}

export const http = {
  get: (url) => request('GET', url),
  post: (url, body) => request('POST', url, body),
  put: (url, body) => request('PUT', url, body),
  patch: (url, body) => request('PATCH', url, body),
  del: (url) => request('DELETE', url)
}
