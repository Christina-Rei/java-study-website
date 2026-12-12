<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  knowledgeTree, leafById, moduleById, knowledgeContent, qCountByLeaf,
  relatedLeaves, leaves
} from '../data'
import CodeBlock from '../components/CodeBlock.vue'
import DifficultyTag from '../components/DifficultyTag.vue'

const route = useRoute()
const router = useRouter()

const currentLeaf = computed(() => leafById[route.query.leaf] || knowledgeTree[0].groups[0].leaves[0])
const currentModule = computed(() => moduleById[currentLeaf.value.moduleId])
const c = computed(() => knowledgeContent[currentLeaf.value.id] || {})
const rels = computed(() => relatedLeaves(currentLeaf.value.id))
const qCount = computed(() => qCountByLeaf[currentLeaf.value.id] || 0)
const next = computed(() => {
  const idx = leaves.indexOf(currentLeaf.value)
  return idx >= 0 ? leaves[idx + 1] : null
})

function selectLeaf(id) {
  router.push({ name: 'knowledge', query: { leaf: id } })
}
function selectModule(id) {
  const m = moduleById[id]
  router.push({ name: 'knowledge', query: { leaf: m.groups[0].leaves[0].id } })
}
function goPractice() {
  router.push({ name: 'practice', query: { module: currentLeaf.value.moduleId, leaf: currentLeaf.value.id } })
}
</script>

<template>
  <div>
    <div class="page-head">
      <div><h1>知识学习</h1><p class="sub">按知识分类系统学习 Java 异常处理</p></div>
      <el-button @click="goPractice">进入本节题库 ›</el-button>
    </div>

    <section class="knowledge-layout">
      <aside class="knowledge-side">
        <h3 class="side-title">知识目录</h3>
        <div v-for="m in knowledgeTree" :key="m.id">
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
                <span v-if="qCountByLeaf[l.id]" class="q-dot" title="有题目"></span>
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
              <button v-for="id in rels" :key="id" @click="selectLeaf(id)">{{ leafById[id].title }} ›</button>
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
  </div>
</template>

<style scoped>
.knowledge-side {
  background: #151c2b;
  border: 1px solid #262f42;
  border-radius: 12px;
  padding: 12px 10px;
  max-height: calc(100vh - 96px);
  overflow: auto;
  position: sticky;
  top: 78px;
}
.knowledge-main {
  background: #151c2b;
  border: 1px solid #262f42;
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
  color: #a9b5c9;
}
</style>
