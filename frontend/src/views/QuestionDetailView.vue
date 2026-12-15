<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { kb, QTYPE } from '../api/kbStore'
import { isLoggedIn } from '../store'
import { questionApi } from '../api'
import CodeBlock from '../components/CodeBlock.vue'
import DifficultyTag from '../components/DifficultyTag.vue'

const props = defineProps({ qid: { type: String, required: true } })
const router = useRouter()

const q = ref(null)
const loading = ref(true)
const result = ref(null)
const submitted = ref(false)

const radio = ref('')
const checks = ref([])
const fillText = ref('')
const codeText = ref('')
const submitting = ref(false)
let startedAt = Date.now()

const isMulti = computed(() => q.value && q.value.type === 'multiple')
const isFill = computed(() => q.value && q.value.type === 'fill')
const isCodeCompletion = computed(() => q.value && q.value.type === 'code-completion')

async function load() {
  loading.value = true
  q.value = null
  result.value = null
  submitted.value = false
  radio.value = ''
  checks.value = []
  fillText.value = ''
  codeText.value = ''
  startedAt = Date.now()

  const cached = kb.questionById[props.qid]
  if (cached) {
    q.value = cached
    loading.value = false
  }
  try {
    q.value = await questionApi.detail(props.qid)
  } catch (e) {
    /* 错误已提示 */
  } finally {
    loading.value = false
    if (q.value && q.value.type === 'code-completion') {
      codeText.value = q.value.code || ''
    }
  }
}

onMounted(load)
watch(() => props.qid, load)

async function submit() {
  if (submitted.value || submitting.value) return
  let user = null
  if (isFill.value) {
    user = [fillText.value.trim()]
    if (!user[0]) return ElMessage.warning('请先填写答案')
  } else if (isCodeCompletion.value) {
    user = [codeText.value.trim()]
    if (!user[0]) return ElMessage.warning('请先补全代码')
  } else {
    user = isMulti.value ? [...checks.value] : (radio.value ? [radio.value] : [])
    if (!user.length) return ElMessage.warning('请先选择答案')
  }

  if (!isLoggedIn()) {
    ElMessage.warning('请先登录后再提交答案')
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }

  submitting.value = true
  try {
    const r = await questionApi.submit(props.qid, {
      answer: user,
      elapsedMs: Date.now() - startedAt
    })
    result.value = r
    submitted.value = true
    ElMessage({ message: r.correct ? '回答正确，继续加油！' : '回答错误，已收录错题本', type: r.correct ? 'success' : 'warning' })
  } catch (e) {
    /* 错误已提示 */
  } finally {
    submitting.value = false
  }
}

function retry() {
  radio.value = ''
  checks.value = []
  fillText.value = ''
  codeText.value = isCodeCompletion.value ? (q.value && q.value.code || '') : ''
  result.value = null
  submitted.value = false
  startedAt = Date.now()
}

function resetCode() {
  codeText.value = q.value && q.value.code || ''
}

function answerText() {
  const opts = q.value ? q.value.options || [] : []
  return (result.value.correctAnswer || []).map(a => {
    const o = opts.find(x => x.key === a)
    return a + (o ? '. ' + o.text : '')
  }).join('；')
}

function wrongHint() {
  const key = isMulti.value ? (checks.value[0] || '') : radio.value
  const cw = result.value && result.value.commonWrong
  return (cw && key && cw[key]) ? cw[key] : ''
}

function goKnowledge(id) {
  router.push({ name: 'knowledge', query: { leaf: id } })
}
function optionText(key) {
  const o = (q.value && q.value.options || []).find(x => x.key === key)
  return o ? o.text : ''
}

// 上一题 / 下一题：按题库列表顺序推进
const qlist = computed(() => kb.questions)
const prevQuestion = computed(() => {
  const i = qlist.value.findIndex(x => x.questionId === props.qid)
  return i > 0 ? qlist.value[i - 1] : null
})
const nextQuestion = computed(() => {
  const i = qlist.value.findIndex(x => x.questionId === props.qid)
  return i >= 0 && i < qlist.value.length - 1 ? qlist.value[i + 1] : null
})
function goPrev() {
  if (prevQuestion.value) {
    router.push({ name: 'question', params: { qid: prevQuestion.value.questionId } })
  }
}
function goNext() {
  if (nextQuestion.value) {
    router.push({ name: 'question', params: { qid: nextQuestion.value.questionId } })
  }
}
</script>

