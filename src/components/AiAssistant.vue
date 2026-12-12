<script setup>
import { ref, nextTick } from 'vue'
import { store } from '../store'
import { searchKnowledge, knowledgeContent } from '../data'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const input = ref('')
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

function aiReply(q) {
  const t = q.toLowerCase()
  const hasCode = /try|catch|finally|return|throw|throws|public|class|void|\{|\}/.test(q) && q.length > 24

  if (/finally[\s\S]*return|return[\s\S]*finally/.test(q) || (hasCode && /return 1/.test(t) && /return 2/.test(t))) {
    return { text: '这段代码体现了 finally 的「return 覆盖陷阱」：try 中先 return 1 确定了返回值，随后进入 finally 执行 return 2，最终覆盖为 2，方法返回 2。\n\n若 finally 中只是打印而不 return，则返回 1。建议避免在 finally 中写 return / throw / break，否则结果难以预料。', ref: 'The Java Tutorials — The finally Block' }
  }
  if (/throw.*throws|throws.*throw/.test(t) && /区别|不同|vs/.test(q)) {
    return { text: 'throw 和 throws 的区别：\n· throw 是语句，出现在方法体内，后面跟一个异常对象，动作是「抛出」；\n· throws 是声明，出现在方法签名上，后面跟异常类型，表示「可能抛出」。\n\n记法：throws 在方法签名上，throw 在方法体内。', ref: 'The Java Tutorials — Exceptions' }
  }
  if (/try-catch|try/.test(t) && /finally/.test(t) && /执行|顺序|流程|怎么/.test(q)) {
    return { text: 'try-catch-finally 的执行流程：\n1. try 块中异常点之前的语句正常执行；\n2. 一旦抛出异常，try 剩余语句被跳过，控制流跳到第一个匹配的 catch；\n3. catch 处理完后，finally 必定执行（用于释放资源）；\n4. 最后执行 try-catch-finally 之后的语句。\n\n注意：finally 在 return 提前退出时也会执行，只有 System.exit、JVM 崩溃等极端情况不执行。', ref: 'The Java Tutorials — The finally Block' }
  }
  if (/异常传播|传播机制|栈展开|调用栈/.test(q)) {
    return { text: '异常传播（栈展开）机制：异常从抛出点开始，逐层向上寻找匹配的 catch，途经的每个方法帧依次出栈；每一层的 finally 都会执行。\n\n例如异常在方法 c 抛出、方法 a 才捕获，传播路径为 c → b → a。理解栈展开是定位异常的关键——异常在哪一层被捕获，哪一层的 finally 会执行。', ref: 'The Java Tutorials — Exceptions › Catching and Handling' }
  }
  if (/受检|checked|检查异常|编译期/.test(q)) {
    return { text: '受检异常（checked exception）指 Exception 中排除 RuntimeException 及其子类后的部分，例如 IOException、SQLException。\n\n编译期检查规则（JLS 11.2）：方法体可能抛出的受检异常必须被 catch 捕获或写进 throws 子句，否则编译失败，典型报错 unreported exception。非受检异常（Error、RuntimeException）不受此约束。', ref: 'Java Language Specification SE 17, §11.2' }
  }
  if (/try-with-resources|自动关闭|资源|AutoCloseable/.test(q)) {
    return { text: 'try-with-resources（TWR）自动关闭资源，资源类必须实现 AutoCloseable。多个资源按声明顺序的逆序关闭；try 块与 close() 同时抛异常时，close() 的异常被标记为 suppressed，可通过 getSuppressed() 读取。', ref: 'JDK 17 API — java.lang.AutoCloseable / Throwable.getSuppressed()' }
  }
  if (/栈轨迹|stack trace|Caused by|定位/.test(q)) {
    return { text: '阅读栈轨迹的方法：第一行是异常类型+消息；at 行自上而下表示从抛出点到调用入口。定位时先找第一个属于自己项目包名的帧，那一行通常就是真正出错的地方；若有 Caused by 段，最底层的才是根因。', ref: 'Java Language Specification SE 17, Chapter 11' }
  }
  const hits = searchKnowledge(q)
  if (hits.length) {
    const l = hits[0]
    const c = knowledgeContent[l.id]
    return { text: '关于「' + l.title + '」：\n' + (c ? c.o : '') + '\n\n核心要点可进入该知识点查看代码讲解与例题解析。', ref: '知识库片段 · ' + l.title }
  }
  return { text: '知识库中没有与这个问题直接相关的内容。\n\n本平台当前聚焦「Java 异常体系与异常处理设计」专题，你可以换个问法，例如：\n· 解释异常传播机制\n· try-catch-finally 如何执行\n· throw 和 throws 有什么区别', ref: null }
}

function send() {
  const text = input.value.trim()
  if (!text || typing.value) return
  messages.value.push({ role: 'user', text })
  input.value = ''
  scrollBottom()
  typing.value = true
  setTimeout(() => {
    typing.value = false
    const r = aiReply(text)
    messages.value.push({ role: 'ai', text: r.text, ref: r.ref })
    scrollBottom()
  }, 650)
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
          <span v-if="m.role === 'ai'" style="white-space: pre-wrap">{{ m.text }}</span>
          <span v-else>{{ m.text }}</span>
          <span v-if="m.ref" class="ai-ref">参考：{{ m.ref }}</span>
        </div>
        <div v-if="messages.length === 1" class="ai-shortcuts">
          <button v-for="s in shortcuts" :key="s" @click="input = s; send()">{{ s }}</button>
        </div>
        <div v-if="typing" class="ai-typing"><i></i><i></i><i></i></div>
      </div>
      <footer class="ai-input">
        <textarea v-model="input" placeholder="输入问题或粘贴 Java 代码…" @keydown="onKeydown"></textarea>
        <button :disabled="typing" @click="send">↑</button>
      </footer>
    </div>
  </el-drawer>
</template>

<style scoped>
.ai-drawer-head {
  border-bottom: 1px solid #262f42;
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
  background: linear-gradient(135deg, #5b8cff, #8b7ff0);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 15px;
}
.ai-drawer-head strong, .ai-drawer-head small { display: block; line-height: 1.3; }
.ai-drawer-head strong { font-size: 13px; color: #e8eefb; }
.ai-drawer-head small { color: #66748c; font-size: 9.5px; }
.ai-drawer-head .close {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: #1a2233;
  color: #66748c;
  font-size: 17px;
  border: 0;
  cursor: pointer;
}
.ai-context {
  margin: 9px 12px 0;
  height: 44px;
  border-radius: 8px;
  background: #1a2233;
  border: 1px solid #232c40;
  padding: 8px 10px;
}
.ai-context span, .ai-context strong { display: block; }
.ai-context span { color: #66748c; font-size: 9px; margin-bottom: 3px; }
.ai-context strong { color: #a9b5c9; font-size: 11px; font-weight: 600; }
.ai-messages { flex: 1; overflow: auto; padding: 14px 12px; }
.ai-input {
  border-top: 1px solid #262f42;
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 10px 12px;
}
.ai-input textarea {
  flex: 1;
  height: 64px;
  border: 1px solid #262f42;
  border-radius: 9px;
  background: #111826;
  resize: none;
  outline: 0;
  padding: 9px;
  font-size: 11.5px;
  color: #e8eefb;
  font-family: inherit;
}
.ai-input button {
  width: 34px;
  height: 34px;
  flex: none;
  border-radius: 8px;
  background: #5b8cff;
  color: #fff;
  font-size: 16px;
  display: grid;
  place-items: center;
  border: 0;
  cursor: pointer;
}
.ai-input button:disabled { opacity: 0.5; }
</style>
