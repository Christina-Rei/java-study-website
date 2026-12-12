<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { questions, leafById, QTYPE } from '../data'
import { store } from '../store'
import DifficultyTag from '../components/DifficultyTag.vue'
import EmptyState from '../components/EmptyState.vue'

const router = useRouter()

const wrongQuestions = computed(() =>
  store.wrongIds.map(id => questions.find(q => q.id === id)).filter(Boolean)
)

const mastery = [
  { name: '异常的概念与体系', pct: 88, color: '#5b8cff' },
  { name: '异常的捕获与处理', pct: 76, color: '#5b8cff' },
  { name: '异常的抛出与声明', pct: 62, color: '#8b7ff0' },
  { name: '自定义异常与异常设计', pct: 48, color: '#e0a458' }
]

const history = [
  { t: '调用栈展开过程练习', d: '今天 14:32 · 2 题', s: '100%', ok: true },
  { t: 'finally 覆盖陷阱练习', d: '昨天 16:08 · 1 题', s: '100%', ok: true },
  { t: '编译期检查规则练习', d: '2026-12-10 · 3 题', s: '67%', ok: false }
]

function openQuestion(qid) {
  router.push({ name: 'question', params: { qid } })
}
</script>

<template>
  <div>
    <div class="page-head">
      <div><h1>学习记录</h1><p class="sub">查看知识分类掌握情况、题库练习与薄弱知识点</p></div>
      <el-button @click="router.push({ name: 'practice' })">错题重练 ›</el-button>
    </div>

    <div class="record-stats">
      <el-card shadow="never">
        <el-statistic title="知识分类完成数" :value="3" suffix="/ 4" />
        <small class="hint">已有 3 个分类开始学习</small>
      </el-card>
      <el-card shadow="never">
        <el-statistic title="题库完成率" :value="75" suffix="%" />
        <el-progress :percentage="75" :show-text="false" :stroke-width="6" style="margin-top: 8px" />
      </el-card>
      <el-card shadow="never">
        <el-statistic title="题库平均正确率" :value="83" suffix="%" />
        <small class="hint">较上周提升 5%</small>
      </el-card>
    </div>

    <section class="records-layout">
      <el-card shadow="never">
        <div class="section-head">
          <h3>知识分类掌握情况</h3>
          <el-button link type="primary" @click="router.push({ name: 'knowledge' })">查看知识学习</el-button>
        </div>
        <div v-for="r in mastery" :key="r.name" class="mastery-row">
          <span>{{ r.name }}</span>
          <el-progress :percentage="r.pct" :stroke-width="6" :color="r.color" :show-text="false" />
          <b>{{ r.pct }}%</b>
        </div>
      </el-card>

      <el-card shadow="never">
        <div class="section-head">
          <h3>最近题库练习</h3>
          <el-button link type="primary" @click="router.push({ name: 'practice' })">进入题库</el-button>
        </div>
        <div v-for="(h, i) in history" :key="i" class="history-item">
          <div class="history-icon" :class="{ wrong: !h.ok }">{{ h.ok ? '✓' : '✕' }}</div>
          <div><strong>{{ h.t }}</strong><small>{{ h.d }}</small></div>
          <span class="history-score">{{ h.s }}</span>
        </div>
      </el-card>
    </section>

    <el-card shadow="never">
      <div class="section-head">
        <h3>错题本</h3>
        <small class="hint">共 {{ wrongQuestions.length }} 题</small>
      </div>
      <template v-if="wrongQuestions.length">
        <button v-for="(q, i) in wrongQuestions" :key="q.id" class="wrong-item" @click="openQuestion(q.id)">
          <span class="wrong-num">{{ i + 1 }}</span>
          <span class="wrong-copy">
            <strong>{{ q.stem.length > 34 ? q.stem.slice(0, 34) + '…' : q.stem }}</strong>
            <small>{{ QTYPE[q.type] }} · <DifficultyTag :difficulty="q.difficulty" /> · {{ leafById[q.kp[0]].groupTitle }}</small>
          </span>
          <b>重新练习 ›</b>
        </button>
      </template>
      <EmptyState v-else icon="✓" title="暂无错题" desc="去题库练习，答错的题会自动收录到这里。" />
    </el-card>
  </div>
</template>

<style scoped>
.record-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; margin-bottom: 14px; }
.hint { color: #55c39a; font-size: 10.5px; }
</style>
