// 轻量全局状态（reactive store）
import { reactive } from 'vue'

// 错题本：从 localStorage 恢复
const wrong = []
try {
  JSON.parse(localStorage.getItem('zhixue-wrong') || '[]').forEach(id => {
    if (!wrong.includes(id)) wrong.push(id)
  })
} catch (e) { /* ignore */ }

export const store = reactive({
  // 错题本题目 id 列表
  wrongIds: wrong,
  // AI 助手上下文
  aiContext: {
    title: 'Java 异常学习',
    page: '',
    leafId: null,
    questionId: null
  }
})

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
