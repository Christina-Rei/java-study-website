<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { highlightJava, copyText } from '../utils/highlight'

const props = defineProps({
  code: { type: String, default: '' },
  filename: { type: String, default: 'Example.java' }
})

const html = computed(() => highlightJava(props.code))

function onCopy() {
  copyText(props.code, () => ElMessage.success('代码已复制到剪贴板'))
}
</script>

<template>
  <div class="code-block">
    <div class="code-head">
      <span><span class="dot"><i></i><i></i><i></i></span>{{ filename }}</span>
      <el-button link size="small" @click="onCopy">复制</el-button>
    </div>
    <pre class="code-content" v-html="html"></pre>
  </div>
</template>
