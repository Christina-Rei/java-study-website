<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi } from '../api'
import { store, logout } from '../store'
import { setAuth } from '../api/request'

const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const me = ref(null)
const form = reactive({
  nickname: '',
  email: '',
  direction: '',
  goal: ''
})

onMounted(async () => {
  loading.value = true
  try {
    me.value = await userApi.me()
    form.nickname = me.value.nickname || ''
    form.email = me.value.email || ''
    form.direction = me.value.direction || ''
    form.goal = me.value.goal || ''
  } catch (e) {
    /* 错误已提示 */
  } finally {
    loading.value = false
  }
})

async function save() {
  saving.value = true
  try {
    await userApi.updateProfile({
      nickname: form.nickname.trim() || undefined,
      email: form.email.trim() || undefined,
      direction: form.direction.trim() || undefined,
      goal: form.goal.trim() || undefined
    })
    // 刷新本地用户信息
    me.value = await userApi.me()
    store.user = {
      id: me.value.id,
      username: me.value.username,
      nickname: me.value.nickname,
      email: me.value.email,
      avatar: me.value.avatar,
      direction: me.value.direction,
      goal: me.value.goal
    }
    setAuth({ token: store.token, user: store.user })
    ElMessage.success('个人资料已保存')
  } catch (e) {
    /* 错误已提示 */
  } finally {
    saving.value = false
  }
}

async function doLogout() {
  await logout()
  ElMessage.success('已退出登录')
  router.push({ name: 'home' })
}
</script>

<template>
  <div v-loading="loading">
    <div class="page-head">
      <div><h1>个人中心</h1></div>
      <el-button type="danger" plain @click="doLogout">退出登录</el-button>
    </div>

    <section class="profile-layout" v-if="me">
      <el-card shadow="never">
        <div style="text-align: center; padding: 26px 20px">
          <div class="large-avatar">{{ (me.nickname || me.username || '用').slice(0, 1) }}</div>
          <h2 style="margin: 0 0 5px; font-size: 17px; color: var(--text-primary)">{{ me.nickname || me.username }}</h2>
          <p style="margin: 0; color: var(--text-placeholder); font-size: 11.5px">{{ me.email || '未填写邮箱' }}</p>
          <p style="margin: 8px 0 0; color: var(--text-placeholder); font-size: 11.5px">{{ me.direction || '未设置学习方向' }}</p>
          <div class="stat-line">
            <div><strong>{{ me.learnedKpCount }}</strong><small>已学知识点</small></div>
            <div><strong>{{ me.doneQuestionCount }}</strong><small>练习题目</small></div>
            <div><strong>{{ Math.round((me.correctRate || 0) * 100) }}%</strong><small>平均正确率</small></div>
          </div>
        </div>
      </el-card>

      <el-card shadow="never">
        <div class="section-head"><h3>基本资料</h3></div>
        <el-form label-position="top">
          <el-row :gutter="14">
            <el-col :span="12">
              <el-form-item label="昵称">
                <el-input v-model="form.nickname" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱">
                <el-input v-model="form.email" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="学习方向">
                <el-input v-model="form.direction" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="学习目标">
                <el-input v-model="form.goal" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <div class="profile-actions">
          <el-button @click="router.push({ name: 'home' })">取消</el-button>
          <el-button type="primary" :loading="saving" @click="save">保存修改</el-button>
        </div>
      </el-card>
    </section>

    <el-empty v-else description="加载中…" />
  </div>
</template>

<style scoped>
.profile-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
</style>
