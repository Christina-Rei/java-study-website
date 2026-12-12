<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const form = reactive({
  name: '李明',
  email: 'liming@example.com',
  direction: 'Java 基础与异常处理',
  goal: '掌握 Java 异常体系'
})

function save() {
  ElMessage.success('个人资料已保存')
}
</script>

<template>
  <div>
    <div class="page-head">
      <div><h1>个人中心</h1><p class="sub">管理个人资料与账户设置</p></div>
    </div>

    <section class="profile-layout">
      <el-card shadow="never">
        <div style="text-align: center; padding: 26px 20px">
          <div class="large-avatar">李</div>
          <h2 style="margin: 0 0 5px; font-size: 17px; color: #e8eefb">李明</h2>
          <p style="margin: 0; color: #66748c; font-size: 11.5px">liming@example.com</p>
          <p style="margin: 8px 0 0; color: #66748c; font-size: 11.5px">初级学习者 · 加入 32 天</p>
          <div class="stat-line">
            <div><strong>3</strong><small>已学分类</small></div>
            <div><strong>8</strong><small>练习题目</small></div>
            <div><strong>83%</strong><small>平均正确率</small></div>
          </div>
        </div>
      </el-card>

      <el-card shadow="never">
        <div class="section-head"><h3>基本资料</h3></div>
        <el-form label-position="top">
          <el-row :gutter="14">
            <el-col :span="12">
              <el-form-item label="昵称">
                <el-input v-model="form.name" />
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
          <el-button @click="$router.push({ name: 'home' })">取消</el-button>
          <el-button type="primary" @click="save">保存修改</el-button>
        </div>
      </el-card>
    </section>
  </div>
</template>

<style scoped>
.profile-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
</style>
