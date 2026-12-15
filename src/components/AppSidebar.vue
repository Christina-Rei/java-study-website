<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const navs = [
  { name: 'home', label: '学习首页', icon: '⌂' },
  { name: 'knowledge', label: '知识学习', icon: '▦' },
  { name: 'practice', label: '题库', icon: '✓' },
  { name: 'assistant', label: '学习助手', icon: '✦' },
  { name: 'records', label: '学习记录', icon: '◷' },
  { name: 'profile', label: '个人中心', icon: '◎' }
]

const active = computed(() => route.name)

function go(name) {
  if (name === 'knowledge') router.push({ name: 'knowledge' })
  else if (name === 'practice') router.push({ name: 'practice' })
  else router.push({ name })
}
</script>

<template>
  <aside class="sidebar">
    <div class="brand" @click="go('home')">
      <span class="brand-mark">&lt;/&gt;</span>
      <span>java智学</span>
    </div>
    <nav class="nav-group">
      <div class="nav-group-label">学习</div>
      <button v-for="n in navs.slice(0, 4)" :key="n.name" class="nav-item" :class="{ active: active === n.name }" @click="go(n.name)">
        <span class="nav-icon">{{ n.icon }}</span><span>{{ n.label }}</span>
      </button>
    </nav>
    <div class="nav-divider"></div>
    <nav class="nav-group">
      <div class="nav-group-label">我的</div>
      <button v-for="n in navs.slice(4)" :key="n.name" class="nav-item" :class="{ active: active === n.name }" @click="go(n.name)">
        <span class="nav-icon">{{ n.icon }}</span><span>{{ n.label }}</span>
      </button>
    </nav>
    <div class="nav-foot">
      <strong>异常体系专题</strong>
      <small>4 大模块 · 16 分组 · 36 知识点</small>
    </div>
  </aside>
</template>

<style scoped>
.sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  width: 220px;
  z-index: 30;
  background: var(--bg-surface);
  border-right: 1px solid var(--border);
  padding: 18px 12px;
  display: flex;
  flex-direction: column;
}
.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  height: 44px;
  color: var(--text-primary);
  font-size: 18px;
  font-weight: 760;
  padding: 0 8px;
  margin-bottom: 22px;
  cursor: pointer;
}
.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  flex: none;
  display: grid;
  place-items: center;
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  background: linear-gradient(135deg, var(--primary), var(--violet));
  box-shadow: 0 7px 18px rgba(91, 140, 255, 0.28);
}
.nav-group { margin-bottom: 14px; }
.nav-group-label {
  font-size: 10px;
  letter-spacing: 0.08em;
  color: var(--text-placeholder);
  text-transform: uppercase;
  padding: 0 10px;
  margin: 6px 0 8px;
}
.nav-item {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 12px;
  color: var(--text-regular);
  text-align: left;
  font-size: 13.5px;
  margin-bottom: 3px;
  background: transparent;
  border: 0;
  cursor: pointer;
  transition: background 0.15s, color 0.15s;
}
.nav-item:hover { background: var(--bg-elevated); color: var(--text-primary); }
.nav-item.active { background: var(--primary-soft); color: var(--primary-strong); font-weight: 700; }
.nav-icon { width: 20px; text-align: center; font-size: 16px; flex: none; }
.nav-divider { height: 1px; background: var(--border); margin: 14px 10px; }
.nav-foot {
  margin-top: auto;
  padding: 12px;
  border: 1px solid var(--border-light);
  border-radius: 10px;
  background: var(--bg-elevated);
}
.nav-foot strong { display: block; font-size: 12px; margin-bottom: 3px; color: var(--text-primary); }
.nav-foot small { font-size: 10.5px; color: var(--text-placeholder); line-height: 1.6; }
</style>
