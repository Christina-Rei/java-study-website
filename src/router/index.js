import { createRouter, createWebHashHistory } from 'vue-router'
import { isLoggedIn } from '../store'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/HomeView.vue') },
  { path: '/knowledge', name: 'knowledge', component: () => import('../views/KnowledgeView.vue') },
  { path: '/practice', name: 'practice', component: () => import('../views/PracticeView.vue') },
  { path: '/question/:qid', name: 'question', component: () => import('../views/QuestionDetailView.vue'), props: true },
  { path: '/assistant', name: 'assistant', component: () => import('../views/AssistantView.vue'), meta: { requiresAuth: true } },
  { path: '/records', name: 'records', component: () => import('../views/RecordsView.vue'), meta: { requiresAuth: true } },
  { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { requiresAuth: true } },
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

// 登录守卫：需登录的页面未登录时跳转登录页
router.beforeEach((to) => {
  if (to.meta && to.meta.requiresAuth && !isLoggedIn()) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
