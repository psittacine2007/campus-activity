<script setup>
import { CalendarDays, LogIn, LogOut, UserRound } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import { useAuth } from '../stores/auth.js'

const { auth, logout } = useAuth()
const router = useRouter()

function handleLogout() {
  if (!window.confirm('确定要退出登录吗？')) return
  logout()
  router.push('/activities')
}
</script>

<template>
  <header class="site-header">
    <div class="container navbar">
      <RouterLink to="/activities" class="brand" aria-label="校园活动平台首页">
        <CalendarDays :size="26" aria-hidden="true" />
        <span>校园活动</span>
      </RouterLink>

      <nav class="nav-links" aria-label="主导航">
        <RouterLink to="/activities" class="nav-link">发现活动</RouterLink>
        <RouterLink to="/my-activities" class="nav-link">我的活动</RouterLink>
        <RouterLink
          v-if="auth.token && auth.user?.role === 'admin'"
          to="/admin"
          class="nav-link"
        >
          活动管理
        </RouterLink>
        <RouterLink to="/profile" class="nav-link">个人中心</RouterLink>
      </nav>

      <div class="auth-area">
        <template v-if="auth.token && auth.user">
          <RouterLink
            to="/profile"
            class="user-chip"
            :title="`${auth.user.username}｜${auth.user.college || '未填写学院'}`"
          >
            <UserRound :size="17" aria-hidden="true" />
            {{ auth.user.nickname }}
          </RouterLink>
          <button type="button" class="text-button" @click="handleLogout">
            <LogOut :size="17" aria-hidden="true" />
            退出
          </button>
        </template>
        <RouterLink v-else to="/login" class="text-button login-link">
          <LogIn :size="17" aria-hidden="true" />
          登录
        </RouterLink>
      </div>
    </div>
  </header>
</template>
