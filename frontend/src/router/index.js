import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import LoginView from '../views/LoginView.vue'

// 游客可直接访问的路径（刷题、题库）
const PUBLIC_PATHS = ['/login', '/quiz', '/questions']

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

// 路由守卫：刷题/题库游客可访问；签到/复习等需要登录
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const needAuth = !PUBLIC_PATHS.includes(to.path)
  if (needAuth && !token) {
    ElMessage.warning('请先登录')
    return '/login'
  }
  if (to.path === '/login' && token) {
    return '/'
  }
  return true
})

export default router
