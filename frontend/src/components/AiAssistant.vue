<script setup>
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { store, isLoggedIn } from '../store'
import { aiApi } from '../api'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const router = useRouter()

const input = ref('')
const taRef = ref(null)
const conversationId = ref(null)
const messages = ref([
  { role: 'ai', text: '你好，我是 java智学 的 AI 助手。我可以解释异常知识、分析 Java 代码、讲解易错点，回答会附带知识库来源。试试下面的快捷问题，或直接粘贴代码。' }
])
const typing = ref(false)
const boxRef = ref(null)

const shortcuts = [
  '帮我解释异常传播机制',
  'try-catch-finally 如何执行？',
  'throw 和 throws 有什么区别？',
  '帮我分析这段代码：try { return 1; } finally { return 2; }'
]

function scrollBottom() {
  nextTick(() => {
    const el = boxRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

function autoGrow() {
  const el = taRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 120) + 'px'
}

async function send() {
  const text = input.value.trim()
  if (!text || typing.value) return
  if (!isLoggedIn()) {
    ElMessage.warning('请先登录后使用 AI 助手')
    emit('update:modelValue', false)
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }

  messages.value.push({ role: 'user', text })
  input.value = ''
  nextTick(autoGrow)
  scrollBottom()
  typing.value = true
  try {
    const r = await aiApi.chat({
      message: text,
      conversationId: conversationId.value || undefined,
      context: {
        leafId: store.aiContext.leafId,
        questionId: store.aiContext.questionId,
        page: store.aiContext.page
      }
    })
    conversationId.value = r.conversationId
    const refText = (r.refs && r.refs.length)
      ? r.refs.map(x => x.title + (x.url ? '（' + x.url + '）' : '')).join('；')
      : null
    messages.value.push({ role: 'ai', text: r.answer || '', ref: refText })
  } catch (e) {
    messages.value.push({ role: 'ai', text: '抱歉，AI 助手暂时不可用，请稍后再试。' })
  } finally {
    typing.value = false
    scrollBottom()
  }
}

function onKeydown(e) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    send()
  }
}
</script>

<template>
  <el-drawer
    :model-value="modelValue"
    @update:model-value="emit('update:modelValue', $event)"
    direction="rtl"
    size="300px"
    :with-header="false"
    class="ai-drawer"
  >
    <div class="ai-drawer-body">
      <header class="ai-drawer-head">
        <div class="id">
          <span class="ai-avatar">✦</span>
          <div><strong>AI助手</strong><small>Java 异常学习助手</small></div>
        </div>
        <button class="close" @click="emit('update:modelValue', false)">×</button>
      </header>
      <div class="ai-context">
        <span>当前上下文</span>
        <strong>{{ store.aiContext.title }}</strong>
      </div>
      <div ref="boxRef" class="ai-messages">
        <div v-for="(m, i) in messages" :key="i" class="ai-msg" :class="m.role">
          <span v-if="m.role === 'ai'" class="ai-msg-avatar">✦</span>
          <div class="ai-msg-bubble">
            <div class="ai-msg-text">{{ m.text }}</div>
            <div v-if="m.ref" class="ai-ref">参考：{{ m.ref }}</div>
          </div>
        </div>
        <div v-if="messages.length === 1" class="ai-shortcuts">
          <button v-for="s in shortcuts" :key="s" @click="input = s; send()">{{ s }}</button>
        </div>
        <div v-if="typing" class="ai-typing"><i></i><i></i><i></i></div>
      </div>
      <footer class="ai-input">
        <div class="ai-input-box">
          <textarea
            ref="taRef"
            v-model="input"
            rows="1"
            placeholder="输入问题或粘贴 Java 代码…"
            @keydown="onKeydown"
            @input="autoGrow"
          ></textarea>
          <button :disabled="typing || !input.trim()" @click="send" title="发送">↑</button>
        </div>
      </footer>
    </div>
  </el-drawer>
</template>

<style scoped>
.ai-drawer-head {
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
  height: 64px;
}
.ai-drawer-head .id { display: flex; align-items: center; gap: 10px; }
.ai-avatar {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: linear-gradient(135deg, var(--primary), var(--violet));
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 15px;
}
.ai-drawer-head strong, .ai-drawer-head small { display: block; line-height: 1.3; }
.ai-drawer-head strong { font-size: 13px; color: var(--text-primary); }
.ai-drawer-head small { color: var(--text-placeholder); font-size: 9.5px; }
.ai-drawer-head .close {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: var(--bg-elevated);
  color: var(--text-placeholder);
  font-size: 17px;
  border: 0;
  cursor: pointer;
}
.ai-drawer-head .close:hover { color: var(--text-primary); }
.ai-context {
  margin: 9px 12px 0;
  height: 44px;
  border-radius: 8px;
  background: var(--bg-elevated);
  border: 1px solid var(--border-light);
  padding: 8px 10px;
}
.ai-context span, .ai-context strong { display: block; }
.ai-context span { color: var(--text-placeholder); font-size: 9px; margin-bottom: 3px; }
.ai-context strong { color: var(--text-regular); font-size: 11px; font-weight: 600; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.ai-messages { flex: 1; overflow: auto; padding: 16px 14px; }
.ai-input {
  border-top: 1px solid var(--border);
  padding: 10px 12px;
}
.ai-input-box {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  border: 1px solid var(--border);
  border-radius: 12px;
  background: var(--bg-input);
  padding: 8px 8px 8px 12px;
  transition: border-color 0.15s;
}
.ai-input-box:focus-within { border-color: var(--primary); }
.ai-input-box textarea {
  flex: 1;
  border: 0;
  background: transparent;
  resize: none;
  outline: 0;
  min-height: 22px;
  max-height: 120px;
  padding: 4px 0;
  font-size: 12.5px;
  line-height: 1.5;
  color: var(--text-primary);
  font-family: inherit;
}
.ai-input-box textarea::placeholder { color: var(--text-placeholder); }
.ai-input-box button {
  width: 32px;
  height: 32px;
  flex: none;
  border-radius: 9px;
  background: var(--primary);
  color: #fff;
  font-size: 16px;
  display: grid;
  place-items: center;
  border: 0;
  cursor: pointer;
  transition: opacity 0.15s;
}
.ai-input-box button:disabled { opacity: 0.4; cursor: not-allowed; }
</style>