<template>
  <div v-if="q">
    <div class="page-head">
      <div>
        <h1>题目详情</h1>
        <p class="sub">{{ q.questionId }} · {{ QTYPE[q.type] }} · {{ (q.kpIds || []).map(id => kb.leafById[id] ? kb.leafById[id].groupTitle : id).join(' / ') }}</p>
      </div>
      <div style="display: flex; gap: 8px">
        <el-button @click="router.push({name:'assistant',query:{qid, hint: submitted ? '0' : '1'}})">{{submitted?'让 AI 讲解':'获取提示'}}</el-button>
        <el-button @click="router.push({ name: 'practice' })">返回题库</el-button>
        <el-button :disabled="!prevQuestion" @click="goPrev">上一题</el-button>
        <el-button type="primary" :disabled="!nextQuestion" @click="goNext">下一题</el-button>
      </div>
    </div>

    <section class="practice-layout">
      <el-card shadow="never">
        <div class="q-meta">
          <el-tag effect="dark" color="var(--violet)" style="border: 0">{{ QTYPE[q.type] }}</el-tag>
          <DifficultyTag :difficulty="q.difficulty" />
          <el-tag v-if="isMulti" size="small" effect="plain" type="info">多选</el-tag>
          <span class="q-progress">{{ q.questionId }}</span>
        </div>
        <h2 class="q-stem">{{ q.stem }}</h2>
        <!-- 代码补全：可编辑代码块，直接在代码里书写/补全 -->
        <div v-if="isCodeCompletion" class="code-editor">
          <div class="code-head">
            <span><span class="dot"><i></i><i></i><i></i></span>{{ q.questionId }}.java（可直接编辑补全）</span>
            <el-button link size="small" @click="resetCode">重置代码</el-button>
          </div>
          <textarea
            v-model="codeText"
            class="code-editor-area"
            :rows="12"
            spellcheck="false"
            :disabled="submitted"
          ></textarea>
        </div>

        <!-- 其它带代码的题（代码阅读）：只读代码块 -->
        <CodeBlock v-else-if="q.code" :code="q.code" :filename="q.questionId + '.java'" class="q-code" />

        <!-- 非代码补全的作答区 -->
        <template v-if="!isCodeCompletion">
          <el-input
            v-if="isFill"
            v-model="fillText"
            placeholder="填写关键字或动作，如：捕获 / catch / try-catch"
            :disabled="submitted"
          />

          <el-radio-group v-else-if="!isMulti" v-model="radio" class="options" :disabled="submitted">
            <el-radio v-for="o in q.options" :key="o.key" :value="o.key" class="option" border>
              {{ o.key }}. {{ o.text }}
            </el-radio>
          </el-radio-group>

          <el-checkbox-group v-else v-model="checks" class="options" :disabled="submitted">
            <el-checkbox v-for="o in q.options" :key="o.key" :value="o.key" class="option" border>
              {{ o.key }}. {{ o.text }}
            </el-checkbox>
          </el-checkbox-group>
        </template>

        <el-alert
          v-if="submitted && result"
          :title="result.correct ? '✓ 回答正确' : '× 回答错误'"
          :type="result.correct ? 'success' : 'error'"
          :closable="false"
          class="feedback"
        >
          <p v-if="!result.correct"><b>正确答案：</b>{{ answerText() }}</p>
          <p>{{ result.explanation }}</p>
          <p v-if="wrongHint()"><b>易错提示：</b>{{ wrongHint() }}</p>
          <p class="ref">
            <b>关联知识点：</b>
            <el-button v-for="id in (q.kpIds || [])" :key="id" link type="primary" @click="goKnowledge(id)">
              {{ kb.leafById[id] ? kb.leafById[id].title : id }}
            </el-button>
          </p>
        </el-alert>

        <div class="q-actions">
          <el-button v-if="submitted" @click="retry">重新作答</el-button>
          <el-button v-else type="primary" :loading="submitting" @click="submit">提交答案</el-button>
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
            <button v-for="id in (q.kpIds || [])" :key="id" @click="goKnowledge(id)">{{ kb.leafById[id] ? kb.leafById[id].title : id }} ›</button>
          </div>
        </el-card>
      </aside>
    </section>
  </div>

  <el-empty v-else :description="loading ? '正在加载题目…' : '题目不存在'" />
</template>

<style scoped>
.q-meta { display: flex; align-items: center; gap: 7px; margin-bottom: 16px; flex-wrap: wrap; }
.q-meta .q-progress { margin-left: auto; color: var(--text-placeholder); font-size: 11px; }
.q-stem { margin: 0 0 16px; font-size: 16px; line-height: 1.7; color: var(--text-primary); }
.q-code { margin: 0 0 18px; }
.code-editor { border-radius: 9px; overflow: hidden; background: var(--bg-code); border: 1px solid var(--border-light); }
.code-editor-area {
  display: block; width: 100%;
  padding: 14px 16px;
  font: 12px/1.8 'SF Mono', 'Cascadia Code', Consolas, 'Courier New', monospace;
  background: transparent; color: var(--code-text);
  border: none; outline: none; resize: vertical;
  min-height: 220px; box-sizing: border-box;
}
.options { display: flex; flex-direction: column; gap: 9px; width: 100%; }
.option { margin: 0; width: 100%; height: auto; padding: 10px 13px; }
.feedback { margin-top: 16px; }
.feedback p { margin: 0 0 6px; font-size: 12px; line-height: 1.8; }
.feedback .ref { color: var(--text-placeholder); font-size: 11px; }
.q-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 18px; }
.practice-side { display: grid; gap: 14px; align-content: start; }
.side-title { margin: 0 0 11px; font-size: 12.5px; color: var(--text-primary); }
.side-desc { color: var(--text-placeholder); font-size: 11.5px; line-height: 1.7; margin: 0; }
</style>
