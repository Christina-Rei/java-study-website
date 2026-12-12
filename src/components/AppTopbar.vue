<script setup>
import { useRouter } from 'vue-router'

const emit = defineEmits(['open-ai', 'open-search'])
const router = useRouter()
</script>

<template>
  <header class="topbar">
    <button class="search-box" type="button" @click="emit('open-search')">
      <span class="search-symbol">⌕</span>
      <span class="placeholder">搜索知识点、题目或代码…</span>
      <kbd>Ctrl K</kbd>
    </button>
    <div class="top-actions">
      <button class="ai-toolbar-button" @click="emit('open-ai')">
        <span class="spark">✦</span><b>AI助手</b>
      </button>
      <button class="profile-button" @click="router.push({ name: 'profile' })">
        <span class="avatar">李</span>
        <span class="profile-name">李明<small>初级学习者</small></span>
        <span class="chevron">⌄</span>
      </button>
    </div>
  </header>
</template>

<style scoped>
.topbar {
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(14, 20, 32, 0.9);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid #262f42;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 0 8px;
}
.search-box {
  width: 320px;
  height: 42px;
  border: 1px solid #262f42;
  border-radius: 10px;
  background: #111826;
  color: #66748c;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 12px;
  text-align: left;
  cursor: pointer;
}
.search-box:hover { border-color: #34405c; }
.search-symbol { font-size: 20px; transform: rotate(-15deg); color: #66748c; }
.search-box .placeholder { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.search-box kbd {
  margin-left: auto;
  border: 1px solid #262f42;
  border-radius: 6px;
  background: #1a2233;
  padding: 2px 8px;
  color: #66748c;
  font-size: 11px;
}
.top-actions { margin-left: auto; display: flex; align-items: center; gap: 8px; }
.ai-toolbar-button {
  height: 38px;
  border: 1px solid #262f42;
  border-radius: 9px;
  background: #1a2233;
  color: #a9b5c9;
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 0 11px;
  font-size: 12.5px;
  cursor: pointer;
}
.ai-toolbar-button:hover { border-color: #3b4a6b; color: #7aa4ff; }
.ai-toolbar-button .spark {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: linear-gradient(135deg, #5b8cff, #8b7ff0);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 12px;
}
.profile-button {
  display: flex;
  align-items: center;
  gap: 9px;
  height: 44px;
  padding: 0 6px 0 8px;
  border-radius: 10px;
  background: transparent;
  border: 0;
  cursor: pointer;
}
.profile-button:hover { background: #1a2233; }
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #7aa4ff, #8b7ff0);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 14px;
}
.profile-name { text-align: left; font-size: 12.5px; font-weight: 700; line-height: 1.2; color: #e8eefb; }
.profile-name small { display: block; font-size: 10px; color: #66748c; font-weight: 400; margin-top: 3px; }
.chevron { color: #66748c; }
</style>
