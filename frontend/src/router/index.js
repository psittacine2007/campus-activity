import { createRouter, createWebHistory } from 'vue-router'
import { useAuth } from '../stores/auth.js'
import ActivityListView from '../views/ActivityListView.vue'
import ActivityDetailView from '../views/ActivityDetailView.vue'
import MyActivitiesView from '../views/MyActivitiesView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import ProfileView from '../views/ProfileView.vue'
import AdminActivityView from '../views/AdminActivityView.vue'
import NotificationsView from '../views/NotificationsView.vue'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: '/', redirect: '/activities' },
    { path: '/activities', name: 'activities', component: ActivityListView, meta: { title: '发现活动' } },
    { path: '/activities/:id', name: 'activity-detail', component: ActivityDetailView, meta: { title: '活动详情' } },
    { path: '/my-activities', name: 'my-activities', component: MyActivitiesView, meta: { title: '我的活动', requiresAuth: true } },
    { path: '/notifications', name: 'notifications', component: NotificationsView, meta: { title: '消息通知', requiresAuth: true } },
    { path: '/profile', name: 'profile', component: ProfileView, meta: { title: '个人中心', requiresAuth: true } },
    { path: '/admin', name: 'admin', component: AdminActivityView, meta: { title: '活动管理', requiresAuth: true, requiresAdmin: true } },
    { path: '/login', name: 'login', component: LoginView, meta: { title: '登录' } },
    { path: '/register', name: 'register', component: RegisterView, meta: { title: '注册' } },
    { path: '/:pathMatch(.*)*', redirect: '/activities' }
  ]
})

router.beforeEach((to) => {
  const { auth } = useAuth()
  if (to.meta.requiresAuth && !auth.token) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && auth.user?.role !== 'admin') {
    return { name: 'activities' }
  }
  if (auth.token && (to.name === 'login' || to.name === 'register')) {
    return { name: 'activities' }
  }
  return true
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '校园活动'}｜校园活动平台`
})

export default router
