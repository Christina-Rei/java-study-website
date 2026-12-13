<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { recordApi, questionApi } from '../api'
import { QTYPE } from '../api/kbStore'
import DifficultyTag from '../components/DifficultyTag.vue'
import EmptyState from '../components/EmptyState.vue'

const router = useRouter()

const summary = ref(null)
const mastery = ref([])
const history = ref([])
const wrongQuestions = ref([])
const loading = ref(true)

const colors = ['var(--primary)', 'var(--primary)', 'var(--violet)', 'var(--orange)']

function pct(v) {
  return v == null ? 0 : Math.round(v * 100)
}

onMounted(async () => {
  try {
    const [s, m, h, w] = await Promise.all([
      recordApi.summary(),
      recordApi.mastery(),
      recordApi.history(1, 20),
      questionApi.wrongList({ page: 1, size: 100 })
    ])
    summary.value = s
    mastery.value = m || []
    history.value = (h && h.list) || []
    wrongQuestions.value = (w && w.list) || []
  } catch (e) {
    /* 错误已提示 */
  } finally {
    loading.value = false
  }
})

function openQuestion(qid) {
  router.push({ name: 'question', params: { qid } })
}
function fmtTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : ''
}
</script>

<template>
  <div v-loading="loading">
    <div class="page-head">
      <div><h1>学习记录</h1></div>
      <el-button @click="router.push({ name: 'practice' })">错题重练 ›</el-button>
    </div>

    <div class="record-stats">
      <el-card shadow="never">
        <el-statistic title="知识分类完成数" :value="summary ? summary.categoryCompleted : 0" :suffix="summary ? ('/ ' + summary.categoryTotal) : ''" />
        <small class="hint">已有 {{ summary ? summary.categoryCompleted : 0 }} 个分类完成学习</small>
      </el-card>
      <el-card shadow="never">
        <el-statistic title="题库完成率" :value="summary ? pct(summary.questionDoneRate) : 0" suffix="%" />
        <el-progress :percentage="summary ? pct(summary.questionDoneRate) : 0" :show-text="false" :stroke-width="6" style="margin-top: 8px" />
      </el-card>
      <el-card shadow="never">
        <el-statistic title="题库平均正确率" :value="summary ? pct(summary.correctRate) : 0" suffix="%" />
        <small class="hint">共作答 {{ summary ? summary.questionDone : 0 }} / {{ summary ? summary.questionTotal : 0 }} 题</small>
      </el-card>
    </div>

    <section class="records-layout">
      <el-card shadow="never">
        <div class="section-head">
          <h3>知识分类掌握情况</h3>
          <el-button link type="primary" @click="router.push({ name: 'knowledge' })">查看知识学习</el-button>
        </div>
        <div v-for="(r, i) in mastery" :key="r.moduleId" class="mastery-row">
          <span>{{ r.moduleTitle }}</span>
          <el-progress :percentage="Number(r.mastery)" :stroke-width="6" :color="colors[i % colors.length]" :show-text="false" />
          <b>{{ Number(r.mastery) }}%</b>
        </div>
      </el-card>

      <el-card shadow="never">
        <div class="section-head">
          <h3>最近题库练习</h3>
          <el-button link type="primary" @click="router.push({ name: 'practice' })">进入题库</el-button>
        </div>
        <div v-for="(h, i) in history" :key="i" class="history-item">
          <div class="history-icon" :class="{ wrong: !h.allCorrect }">{{ h.allCorrect ? '✓' : '✕' }}</div>
          <div><strong>{{ h.title }}</strong><small>{{ fmtTime(h.submittedAt) }} · {{ h.questionCount }} 题</small></div>
          <span class="history-score">{{ pct(h.correctRate) }}%</span>
        </div>
        <EmptyState v-if="history.length === 0" icon="◷" title="暂无练习记录" desc="去题库练习，完成后这里会展示练习历史。" />
      </el-card>
    </section>

    <el-card shadow="never">
      <div class="section-head">
        <h3>错题本</h3>
        <small class="hint">共 {{ wrongQuestions.length }} 题</small>
      </div>
      <template v-if="wrongQuestions.length">
        <button v-for="(q, i) in wrongQuestions" :key="q.questionId" class="wrong-item" @click="openQuestion(q.questionId)">
          <span class="wrong-num">{{ i + 1 }}</span>
          <span class="wrong-copy">
            <strong>{{ q.stem && q.stem.length > 34 ? q.stem.slice(0, 34) + '…' : q.stem }}</strong>
            <small>{{ QTYPE[q.type] }} · <DifficultyTag :difficulty="q.difficulty" /> · {{ q.groupTitle }}</small>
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
.hint { color: var(--green); font-size: 10.5px; }
</style>
