<script setup>
import { ref, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppSidebar from './components/AppSidebar.vue'
import AppTopbar from './components/AppTopbar.vue'
import AiAssistant from './components/AiAssistant.vue'
import SearchDialog from './components/SearchDialog.vue'
import { store, isLoggedIn } from './store'
import { kb } from './api/kbStore'

const aiVisible = ref(false)
const searchVisible = ref(false)
const route = useRoute()
const router = useRouter()

const isLogin = computed(() => route.name === 'login')

function openAi() {
  if (route.name === 'assistant') return
  if (!isLoggedIn()) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  aiVisible.value = true
}
function openSearch() {
  searchVisible.value = true
}

// 随路由更新 AI 助手上下文
watch(
  () => [route.name, route.params.qid, route.query.leaf, route.query.module, route.query.group],
  () => {
    const name = route.name
    if (name === "assistant") aiVisible.value=false
    let title = 'Java 异常学习'
    let leafId = null
    let questionId = null
    if (name === 'knowledge') {
      const l = kb.leafById[route.query.leaf]
      title = l ? '知识学习 · ' + l.title : '知识学习'
      leafId = route.query.leaf || null
    } else if (name === 'practice') {
      if (route.query.leaf && kb.leafById[route.query.leaf]) title = '题库 · ' + kb.leafById[route.query.leaf].title
      else if (route.query.group && kb.groupById[route.query.group]) title = '题库 · ' + kb.groupById[route.query.group].title
      else if (route.query.module && kb.moduleById[route.query.module]) title = '题库 · ' + kb.moduleById[route.query.module].title
      else title = '题库'
      leafId = route.query.leaf || null
    } else if (name === 'question') {
      title = '题目 · ' + route.params.qid
      questionId = route.params.qid
    } else if (name === 'records') {
      title = '学习记录 · 薄弱知识'
    } else if (name === 'profile') {
      title = '个人中心'
    }
    store.aiContext = { title, page: name, leafId, questionId }
  },
  { immediate: true }
)
</script>

<template>
  <div v-if="isLogin" class="app-shell app-shell--bare">
    <main class="app-content app-content--bare">
      <router-view />
    </main>
  </div>
  <div v-else class="app-shell" :class="{ 'ai-open': aiVisible }">
    <AppSidebar />
    <div class="main-wrap">
      <AppTopbar @open-ai="openAi" @open-search="openSearch" />
      <main class="app-content" :class="{ 'assistant-page': route.name === 'assistant' }">
        <router-view />
      </main>
    </div>
    <AiAssistant v-model="aiVisible" />
    <SearchDialog v-model="searchVisible" />
  </div>
</template>
