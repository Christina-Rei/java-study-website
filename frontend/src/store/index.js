// 轻量全局状态（reactive store）：登录态 + 错题本 + AI 上下文
import { reactive } from 'vue'
import { authApi } from '../api'
import { getAuth, setAuth, clearAuthStorage } from '../api/request'

// 错题本：从 localStorage 恢复（作为登录前的本地兜底）
const wrong = []
try {
  JSON.parse(localStorage.getItem('zhixue-wrong') || '[]').forEach(id => {
    if (!wrong.includes(id)) wrong.push(id)
  })
} catch (e) { /* ignore */ }

const savedAuth = getAuth()

const theme = (() => {
  try { return localStorage.getItem('zhixue-theme') || 'dark' } catch (e) { return 'dark' }
})()

export const store = reactive({
  // 登录态
  token: (savedAuth && savedAuth.token) || null,
  user: (savedAuth && savedAuth.user) || null,
  // 错题本题目 id 列表（本地兜底）
  wrongIds: wrong,
  // 主题：'dark' | 'light'
  theme,
  // AI 助手上下文
  aiContext: {
    title: 'Java 异常学习',
    page: '',
    leafId: null,
    questionId: null
  }
})

export function isLoggedIn() {
  return !!store.token
}

export async function login(username, password) {
  const data = await authApi.login({ username, password })
  store.token = data.token
  store.user = data.user
  setAuth({ token: data.token, user: data.user })
  return data
}

export async function register(payload) {
  const data = await authApi.register(payload)
  store.token = data.token
  store.user = data.user
  setAuth({ token: data.token, user: data.user })
  return data
}

export async function logout() {
  try {
    await authApi.logout()
  } catch (e) { /* ignore */ }
  clearAuth()
}

export function clearAuth() {
  store.token = null
  store.user = null
  clearAuthStorage()
}

// ---------- 主题 ----------
export function toggleTheme() {
  store.theme = store.theme === 'dark' ? 'light' : 'dark'
  try { localStorage.setItem('zhixue-theme', store.theme) } catch (e) { /* ignore */ }
  applyTheme()
}

function applyTheme() {
  document.documentElement.classList.toggle('dark', store.theme === 'dark')
}
applyTheme()

// ---------- 错题本（本地兜底） ----------
export function addWrong(id) {
  if (!store.wrongIds.includes(id)) {
    store.wrongIds.push(id)
    try {
      localStorage.setItem('zhixue-wrong', JSON.stringify(store.wrongIds))
    } catch (e) { /* ignore */ }
  }
}

export function isWrong(id) {
  return store.wrongIds.includes(id)
}

// 请求层 1002（未登录/过期）时同步清空响应式登录态
window.addEventListener('zhixue:unauthorized', () => {
  store.token = null
  store.user = null
})
