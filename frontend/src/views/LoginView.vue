<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { AlertCircle, CheckCircle2, Eye, EyeOff, Lock, LogIn, User } from 'lucide-vue-next'
import { loginRequest } from '../api/auth.js'
import { getActivities } from '../api/activity.js'
import { useAuth } from '../stores/auth.js'

const route = useRoute()
const router = useRouter()
const { login } = useAuth()

const username = ref(typeof route.query.username === 'string' ? route.query.username : '')
const password = ref('')
const showPassword = ref(false)
const submitting = ref(false)
const errorMessage = ref('')
const activityCount = ref(null)

// 输入时清除上一次的错误提示
watch([username, password], () => {
  errorMessage.value = ''
})

const justRegistered = computed(() => route.query.registered === '1')

onMounted(async () => {
  try {
    const activities = await getActivities()
    activityCount.value = activities.length
  } catch {
    // 统计接口失败时保留默认展示，不影响登录。
  }
})

function fillDemoAccount(kind = 'user') {
  username.value = kind === 'admin' ? 'admin' : 'tom'
  password.value = '123456'
  errorMessage.value = ''
}

async function handleLogin() {
  errorMessage.value = ''
  if (!username.value.trim()) {
    errorMessage.value = '请输入用户名'
    return
  }
  if (!password.value) {
    errorMessage.value = '请输入密码'
    return
  }

  submitting.value = true
  try {
    const data = await loginRequest({ username: username.value.trim(), password: password.value })
    login(data)
    const fallback = data.user?.role === 'admin' ? '/admin' : '/my-activities'
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : fallback
    const safeRedirect = redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : fallback
    await router.push(safeRedirect)
  } catch (error) {
    errorMessage.value = error.userMessage || '登录失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="container auth-container">
    <section class="auth-shell">
      <!-- 左侧品牌区 -->
      <aside class="auth-brand">
        <p class="brand-kicker">CAMPUS ACTIVITY</p>
        <h1 class="brand-title">发现<br />校园里<br /><span class="brand-title-mark">值得去的事</span></h1>
        <p class="brand-desc">浏览活动、在线报名、管理你的个人计划</p>

        <ul class="brand-stats">
          <li><strong>{{ activityCount ?? 20 }}</strong><span>场活动</span></li>
          <li><strong>4</strong><span>种类别</span></li>
          <li><strong>3</strong><span>种状态</span></li>
        </ul>

        <div class="brand-deco" aria-hidden="true">
          <span class="block block-a"></span>
          <span class="block block-b"></span>
          <span class="block block-c"></span>
        </div>
      </aside>

      <!-- 右侧表单区 -->
      <div class="auth-panel">
        <p class="section-kicker">WELCOME BACK</p>
        <h2 class="panel-title">登录账号</h2>

        <p v-if="justRegistered" class="success-message" role="status">
          <CheckCircle2 :size="16" aria-hidden="true" />注册成功，请使用新账号登录
        </p>

        <form class="login-form" novalidate @submit.prevent="handleLogin">
          <div class="login-field">
            <label for="login-username">用户名</label>
            <div class="input-shell">
              <User :size="18" class="input-icon" aria-hidden="true" />
              <input
                id="login-username"
                v-model="username"
                type="text"
                name="username"
                autocomplete="username"
                placeholder="请输入用户名"
                :disabled="submitting"
              />
            </div>
          </div>

          <div class="login-field">
            <label for="login-password">密码</label>
            <div class="input-shell">
              <Lock :size="18" class="input-icon" aria-hidden="true" />
              <input
                id="login-password"
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                name="password"
                autocomplete="current-password"
                placeholder="请输入密码"
                :disabled="submitting"
              />
              <button
                type="button"
                class="eye-button"
                :title="showPassword ? '隐藏密码' : '显示密码'"
                @click="showPassword = !showPassword"
              >
                <EyeOff v-if="showPassword" :size="18" aria-hidden="true" />
                <Eye v-else :size="18" aria-hidden="true" />
              </button>
            </div>
          </div>

          <div class="demo-account-list">
            <button
              type="button"
              class="demo-chip"
              :disabled="submitting"
              @click="fillDemoAccount('user')"
            >
              普通用户：tom / 123456（点击填入）
            </button>
            <button
              type="button"
              class="demo-chip"
              :disabled="submitting"
              @click="fillDemoAccount('admin')"
            >
              管理员：admin / 123456（点击填入）
            </button>
          </div>

          <p v-if="errorMessage" class="error-message error-with-icon" role="alert">
            <AlertCircle :size="16" aria-hidden="true" />{{ errorMessage }}
          </p>

          <button type="submit" class="button button-primary login-submit" :disabled="submitting">
            <span v-if="submitting" class="spinner" aria-hidden="true"></span>
            <LogIn v-else :size="19" aria-hidden="true" />
            {{ submitting ? '正在登录…' : '登 录' }}
          </button>
        </form>

        <div class="panel-links">
          <RouterLink to="/register">还没有账号？立即注册</RouterLink>
          <RouterLink to="/activities">先逛一逛，暂不登录 →</RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.auth-container {
  max-width: 1040px;
}

.auth-shell {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  margin-block: 56px 80px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
  background: var(--color-surface);
}

/* 左侧品牌区 */
.auth-brand {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  padding: 48px 40px 56px;
  background:
    radial-gradient(85% 70% at 86% 8%, color-mix(in oklab, var(--primitive-cyan) 30%, transparent) 0%, transparent 60%),
    radial-gradient(80% 80% at 8% 100%, color-mix(in oklab, var(--primitive-coral) 22%, transparent) 0%, transparent 62%),
    radial-gradient(70% 60% at 100% 96%, color-mix(in oklab, var(--color-accent) 18%, transparent) 0%, transparent 60%),
    linear-gradient(150deg, color-mix(in oklab, var(--color-brand) 92%, white) 0%, color-mix(in oklab, var(--color-brand) 88%, var(--primitive-blue)) 55%, color-mix(in oklab, var(--color-brand) 82%, var(--primitive-cyan)) 100%);
  color: #fff;
}

.auth-brand::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background-image: radial-gradient(rgba(255, 255, 255, 0.18) 1px, transparent 1.4px);
  background-size: 22px 22px;
  -webkit-mask-image: linear-gradient(150deg, rgba(0, 0, 0, 0.9), transparent 68%);
  mask-image: linear-gradient(150deg, rgba(0, 0, 0, 0.9), transparent 68%);
  pointer-events: none;
}

.brand-kicker {
  margin-bottom: 20px;
  color: var(--color-accent);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.22em;
}

.brand-title {
  margin: 0 0 18px;
  color: #fff;
  font-size: clamp(30px, 3.4vw, 44px);
  line-height: 1.12;
  letter-spacing: -0.04em;
}

.brand-title-mark {
  border-bottom: 4px solid var(--color-accent);
  padding-bottom: 2px;
}

.brand-desc {
  max-width: 22em;
  margin: 0 0 32px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 15px;
}

.brand-stats {
  display: flex;
  gap: 28px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.brand-stats li {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding-top: 10px;
  border-top: 2px solid color-mix(in oklab, var(--color-accent) 60%, transparent);
}

.brand-stats strong {
  color: #fff;
  font-size: 28px;
  line-height: 1;
}

.brand-stats span {
  color: rgba(255, 255, 255, 0.66);
  font-size: 13px;
}

/* 几何装饰 */
.brand-deco {
  position: absolute;
  right: -40px;
  bottom: -40px;
  width: 220px;
  height: 220px;
  opacity: 0.5;
  pointer-events: none;
}

.block {
  position: absolute;
  display: block;
}

.block-a {
  right: 0;
  bottom: 0;
  width: 120px;
  height: 120px;
  background: var(--color-accent);
}

.block-b {
  right: 96px;
  bottom: 96px;
  width: 56px;
  height: 56px;
  background: var(--color-info);
}

.block-c {
  right: 40px;
  bottom: 132px;
  width: 34px;
  height: 34px;
  border: 6px solid var(--color-accent);
  border-radius: 50%;
}

/* 右侧表单 */
.auth-panel {
  padding: 48px 44px 40px;
}

.panel-title {
  margin: 0 0 26px;
  font-size: 26px;
}

.input-shell {
  display: flex;
  align-items: center;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: #fff;
  transition: box-shadow 160ms ease-out, border-color 160ms ease-out;
}

.input-shell:focus-within {
  border-color: var(--color-brand);
  box-shadow: 0 0 0 3px color-mix(in oklab, var(--color-brand) 16%, transparent);
}

.input-shell input:focus-visible,
.input-shell textarea:focus-visible {
  outline: none;
}

.eye-button:focus-visible {
  outline: 2px solid var(--color-brand);
  outline-offset: -4px;
}

.input-icon {
  flex: 0 0 auto;
  margin-left: 12px;
  color: var(--color-text-muted);
  transition: color 160ms ease-out;
}

.input-shell:focus-within .input-icon {
  color: var(--color-brand);
}

.input-shell input {
  flex: 1 1 auto;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  padding: 12px 12px 12px 10px;
  font-size: 15px;
}

.eye-button {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 12px;
  border: none;
  background: none;
  color: var(--color-text-muted);
}

.eye-button:hover {
  color: var(--color-brand);
}

/* 测试账号 */
.demo-chip {
  width: 100%;
  margin: 4px 0 6px;
  padding: 10px 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: color-mix(in oklab, var(--color-accent) 10%, white);
  color: var(--color-text-muted);
  font-size: 13px;
  font-weight: 600;
  text-align: left;
  transition: border-color 160ms ease-out, background-color 160ms ease-out;
}

.demo-account-list {
  display: grid;
  gap: 8px;
  margin: 4px 0 6px;
}

.demo-account-list .demo-chip {
  margin: 0;
}

.demo-chip-dot {
  flex: 0 0 auto;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-accent-strong);
}

.demo-chip-text strong {
  color: var(--color-brand);
}

.demo-chip-action {
  margin-left: auto;
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.demo-chip:hover:not(:disabled) {
  border-color: var(--color-brand);
  background: color-mix(in oklab, var(--color-accent) 18%, white);
}

/* 错误提示 */
.error-with-icon {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--color-error);
  font-weight: 700;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 16px;
  color: var(--color-brand);
  font-size: 14px;
  font-weight: 700;
}

/* 主按钮：硬阴影 */
.login-submit {
  width: 100%;
  margin-top: 6px;
  box-shadow: 4px 4px 0 var(--color-brand);
  transition: transform 120ms ease-out, box-shadow 120ms ease-out;
}

.login-submit:hover:not(:disabled) {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 var(--color-brand);
}

.login-submit:active:not(:disabled) {
  transform: translate(2px, 2px);
  box-shadow: 2px 2px 0 var(--color-brand);
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid currentColor;
  border-right-color: transparent;
  border-radius: 50%;
  animation: spin 700ms linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.panel-links {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 22px;
  font-size: 14px;
  font-weight: 700;
}

.panel-links a:hover {
  text-decoration: underline;
}

@media (max-width: 860px) {
  .auth-shell {
    grid-template-columns: 1fr;
    margin-block: 32px 56px;
  }

  .auth-brand {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  padding: 48px 40px 56px;
  background:
    radial-gradient(85% 70% at 86% 8%, color-mix(in oklab, var(--primitive-cyan) 30%, transparent) 0%, transparent 60%),
    radial-gradient(80% 80% at 8% 100%, color-mix(in oklab, var(--primitive-coral) 22%, transparent) 0%, transparent 62%),
    radial-gradient(70% 60% at 100% 96%, color-mix(in oklab, var(--color-accent) 18%, transparent) 0%, transparent 60%),
    linear-gradient(150deg, color-mix(in oklab, var(--color-brand) 92%, white) 0%, color-mix(in oklab, var(--color-brand) 88%, var(--primitive-blue)) 55%, color-mix(in oklab, var(--color-brand) 82%, var(--primitive-cyan)) 100%);
  color: #fff;
}

.auth-brand::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background-image: radial-gradient(rgba(255, 255, 255, 0.18) 1px, transparent 1.4px);
  background-size: 22px 22px;
  -webkit-mask-image: linear-gradient(150deg, rgba(0, 0, 0, 0.9), transparent 68%);
  mask-image: linear-gradient(150deg, rgba(0, 0, 0, 0.9), transparent 68%);
  pointer-events: none;
}

  .auth-panel {
    padding: 32px 28px;
  }

  .brand-deco {
  position: absolute;
  right: -40px;
  bottom: -40px;
  width: 220px;
  height: 220px;
  opacity: 0.5;
  pointer-events: none;
}
}
/* 隐藏 Edge/IE 自带的密码显示按钮，避免与页面眼睛图标重复 */
.input-shell input::-ms-reveal,
.input-shell input::-ms-clear {
  display: none;
}
</style>
