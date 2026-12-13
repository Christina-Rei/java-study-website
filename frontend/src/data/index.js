// 数据索引与查询工具
import { knowledgeTree } from './tree'
import { knowledgeContent } from './content'
import { questions } from './questions'

export { knowledgeTree, knowledgeContent, questions }

// 扁平化叶子知识点，并回填模块/分组信息
export const leaves = []
export const leafById = {}
export const moduleById = {}
export const groupById = {}

knowledgeTree.forEach(m => {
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
      leaves.push(l)
      leafById[l.id] = l
    })
  })
})

// 题目索引
export const questionsByLeaf = {}
export const qCountByLeaf = {}
questions.forEach(q => {
  q.kp.forEach(k => {
    ;(questionsByLeaf[k] = questionsByLeaf[k] || []).push(q)
    qCountByLeaf[k] = (qCountByLeaf[k] || 0) + 1
  })
})

// 难度与题型映射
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
  'code-reading': '代码阅读'
}

export function leafQuestions(id) {
  return questionsByLeaf[id] || []
}
export function groupQuestions(gid) {
  const g = groupById[gid]
  return g ? g.leaves.flatMap(l => leafQuestions(l.id)) : []
}
export function moduleQuestions(mid) {
  const m = moduleById[mid]
  return m ? m.groups.flatMap(g => g.leaves).flatMap(l => leafQuestions(l.id)) : []
}

// 关联知识：同组其他叶子 + 跨模块相似知识点
const RELATED = {
  'EX-01-03-01': ['EX-03-02-01', 'EX-01-05-02'],
  'EX-02-02-02': ['EX-02-02-01', 'EX-03-03-01'],
  'EX-02-01-02': ['EX-02-01-01', 'EX-02-01-03'],
  'EX-02-03-02': ['EX-02-03-01', 'EX-01-04-02'],
  'EX-03-02-02': ['EX-03-02-01', 'EX-01-03-01'],
  'EX-03-03-01': ['EX-03-03-02', 'EX-02-02-01'],
  'EX-04-04-01': ['EX-04-03-02', 'EX-02-01-01'],
  'EX-04-04-02': ['EX-03-01-01', 'EX-03-02-01'],
  'EX-01-02-01': ['EX-01-02-02', 'EX-01-03-01']
}
export function relatedLeaves(leafId) {
  const l = leafById[leafId]
  const siblings = (groupById[l.groupId] ? groupById[l.groupId].leaves : [])
    .filter(x => x.id !== leafId)
    .map(x => x.id)
  const extra = RELATED[leafId] || []
  return Array.from(new Set([...siblings.slice(0, 2), ...extra])).slice(0, 4)
}

// 全文检索（知识点标题 + 讲解内容）
export function searchKnowledge(query) {
  const q = String(query || '').trim().toLowerCase()
  if (!q) return []
  return leaves.filter(l => {
    const c = knowledgeContent[l.id]
    if (!c) return false
    const hay = (
      l.title + ' ' + l.moduleTitle + ' ' + l.groupTitle + ' ' +
      c.o + ' ' + c.c + ' ' + c.s + ' ' + c.a + ' ' + (c.code || '')
    ).toLowerCase()
    return hay.includes(q)
  }).slice(0, 20)
}
