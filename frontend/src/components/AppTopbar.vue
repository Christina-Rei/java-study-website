<script setup>
import { useRouter } from 'vue-router'
import { store, toggleTheme } from '../store'

const emit = defineEmits(['open-ai', 'open-search'])
const router = useRouter()

function goProfile() {
  router.push({ name: 'profile' })
}
</script>

<template>
  <header class="topbar">
    <button class="search-box" type="button" @click="emit('open-search')">
      <span class="search-symbol">⌕</span>
      <span class="placeholder">搜索知识点、题目或代码…</span>
      <kbd>Ctrl K</kbd>
    </button>
    <div class="top-actions">
      <button v-if="$route.name!=='assistant'" class="ai-toolbar-button"  @click="emit('open-ai')">
        <span class="spark">✦</span><b>AI助手</b>
      </button>
      <button
        class="theme-toggle"
        :title="store.theme === 'dark' ? '切换明亮主题' : '切换黑暗主题'"
        @click="toggleTheme"
      >{{ store.theme === 'dark' ? '☀' : '☾' }}</button>
      <button class="profile-button" @click="goProfile">
        <span class="avatar">{{ (store.user && (store.user.nickname || store.user.username)) ? (store.user.nickname || store.user.username).slice(0, 1) : '访' }}</span>
        <span class="profile-name">{{ store.user ? (store.user.nickname || store.user.username) : '未登录' }}</span>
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
  background: var(--bg-topbar);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 0 8px;
}
.search-box {
  width: 320px;
  height: 42px;
  border: 1px solid var(--border);
  border-radius: 10px;
  background: var(--bg-input);
  color: var(--text-placeholder);
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 12px;
  text-align: left;
  cursor: pointer;
}
.search-box:hover { border-color: var(--border-strong); }
.search-symbol { font-size: 20px; transform: rotate(-15deg); color: var(--text-placeholder); }
.search-box .placeholder { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.search-box kbd {
  margin-left: auto;
  border: 1px solid var(--border);
  border-radius: 6px;
  background: var(--bg-elevated);
  padding: 2px 8px;
  color: var(--text-placeholder);
  font-size: 11px;
}
.top-actions { margin-left: auto; display: flex; align-items: center; gap: 8px; }
.ai-toolbar-button {
  height: 38px;
  border: 1px solid var(--border);
  border-radius: 9px;
  background: var(--bg-elevated);
  color: var(--text-regular);
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 0 11px;
  font-size: 12.5px;
  cursor: pointer;
}
.ai-toolbar-button:hover { border-color: var(--border-strong); color: var(--primary-strong); }
.ai-toolbar-button .spark {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: linear-gradient(135deg, var(--primary), var(--violet));
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 12px;
}
.theme-toggle {
  width: 38px;
  height: 38px;
  border: 1px solid var(--border);
  border-radius: 9px;
  background: var(--bg-elevated);
  color: var(--text-regular);
  font-size: 16px;
  display: grid;
  place-items: center;
  cursor: pointer;
}
.theme-toggle:hover { border-color: var(--border-strong); color: var(--primary-strong); }
.profile-button {
  display: flex;
  align-items: center;
  gap: 9px;
  height: 44px;
  padding: 0 8px;
  border-radius: 10px;
  background: transparent;
  border: 0;
  cursor: pointer;
}
.profile-button:hover { background: var(--bg-elevated); }
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary-strong), var(--violet));
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 14px;
}
.profile-name { font-size: 12.5px; font-weight: 700; color: var(--text-primary); }
</style>
