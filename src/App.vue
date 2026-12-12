<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import AppSidebar from './components/AppSidebar.vue'
import AppTopbar from './components/AppTopbar.vue'
import AiAssistant from './components/AiAssistant.vue'
import SearchDialog from './components/SearchDialog.vue'
import { store } from './store'
import { leafById, moduleById, groupById } from './data'

const aiVisible = ref(false)
const searchVisible = ref(false)
const route = useRoute()

function openAi() {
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
    let title = 'Java 异常学习'
    let leafId = null
    let questionId = null
    if (name === 'knowledge') {
      const l = leafById[route.query.leaf]
      title = l ? '知识学习 · ' + l.title : '知识学习'
      leafId = route.query.leaf || null
    } else if (name === 'practice') {
      if (route.query.leaf && leafById[route.query.leaf]) title = '题库 · ' + leafById[route.query.leaf].title
      else if (route.query.group && groupById[route.query.group]) title = '题库 · ' + groupById[route.query.group].title
      else if (route.query.module && moduleById[route.query.module]) title = '题库 · ' + moduleById[route.query.module].title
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
  <div class="app-shell" :class="{ 'ai-open': aiVisible }">
    <AppSidebar />
    <div class="main-wrap">
      <AppTopbar @open-ai="openAi" @open-search="openSearch" />
      <main class="app-content">
        <router-view />
      </main>
    </div>
    <AiAssistant v-model="aiVisible" />
    <SearchDialog v-model="searchVisible" />
  </div>
</template>
