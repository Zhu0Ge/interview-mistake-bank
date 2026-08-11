import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: () => import('../views/HomeView.vue'),
      redirect: '/quiz',
      children: [
        { path: 'quiz', component: () => import('../views/QuizView.vue'), meta: { title: '刷题' } },
        { path: 'questions', component: () => import('../views/QuestionListView.vue'), meta: { title: '题库' } },
        { path: 'review', component: () => import('../views/ReviewView.vue'), meta: { title: '今日复习' } },
        { path: 'signin', component: () => import('../views/SigninView.vue'), meta: { title: '签到' } }
      ]
    }
  ]
})

// 路由守卫：未登录跳转到登录页
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
  if (to.path === '/login' && token) {
    return '/'
  }
  return true
})

export default router
