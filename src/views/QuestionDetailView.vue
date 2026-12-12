<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { questions, leafById, QTYPE } from '../data'
import { addWrong } from '../store'
import CodeBlock from '../components/CodeBlock.vue'
import DifficultyTag from '../components/DifficultyTag.vue'

const props = defineProps({ qid: { type: String, required: true } })
const router = useRouter()

const q = computed(() => questions.find(x => x.id === props.qid) || questions[0])
const isMulti = computed(() => q.value.type === 'multiple')
const isFill = computed(() => q.value.type === 'fill')

const radio = ref('')
const checks = ref([])
const fillText = ref('')
const answered = ref(false)
const correct = ref(false)

function submit() {
  if (answered.value) return
  let user = null
  if (isFill.value) {
    user = fillText.value.trim()
    if (!user) return ElMessage.warning('请先填写答案')
  } else {
    user = isMulti.value ? [...checks.value] : (radio.value ? [radio.value] : [])
    if (!user.length) return ElMessage.warning('请先选择答案')
  }
  const ok = isFill.value
    ? q.value.answer.some(a => a.toLowerCase() === user.toLowerCase())
    : sameSet(user, q.value.answer)
  answered.value = true
  correct.value = ok
  if (!ok) addWrong(q.value.id)
  ElMessage({ message: ok ? '回答正确，继续加油！' : '已加入错题本，可查看解析', type: ok ? 'success' : 'warning' })
}

function sameSet(a, b) {
  const A = new Set(a)
  const B = new Set(b)
  if (A.size !== B.size) return false
  return [...A].every(x => B.has(x))
}

function retry() {
  radio.value = ''
  checks.value = []
  fillText.value = ''
  answered.value = false
  correct.value = false
}

function answerText() {
  return q.value.answer
    .map(a => (isFill.value ? a : a + '. ' + (q.value.options.find(o => o[0] === a)?.[1] || '')))
    .join('；')
}

function wrongHint() {
  const key = isMulti.value ? checks.value[0] : radio.value
  return q.value.wrong && key ? q.value.wrong[key] : ''
}

function goKnowledge(id) {
  router.push({ name: 'knowledge', query: { leaf: id } })
}
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1>题目详情</h1>
        <p class="sub">{{ q.id }} · {{ QTYPE[q.type] }} · {{ q.kp.map(id => leafById[id].groupTitle).join(' / ') }}</p>
      </div>
      <el-button @click="router.push({ name: 'practice' })">返回题库</el-button>
    </div>

    <section class="practice-layout">
      <el-card shadow="never">
        <div class="q-meta">
          <el-tag effect="dark" color="#8b7ff0" style="border: 0">{{ QTYPE[q.type] }}</el-tag>
          <DifficultyTag :difficulty="q.difficulty" />
          <el-tag v-if="isMulti" size="small" effect="plain" type="info">多选</el-tag>
          <span class="q-progress">{{ q.id }}</span>
        </div>
        <h2 class="q-stem">{{ q.stem }}</h2>
        <CodeBlock v-if="q.code" :code="q.code" :filename="q.id + '.java'" class="q-code" />

        <el-input
          v-if="isFill"
          v-model="fillText"
          placeholder="填写关键字或动作，如：捕获 / catch / try-catch"
          :disabled="answered"
        />

        <el-radio-group v-else-if="!isMulti" v-model="radio" class="options" :disabled="answered">
          <el-radio v-for="o in q.options" :key="o[0]" :value="o[0]" class="option" border>
            {{ o[0] }}. {{ o[1] }}
          </el-radio>
        </el-radio-group>

        <el-checkbox-group v-else v-model="checks" class="options" :disabled="answered">
          <el-checkbox v-for="o in q.options" :key="o[0]" :value="o[0]" class="option" border>
            {{ o[0] }}. {{ o[1] }}
          </el-checkbox>
        </el-checkbox-group>

        <el-alert
          v-if="answered"
          :title="correct ? '✓ 回答正确' : '× 回答错误'"
          :type="correct ? 'success' : 'error'"
          :closable="false"
          class="feedback"
        >
          <p v-if="!correct"><b>正确答案：</b>{{ answerText() }}</p>
          <p>{{ q.explanation }}</p>
          <p v-if="wrongHint()"><b>易错提示：</b>{{ wrongHint() }}</p>
          <p class="ref">
            <b>关联知识点：</b>
            <el-button v-for="id in q.kp" :key="id" link type="primary" @click="goKnowledge(id)">
              {{ leafById[id].title }}
            </el-button>
          </p>
        </el-alert>

        <div class="q-actions">
          <el-button v-if="answered" @click="retry">重新作答</el-button>
          <el-button v-else type="primary" @click="submit">提交答案</el-button>
        </div>
      </el-card>

      <aside class="practice-side">
        <el-card shadow="never">
          <h3 class="side-title">题目解析</h3>
          <p class="side-desc">提交答案后，此处展示正确答案、判定反馈与详细解析。</p>
        </el-card>
        <el-card shadow="never">
          <h3 class="side-title">关联知识</h3>
          <div class="aside-links">
            <button v-for="id in q.kp" :key="id" @click="goKnowledge(id)">{{ leafById[id].title }} ›</button>
          </div>
        </el-card>
      </aside>
    </section>
  </div>
</template>

<style scoped>
.q-meta { display: flex; align-items: center; gap: 7px; margin-bottom: 16px; flex-wrap: wrap; }
.q-meta .q-progress { margin-left: auto; color: #66748c; font-size: 11px; }
.q-stem { margin: 0 0 16px; font-size: 16px; line-height: 1.7; color: #e8eefb; }
.q-code { margin: 0 0 18px; }
.options { display: flex; flex-direction: column; gap: 9px; width: 100%; }
.option { margin: 0; width: 100%; height: auto; padding: 10px 13px; }
.feedback { margin-top: 16px; }
.feedback p { margin: 0 0 6px; font-size: 12px; line-height: 1.8; }
.feedback .ref { color: #66748c; font-size: 11px; }
.q-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 18px; }
.practice-side { display: grid; gap: 14px; align-content: start; }
.side-title { margin: 0 0 11px; font-size: 12.5px; color: #e8eefb; }
.side-desc { color: #66748c; font-size: 11.5px; line-height: 1.7; margin: 0; }
</style>
