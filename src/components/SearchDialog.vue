<script setup>
import { ref, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { searchKnowledge, knowledgeContent } from '../data'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const router = useRouter()
const query = ref('')
const results = ref([])

watch(
  () => props.modelValue,
  v => {
    if (v) {
      query.value = ''
      results.value = []
      nextTick(() => document.getElementById('global-search-input')?.focus())
    }
  }
)

function onInput() {
  results.value = searchKnowledge(query.value)
}

function openLeaf(id) {
  emit('update:modelValue', false)
  router.push({ name: 'knowledge', query: { leaf: id } })
}

function short(id) {
  const c = knowledgeContent[id]
  return c ? c.o : ''
}

const hot = ['异常传播', 'try-catch', '受检异常']
</script>

<template>
  <el-dialog
    :model-value="modelValue"
    @update:model-value="emit('update:modelValue', $event)"
    width="560px"
    :show-close="false"
    append-to-body
  >
    <template #header>
      <div class="search-input-wrap">
        <span class="search-symbol">⌕</span>
        <el-input
          id="global-search-input"
          v-model="query"
          placeholder="搜索异常处理知识…"
          clearable
          @input="onInput"
        />
      </div>
    </template>
    <div class="search-results">
      <template v-if="!query.trim()">
        <p class="search-tip">热门搜索</p>
        <button v-for="h in hot" :key="h" class="search-result" @click="query = h; onInput()">
          <div class="sr-title">{{ h }}<el-tag size="small" effect="plain">推荐</el-tag></div>
        </button>
      </template>
      <template v-else-if="results.length === 0">
        <el-empty description="未找到相关内容，换个关键词试试" :image-size="80" />
      </template>
      <template v-else>
        <button v-for="l in results" :key="l.id" class="search-result" @click="openLeaf(l.id)">
          <div class="sr-title">{{ l.title }}<el-tag size="small" effect="plain" type="info">{{ l.groupTitle }}</el-tag></div>
          <div class="sr-desc">{{ short(l.id) }}</div>
        </button>
      </template>
    </div>
  </el-dialog>
</template>

<style scoped>
.search-input-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}
.search-input-wrap .search-symbol {
  color: #66748c;
  font-size: 20px;
}
.search-results {
  max-height: 420px;
  overflow: auto;
}
.search-tip {
  margin: 6px 8px;
  color: #66748c;
  font-size: 10.5px;
}
</style>
