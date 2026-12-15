<script setup>
import { ref, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { kbApi } from '../api'
import { kb } from '../api/kbStore'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const router = useRouter()
const query = ref('')
const results = ref([])
const searching = ref(false)
const hot = ref(['异常传播', 'try-catch', '受检异常'])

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

let timer = null
function onInput() {
  clearTimeout(timer)
  const q = query.value.trim()
  if (!q) {
    results.value = []
    return
  }
  timer = setTimeout(async () => {
    searching.value = true
    try {
      const r = await kbApi.search(q, 8)
      results.value = (r && r.hits) || []
    } catch (e) {
      results.value = []
    } finally {
      searching.value = false
    }
  }, 250)
}

function openHit(hit) {
  emit('update:modelValue', false)
  const kpId = (hit.kpIds && hit.kpIds[0]) || null
  if (kpId && kb.leafById[kpId]) {
    router.push({ name: 'knowledge', query: { leaf: kpId } })
  } else {
    router.push({ name: 'knowledge' })
  }
}

function short(hit) {
  const t = hit.text || ''
  return t.length > 60 ? t.slice(0, 60) + '…' : t
}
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
    <div class="search-results" v-loading="searching">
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
        <button v-for="hit in results" :key="hit.chunkId" class="search-result" @click="openHit(hit)">
          <div class="sr-title">{{ hit.title }}
            <el-tag size="small" effect="plain" type="info">{{ hit.kpIds && hit.kpIds[0] }}</el-tag>
          </div>
          <div class="sr-desc">{{ short(hit) }}</div>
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
  color: var(--text-placeholder);
  font-size: 20px;
}
.search-results {
  max-height: 420px;
  overflow: auto;
  min-height: 120px;
}
.search-tip {
  margin: 6px 8px;
  color: var(--text-placeholder);
  font-size: 10.5px;
}
</style>
