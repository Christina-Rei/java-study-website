// 后端接口封装（对应后端 27 个接口）
import { http } from './request'

// ---------- 认证 ----------
export const authApi = {
  register: (payload) => http.post('/auth/register', payload),
  login: (payload) => http.post('/auth/login', payload),
  logout: () => http.post('/auth/logout')
}

// ---------- 用户 ----------
export const userApi = {
  me: () => http.get('/users/me'),
  updateProfile: (payload) => http.put('/users/me', payload),
  changePassword: (payload) => http.put('/users/me/password', payload)
}

// ---------- 知识 ----------
export const kbApi = {
  knowledgePoints: (params = {}) => {
    const qs = new URLSearchParams()
    if (params.parentId) qs.set('parentId', params.parentId)
    if (params.level != null) qs.set('level', params.level)
    const s = qs.toString()
    return http.get('/kb/knowledge-points' + (s ? '?' + s : ''))
  },
  detail: (kpId) => http.get('/kb/knowledge-points/' + encodeURIComponent(kpId)),
  related: (kpId) => http.get('/kb/knowledge-points/' + encodeURIComponent(kpId) + '/related'),
  search: (query, topK = 5) => http.post('/kb/search', { query, topK }),
  chunk: (chunkId) => http.get('/kb/chunks/' + encodeURIComponent(chunkId)),
  home: () => http.get('/home'),
  hotSearches: () => http.get('/kb/hot-searches')
}

// ---------- 题库 ----------
export const questionApi = {
  list: (params = {}) => {
    const qs = new URLSearchParams()
    if (params.kpId) qs.set('kpId', params.kpId)
    if (params.groupId) qs.set('groupId', params.groupId)
    if (params.moduleId) qs.set('moduleId', params.moduleId)
    if (params.type) qs.set('type', params.type)
    if (params.difficulty != null) qs.set('difficulty', params.difficulty)
    qs.set('page', params.page || 1)
    qs.set('size', params.size || 1000)
    return http.get('/kb/questions?' + qs.toString())
  },
  detail: (questionId) => http.get('/kb/questions/' + encodeURIComponent(questionId)),
  submit: (questionId, payload) => http.post('/questions/' + encodeURIComponent(questionId) + '/submit', payload),
  wrongList: (params = {}) => {
    const qs = new URLSearchParams()
    if (params.resolved != null) qs.set('resolved', params.resolved)
    qs.set('page', params.page || 1)
    qs.set('size', params.size || 1000)
    return http.get('/users/me/wrong-questions?' + qs.toString())
  },
  addWrong: (questionId) => http.post('/users/me/wrong-questions/' + encodeURIComponent(questionId)),
  removeWrong: (questionId) => http.del('/users/me/wrong-questions/' + encodeURIComponent(questionId))
}

// ---------- 学习记录 ----------
export const recordApi = {
  summary: () => http.get('/users/me/records/summary'),
  mastery: () => http.get('/users/me/records/mastery'),
  history: (page = 1, size = 20) => http.get('/users/me/records/history?page=' + page + '&size=' + size),
  reportProgress: (payload) => http.post('/users/me/progress', payload)
}

// ---------- AI ----------
export const aiApi = {
  chat: (payload) => http.post('/ai/chat', payload),
  conversations: () => http.get('/ai/conversations'),
  createConversation: (payload) => http.post('/ai/conversations', payload),
  messages: (conversationId) => http.get('/ai/conversations/' + conversationId + '/messages')
}
