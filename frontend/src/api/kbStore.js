// 知识库响应式数据仓库：从后端拉取知识树/题目，构建与前端视图一致的数据结构。
import { reactive } from 'vue'
import { kbApi, questionApi } from './index'

export const DIFF = {
  1: { label: '简单', cls: 'easy' },
  2: { label: '中等', cls: 'medium' },
  3: { label: '困难', cls: 'hard' }
}

export const QTYPE = {
  single: '单选',
  multiple: '多选',
  judge: '判断',
  fill: '填空',
  'code-reading': '代码阅读',
  'code-completion': '代码补全'
}

// 一级模块的展示元数据（图标/配色/描述），后端不提供，前端补充
const MODULE_META = {
  'EX-01': { icon: '⚡', color: 'blue', desc: '异常基础、Throwable 体系、受检与非受检、常见异常' },
  'EX-02': { icon: 'try', color: 'blue', desc: 'try-catch、finally 与 try-with-resources' },
  'EX-03': { icon: '↑', color: 'orange', desc: 'throw、throws 与异常传播' },
  'EX-04': { icon: '✦', color: 'green', desc: '自定义异常、分层设计、日志与反模式' }
}

export const kb = reactive({
  ready: false,
  loading: false,
  error: null,
  tree: [],          // 知识树（模块->分组->叶子）
  moduleById: {},
  groupById: {},
  leafById: {},
  leaves: [],
  content: {},       // 叶子知识点讲解内容缓存（按需加载）
  questions: [],     // 题目列表（QuestionVO）
  questionById: {},
  qCountByLeaf: {}
})

function byKpId(a, b) {
  return String(a.kpId).localeCompare(String(b.kpId))
}

// 将后端扁平知识点列表组装成树
function buildTree(points) {
  const byId = {}
  points.forEach(p => { byId[p.kpId] = p })

  return points
    .filter(p => p.level === 1)
    .sort(byKpId)
    .map(m => {
      const meta = MODULE_META[m.kpId] || { icon: '·', color: 'blue', desc: '' }
      const groups = points
        .filter(p => p.level === 2 && p.parentId === m.kpId)
        .sort(byKpId)
        .map(g => ({
          id: g.kpId,
          title: g.title,
          leaves: points
            .filter(p => p.level === 3 && p.parentId === g.kpId)
            .sort(byKpId)
            .map(l => ({ id: l.kpId, title: l.title, difficulty: l.difficulty || 1 }))
        }))
      return {
        id: m.kpId,
        title: m.title,
        icon: meta.icon,
        color: meta.color,
        desc: meta.desc,
        groups
      }
    })
}

function applyTree(tree) {
  kb.tree = tree
  const moduleById = {}
  const groupById = {}
  const leafById = {}
  const leaves = []
  tree.forEach(m => {
    moduleById[m.id] = m
    m.groups.forEach(g => {
      groupById[g.id] = g
      g.leaves.forEach(l => {
        l.moduleId = m.id
        l.moduleTitle = m.title
        l.moduleIcon = m.icon
        l.moduleColor = m.color
        l.groupId = g.id
        l.groupTitle = g.title
        leafById[l.id] = l
        leaves.push(l)
      })
    })
  })
  kb.moduleById = moduleById
  kb.groupById = groupById
  kb.leafById = leafById
  kb.leaves = leaves
}

// 应用启动时调用一次：加载知识树 + 全量题目
export async function initKb() {
  if (kb.ready) return
  kb.loading = true
  kb.error = null
  try {
    const points = await kbApi.knowledgePoints()
    applyTree(buildTree(points || []))

    // 题目列表（匿名可访问，返回不含答案）
    const qr = await questionApi.list({ page: 1, size: 1000 })
    const list = (qr && qr.list) || []
    const questionById = {}
    const qCountByLeaf = {}
    list.forEach(q => {
      questionById[q.questionId] = q
      ;(q.kpIds || []).forEach(k => { qCountByLeaf[k] = (qCountByLeaf[k] || 0) + 1 })
    })
    kb.questions = list
    kb.questionById = questionById
    kb.qCountByLeaf = qCountByLeaf
    kb.ready = true
  } catch (e) {
    kb.error = e
  } finally {
    kb.loading = false
  }
}

// 按需加载叶子知识点讲解内容（带缓存）
export async function loadContent(leafId) {
  if (kb.content[leafId]) return kb.content[leafId]
  const d = await kbApi.detail(leafId)
  const c = (d && d.content) || {}
  const mapped = {
    o: c.overview || '',
    c: c.coreConcepts || '',
    s: c.syntaxRules || '',
    a: c.appNotes || '',
    code: c.code || '',
    out: c.output || '',
    m: (d && d.commonMistakes) || [],
    q: c.exampleQuestion || '',
    ans: c.exampleAnswer || '',
    an: c.exampleAnalysis || ''
  }
  kb.content[leafId] = mapped
  return mapped
}

// 按需加载关联知识（前置 + 相关），返回叶子 id 列表；
// 后端若未配置关联数据，则回退到「同组其他叶子」以保证可用
export async function loadRelated(leafId) {
  const r = await kbApi.related(leafId)
  const ids = []
  ;((r && r.prerequisites) || []).forEach(n => ids.push(n.kpId))
  ;((r && r.related) || []).forEach(n => ids.push(n.kpId))
  const uniq = Array.from(new Set(ids))
  if (uniq.length) return uniq

  const l = kb.leafById[leafId]
  if (l && kb.groupById[l.groupId]) {
    return kb.groupById[l.groupId].leaves
      .filter(x => x.id !== leafId)
      .map(x => x.id)
      .slice(0, 4)
  }
  return []
}

export function leafQuestions(id) {
  return kb.questions.filter(q => (q.kpIds || []).includes(id))
}
export function groupQuestions(gid) {
  const g = kb.groupById[gid]
  return g ? g.leaves.flatMap(l => leafQuestions(l.id)) : []
}
export function moduleQuestions(mid) {
  const m = kb.moduleById[mid]
  return m ? m.groups.flatMap(g => g.leaves).flatMap(l => leafQuestions(l.id)) : []
}
