<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { kb, loadContent, loadRelated } from '../api/kbStore'
import { isLoggedIn } from '../store'
import { recordApi } from '../api'
import CodeBlock from '../components/CodeBlock.vue'
import DifficultyTag from '../components/DifficultyTag.vue'

const route = useRoute()
const router = useRouter()

const currentLeaf = computed(() => kb.leafById[route.query.leaf] || kb.leaves[0] || null)
const currentModule = computed(() => (currentLeaf.value ? kb.moduleById[currentLeaf.value.moduleId] : null))

const c = ref({})
const rels = ref([])
const loadingContent = ref(false)

const qCount = computed(() => (currentLeaf.value ? kb.qCountByLeaf[currentLeaf.value.id] || 0 : 0))
const next = computed(() => {
  if (!currentLeaf.value) return null
  const idx = kb.leaves.indexOf(currentLeaf.value)
  return idx >= 0 ? kb.leaves[idx + 1] : null
})

// 切换叶子时加载讲解内容与关联知识，并上报学习进度
watch(
  () => (currentLeaf.value && currentLeaf.value.id) || null,
  async (id) => {
    rels.value = []
    c.value = {}
    if (!id) return
    loadingContent.value = true
    try {
      c.value = await loadContent(id)
      rels.value = await loadRelated(id)
      if (isLoggedIn()) {
        recordApi.reportProgress({ kpId: id, progress: 60, status: 'learning' }).catch(() => {})
      }
    } catch (e) {
      /* 内容加载失败时展示空态 */
    } finally {
      loadingContent.value = false
    }
  },
  { immediate: true }
)

function selectLeaf(id) {
  router.push({ name: 'knowledge', query: { leaf: id } })
}
function selectModule(id) {
  const m = kb.moduleById[id]
  if (m && m.groups[0] && m.groups[0].leaves[0]) {
    router.push({ name: 'knowledge', query: { leaf: m.groups[0].leaves[0].id } })
  }
}
function goPractice() {
  if (currentLeaf.value) {
    router.push({ name: 'practice', query: { module: currentLeaf.value.moduleId, leaf: currentLeaf.value.id } })
  }
}
</script>

<template>
  <div>
    <div class="page-head">
      <div><h1>知识学习</h1></div>
      <el-button @click="router.push({name:'assistant',query:{leaf:currentLeaf?.id}})">询问助手</el-button>
      <el-button @click="goPractice">进入本节题库 ›</el-button>
    </div>

    <section class="knowledge-layout" v-if="currentLeaf">
      <aside class="knowledge-side">
        <h3 class="side-title">知识目录</h3>
        <div v-for="m in kb.tree" :key="m.id">
          <button class="tree-module" :class="{ open: m.id === currentModule.id }" @click="selectModule(m.id)">
            <span>{{ m.title }}</span><span class="arrow">{{ m.id === currentModule.id ? '⌄' : '›' }}</span>
          </button>
          <template v-if="m.id === currentModule.id">
            <div v-for="g in m.groups" :key="g.id">
              <div class="tree-group">{{ g.title }}</div>
              <button
                v-for="l in g.leaves"
                :key="l.id"
                class="tree-leaf"
                :class="{ active: l.id === currentLeaf.id }"
                @click="selectLeaf(l.id)"
              >
                <span>{{ l.title }}</span>
                <span v-if="kb.qCountByLeaf[l.id]" class="q-dot" title="有题目"></span>
              </button>
            </div>
          </template>
        </div>
      </aside>

      <article class="knowledge-main">
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item>知识学习</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentModule.title }}</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentLeaf.title }}</el-breadcrumb-item>
        </el-breadcrumb>

        <h2>{{ currentLeaf.title }}</h2>
        <p class="knowledge-lead">{{ c.o || '本节介绍该知识点的核心概念、语法规则与实际应用。' }}</p>

        <section class="knowledge-section">
          <h3>核心概念</h3>
          <div class="concept-grid">
            <div class="concept-box"><strong>核心概念</strong><p>{{ c.c }}</p></div>
            <div class="concept-box kb-syntax"><strong>语法规则</strong><p>{{ c.s }}</p></div>
            <div class="concept-box kb-attention"><strong>应用注意</strong><p>{{ c.a }}</p></div>
          </div>
        </section>

        <section class="knowledge-section">
          <h3>代码讲解</h3>
          <CodeBlock :code="c.code || ''" :filename="currentLeaf.title + '.java'" />
          <div v-if="c.out" class="out-box">
            <div class="out-label">▶ 示例执行结果</div>
            <pre>{{ c.out }}</pre>
          </div>
        </section>

        <section class="knowledge-section">
          <h3>常见错误</h3>
          <div class="mistake-list">
            <div v-for="(x, i) in (c.m || [])" :key="i" class="mistake-item">
              <span class="x">✕</span><p>{{ x }}</p>
            </div>
          </div>
        </section>

        <section class="knowledge-section">
          <h3>例题解析</h3>
          <div class="example-merged">
            <div class="example-q"><strong>例题</strong><p>{{ c.q }}</p></div>
            <div class="example-a"><strong>答案</strong><p>{{ c.ans }}</p></div>
            <div class="example-analysis"><strong>解析</strong><p>{{ c.an }}</p></div>
          </div>
        </section>

        <div class="kb-actions">
          <el-button @click="goPractice">练习本节题目 {{ qCount ? `(${qCount}题)` : '' }}</el-button>
          <el-button v-if="next" type="primary" class="btn-primary" @click="selectLeaf(next.id)">下一节：{{ next.title }} ›</el-button>
        </div>
      </article>

      <aside class="knowledge-aside">
        <el-card shadow="never">
          <div class="aside-card">
            <h4>本节知识点</h4>
            <p>难度 <DifficultyTag :difficulty="currentLeaf.difficulty" /> · {{ currentLeaf.moduleTitle }} · {{ currentLeaf.groupTitle }}</p>
          </div>
          <div class="aside-card">
            <h4>关联知识</h4>
            <div class="aside-links">
              <button v-for="id in rels" :key="id" @click="selectLeaf(id)">{{ kb.leafById[id] ? kb.leafById[id].title : id }} ›</button>
            </div>
          </div>
          <div class="aside-card">
            <h4>本节题库</h4>
            <p>{{ qCount ? `本知识点已整理 ${qCount} 道题目。` : '该知识点暂无已整理题目。' }}</p>
            <div class="aside-links"><button @click="goPractice">前往练习 ›</button></div>
          </div>
        </el-card>
      </aside>
    </section>

    <el-empty v-else :description="kb.ready ? '知识数据为空' : '正在加载知识库…'" />
  </div>
</template>

<style scoped>
.knowledge-side {
  background: var(--bg-surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 12px 10px;
  max-height: calc(100vh - 96px);
  overflow: auto;
  position: sticky;
  top: 78px;
}
.knowledge-main {
  background: var(--bg-surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 26px 30px;
}
.knowledge-aside {
  position: sticky;
  top: 78px;
}
.side-title {
  margin: 4px 9px 10px;
  font-size: 12.5px;
  color: var(--text-regular);
}
</style>
