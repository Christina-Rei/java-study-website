<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  kb, leafQuestions, groupQuestions, moduleQuestions, QTYPE, DIFF
} from '../api/kbStore'
import DifficultyTag from '../components/DifficultyTag.vue'
import EmptyState from '../components/EmptyState.vue'

const route = useRoute()
const router = useRouter()

const mod = computed(() => kb.moduleById[route.query.module] || kb.tree[0] || null)
const leafId = computed(() => route.query.leaf || null)
const groupId = computed(() => route.query.group || null)

const list = computed(() => {
  if (leafId.value) return leafQuestions(leafId.value)
  if (groupId.value) return groupQuestions(groupId.value)
  return []
})
const title = computed(() => {
  if (leafId.value) return kb.leafById[leafId.value] ? kb.leafById[leafId.value].title : leafId.value
  if (groupId.value) return kb.groupById[groupId.value] ? kb.groupById[groupId.value].title : groupId.value
  return '请选择知识点'
})
const sub = computed(() => {
  if (leafId.value && kb.leafById[leafId.value]) return kb.leafById[leafId.value].moduleTitle + ' / ' + kb.leafById[leafId.value].groupTitle + ' · ' + list.value.length + ' 道题目'
  if (groupId.value) return (mod.value ? mod.value.title : '') + ' · 该分组下 ' + list.value.length + ' 道题目'
  return '在左侧展开分组并点击叶子知识点，查看对应题目'
})
const noSelection = computed(() => !leafId.value && !groupId.value)

function setModule(id) {
  router.push({ name: 'practice', query: { module: id } })
}
function setLeaf(id) {
  const l = kb.leafById[id]
  if (l) router.push({ name: 'practice', query: { module: l.moduleId, leaf: id } })
}
function setGroup(id) {
  router.push({ name: 'practice', query: { module: mod.value ? mod.value.id : undefined, group: id } })
}
function openQuestion(qid) {
  router.push({ name: 'question', params: { qid } })
}
</script>

<template>
  <div>
    <div class="page-head">
      <div><h1>题库</h1></div>
      <el-button @click="router.push({ name: 'records' })">错题本 ›</el-button>
    </div>

    <nav class="bank-tabs">
      <button
        v-for="m in kb.tree"
        :key="m.id"
        class="bank-tab"
        :class="{ active: m.id === (mod ? mod.id : '') }"
        @click="setModule(m.id)"
      >
        {{ m.title }}<small>{{ m.groups.length }} 分组 · {{ moduleQuestions(m.id).length }} 题</small>
      </button>
    </nav>

    <section class="bank-layout" v-if="mod">
      <aside class="bank-side">
        <h3 class="side-title">知识点</h3>
        <div v-for="g in mod.groups" :key="g.id">
          <button class="tree-group" :class="{ active: groupId === g.id }" @click="setGroup(g.id)">
            <span>{{ g.title }}</span><small class="g-count">{{ groupQuestions(g.id).length }}题</small>
          </button>
          <button
            v-for="l in g.leaves"
            :key="l.id"
            class="tree-leaf"
            :class="{ active: leafId === l.id }"
            @click="setLeaf(l.id)"
          >
            <span>{{ l.title }}</span>
            <span v-if="kb.qCountByLeaf[l.id]" class="q-count">{{ kb.qCountByLeaf[l.id] }}</span>
          </button>
        </div>
      </aside>

      <article class="bank-main">
        <div class="bank-toolbar">
          <div><strong>{{ title }}</strong><small>{{ sub }}</small></div>
          <span class="bank-count">由易到难</span>
        </div>

        <EmptyState v-if="noSelection" icon="▦" title="请选择左侧知识点" desc="展开二级分组并点击叶子知识点，查看该知识点已整理的题目。" />
        <EmptyState
          v-else-if="list.length === 0"
          icon="✓"
          title="该知识点暂无已整理题目"
          desc="该知识点暂未整理题目，可切换其他知识点查看。"
        />
        <div v-else class="question-list">
          <button v-for="(q, i) in list" :key="q.questionId" class="question-row" @click="openQuestion(q.questionId)">
            <span class="q-num">{{ String(i + 1).padStart(2, '0') }}</span>
            <span class="q-copy">
              <small>
                <el-tag size="small" effect="plain" type="info">{{ QTYPE[q.type] }}</el-tag>
                <DifficultyTag :difficulty="q.difficulty" />
              </small>
              <strong>{{ q.stem && q.stem.length > 42 ? q.stem.slice(0, 42) + '…' : q.stem }}</strong>
            </span>
            <DifficultyTag :difficulty="q.difficulty" />
            <span class="q-arrow">›</span>
          </button>
        </div>
      </article>
    </section>

    <el-empty v-else :description="kb.ready ? '知识数据为空' : '正在加载题库…'" />
  </div>
</template>

<style scoped>
.bank-side {
  background: var(--bg-surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 12px;
  max-height: calc(100vh - 96px);
  overflow: auto;
  position: sticky;
  top: 78px;
}
.bank-main {
  background: var(--bg-surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  overflow: hidden;
}
.bank-toolbar {
  height: 64px;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 18px;
}
.bank-toolbar strong { display: block; font-size: 13px; margin-bottom: 4px; color: var(--text-primary); }
.bank-toolbar small { color: var(--text-placeholder); font-size: 10.5px; }
.bank-count { color: var(--text-placeholder); font-size: 10.5px; }
.side-title { margin: 4px 7px 10px; font-size: 12.5px; color: var(--text-regular); }
.g-count { color: var(--text-placeholder); font-size: 10px; }
.tree-group.active { color: var(--primary-strong); }
.q-copy { flex: 1; }
.q-copy small { display: flex; gap: 6px; align-items: center; color: var(--text-placeholder); font-size: 9.5px; margin-bottom: 6px; }
.q-copy strong { font-size: 12.5px; font-weight: 600; line-height: 1.5; color: var(--text-primary); }
.q-arrow { color: var(--text-placeholder); }
</style>
