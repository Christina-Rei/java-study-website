<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { kb, QTYPE, DIFF } from '../api/kbStore'
import { store } from '../store'
import { kbApi } from '../api'

const router = useRouter()

const today = new Date()
const dateStr = today.getFullYear() + '年' + (today.getMonth() + 1) + '月' + today.getDate() + '日'

const categories = computed(() => kb.tree)
const recs = computed(() => kb.questions.slice(0, 3))
const continueLearning = ref(null)

onMounted(async () => {
  try {
    const home = await kbApi.home()
    continueLearning.value = home && home.continueLearning
  } catch (e) { /* 未登录或无进度时忽略 */ }
})

function goKnowledge(moduleId) {
  router.push({ name: 'knowledge', query: { module: moduleId } })
}
function goQuestion(qid) {
  router.push({ name: 'question', params: { qid } })
}
function leafTitle(id) {
  return (kb.leafById[id] && kb.leafById[id].title) || id
}
function groupTitle(id) {
  return (kb.leafById[id] && kb.leafById[id].groupTitle) || ''
}
</script>

<template>
  <div>
    <div class="page-head">
      <div><h1>学习首页</h1><p class="sub">今天是 {{ dateStr }}，继续你的 Java 异常学习之旅</p></div>
    </div>

    <section class="welcome-card">
      <h2>欢迎回来，{{ store.user ? (store.user.nickname || store.user.username) : '学习者' }}</h2>
      <p>本平台围绕「Java 异常体系与异常处理设计」专题，提供知识分类学习、题库练习与智能问答的一体化学习流程。从下方知识分类卡片进入，开始系统学习。</p>
      <el-button type="primary" link @click="goKnowledge('EX-01')">查看今日学习内容 →</el-button>
    </section>

    <section>
      <div class="section-head"><h3>知识分类</h3><el-button link type="primary" @click="router.push({ name: 'knowledge' })">查看全部知识 →</el-button></div>
      <div class="category-grid">
        <div
          v-for="(m, i) in categories"
          :key="m.id"
          class="category-card"
          :class="{ featured: i === 0 }"
          @click="goKnowledge(m.id)"
        >
          <span class="category-icon" :class="m.color">{{ m.icon }}</span>
          <strong>{{ m.title }}</strong>
          <small>{{ m.desc }}</small>
          <b>{{ m.groups.reduce((n, g) => n + g.leaves.length, 0) }} 个知识点 ›</b>
        </div>
      </div>
    </section>

    <section class="dash-bottom">
      <el-card shadow="never">
        <div class="section-head"><h3>继续学习</h3><el-button link type="primary" @click="router.push({ name: 'knowledge', query: { leaf: continueLearning ? continueLearning.kpId : 'EX-03-03-01' } })">知识学习 →</el-button></div>
        <div class="continue-card" v-if="continueLearning">
          <div class="continue-icon">⌁</div>
          <div class="continue-copy">
            <strong>{{ continueLearning.title }}</strong>
            <small>上次学习：{{ continueLearning.lastViewedAt }}</small>
          </div>
          <el-button type="primary" @click="router.push({ name: 'knowledge', query: { leaf: continueLearning.kpId } })">继续学习</el-button>
        </div>
        <div class="continue-card" v-else>
          <div class="continue-icon">⌁</div>
          <div class="continue-copy">
            <strong>调用栈展开过程</strong>
            <small>异常传播 · 从基础知识点开始学习</small>
          </div>
          <el-button type="primary" @click="router.push({ name: 'knowledge', query: { leaf: 'EX-03-03-01' } })">开始学习</el-button>
        </div>
      </el-card>

      <el-card shadow="never">
        <div class="section-head"><h3>推荐练习</h3><el-button link type="primary" @click="router.push({ name: 'practice' })">进入题库 →</el-button></div>
        <div class="recommend-list">
          <button v-for="(q, i) in recs" :key="q.questionId" class="recommend-item" @click="goQuestion(q.questionId)">
            <span class="recommend-index">{{ String(i + 1).padStart(2, '0') }}</span>
            <span>
              <strong>{{ q.stem && q.stem.length > 22 ? q.stem.slice(0, 22) + '…' : q.stem }}</strong>
              <small>{{ QTYPE[q.type] }} · {{ DIFF[q.difficulty].label }} · {{ groupTitle(q.kpIds[0]) }}</small>
            </span>
            <b>开始 ›</b>
          </button>
        </div>
      </el-card>
    </section>
  </div>
</template>
