<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../store'

const route = useRoute()
const router = useRouter()

const mode = ref('login') // login | register
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: ''
})

async function submit() {
  if (!form.username.trim() || !form.password.trim()) {
    return ElMessage.warning('请填写用户名和密码')
  }
  loading.value = true
  try {
    if (mode.value === 'login') {
      await login(form.username.trim(), form.password)
    } else {
      await register({
        username: form.username.trim(),
        password: form.password,
        nickname: form.nickname.trim() || undefined,
        email: form.email.trim() || undefined
      })
    }
    ElMessage.success(mode.value === 'login' ? '登录成功' : '注册成功')
    const redirect = route.query.redirect
    router.push(redirect || { name: 'home' })
  } catch (e) {
    // 错误信息已由请求拦截器统一提示
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-brand">
        <span class="brand-mark">&lt;/&gt;</span>
        <h1>java智学</h1>
        <p>Java 异常处理智能学习平台</p>
      </div>

      <el-tabs v-model="mode" stretch class="login-tabs">
        <el-tab-pane label="登录" name="login" />
        <el-tab-pane label="注册" name="register" />
      </el-tabs>

      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" @keyup.enter="submit" />
        </el-form-item>
        <template v-if="mode === 'register'">
          <el-form-item label="昵称（选填）">
            <el-input v-model="form.nickname" placeholder="给自己起个昵称" />
          </el-form-item>
          <el-form-item label="邮箱（选填）">
            <el-input v-model="form.email" placeholder="you@example.com" />
          </el-form-item>
        </template>
        <el-button type="primary" class="login-btn" :loading="loading" @click="submit">
          {{ mode === 'login' ? '登 录' : '注 册' }}
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: calc(100vh - 64px);
  display: grid;
  place-items: center;
  padding: 24px;
}
.login-card {
  width: 380px;
  max-width: 100%;
  background: var(--bg-surface);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 30px 28px 24px;
}
.login-brand { text-align: center; margin-bottom: 16px; }
.login-brand .brand-mark {
  display: inline-grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 12px;
  color: #fff;
  font-weight: 700;
  background: linear-gradient(135deg, var(--primary), var(--violet));
  margin-bottom: 12px;
}
.login-brand h1 { margin: 0 0 4px; font-size: 20px; color: var(--text-primary); }
.login-brand p { margin: 0; color: var(--text-placeholder); font-size: 12px; }
.login-tabs { margin-bottom: 6px; }
.login-btn { width: 100%; margin-top: 8px; }
</style>
