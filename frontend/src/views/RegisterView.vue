<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { AlertCircle, Eye, EyeOff, Lock, Mail, School, Smartphone, User, UserPlus } from 'lucide-vue-next'
import { registerRequest } from '../api/auth.js'

const router = useRouter()

const form = ref({
  username: '',
  nickname: '',
  college: '',
  email: '',
  phone: '',
  password: ''
})
const showPassword = ref(false)
const submitting = ref(false)
const errorMessage = ref('')

function validate() {
  if (!form.value.username.trim()) return '请输入用户名'
  if (form.value.username.trim().length < 3 || form.value.username.trim().length > 20) {
    return '用户名长度需在 3-20 位之间'
  }
  if (!form.value.password) return '请输入密码'
  if (form.value.password.length < 6 || form.value.password.length > 20) {
    return '密码长度需在 6-20 位之间'
  }
  if (form.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)) return '邮箱格式不正确'
  if (form.value.phone && !/^1[3-9]\d{9}$/.test(form.value.phone)) return '手机号格式不正确'
  return ''
}

async function handleRegister() {
  errorMessage.value = ''
  const message = validate()
  if (message) {
    errorMessage.value = message
    return
  }

  submitting.value = true
  try {
    await registerRequest({
      username: form.value.username.trim(),
      password: form.value.password,
      nickname: form.value.nickname.trim() || null,
      college: form.value.college.trim() || null,
      email: form.value.email.trim() || null,
      phone: form.value.phone.trim() || null
    })
    await router.push({ name: 'login', query: { registered: '1', username: form.value.username.trim() } })
  } catch (error) {
    errorMessage.value = error.userMessage || '注册失败，请稍后重试'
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
        <p class="brand-kicker">JOIN THE CAMPUS</p>
        <h1 class="brand-title">创建账号<br />开始你的<br /><span class="brand-title-mark">校园计划</span></h1>
        <p class="brand-desc">注册后可以报名活动、查看「我的活动」、维护个人资料</p>

        <ul class="brand-list">
          <li>报名与取消报名</li>
          <li>保存你的活动计划</li>
          <li>随时修改个人资料</li>
        </ul>

        <div class="brand-deco" aria-hidden="true">
          <span class="block block-a"></span>
          <span class="block block-b"></span>
          <span class="block block-c"></span>
        </div>
      </aside>

      <!-- 右侧表单区 -->
      <div class="auth-panel">
        <p class="section-kicker">CREATE ACCOUNT</p>
        <h2 class="panel-title">填写注册信息</h2>

        <form class="login-form" novalidate @submit.prevent="handleRegister">
          <div class="register-grid">
            <div class="login-field full">
              <label for="reg-username">用户名 <span class="required">*</span></label>
              <div class="input-shell">
                <User :size="18" class="input-icon" aria-hidden="true" />
                <input
                  id="reg-username"
                  v-model="form.username"
                  type="text"
                  autocomplete="username"
                  placeholder="3-20 位字符，登录时使用"
                  :disabled="submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="reg-nickname">昵称</label>
              <div class="input-shell">
                <User :size="18" class="input-icon" aria-hidden="true" />
                <input
                  id="reg-nickname"
                  v-model="form.nickname"
                  type="text"
                  placeholder="选填，默认同用户名"
                  :disabled="submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="reg-college">学院</label>
              <div class="input-shell">
                <School :size="18" class="input-icon" aria-hidden="true" />
                <input
                  id="reg-college"
                  v-model="form.college"
                  type="text"
                  placeholder="选填，如 软件工程"
                  :disabled="submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="reg-email">邮箱</label>
              <div class="input-shell">
                <Mail :size="18" class="input-icon" aria-hidden="true" />
                <input
                  id="reg-email"
                  v-model="form.email"
                  type="email"
                  autocomplete="email"
                  placeholder="选填"
                  :disabled="submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="reg-phone">手机号</label>
              <div class="input-shell">
                <Smartphone :size="18" class="input-icon" aria-hidden="true" />
                <input
                  id="reg-phone"
                  v-model="form.phone"
                  type="tel"
                  autocomplete="tel"
                  placeholder="选填，11 位"
                  :disabled="submitting"
                />
              </div>
            </div>

            <div class="login-field full">
              <label for="reg-password">密码 <span class="required">*</span></label>
              <div class="input-shell">
                <Lock :size="18" class="input-icon" aria-hidden="true" />
                <input
                  id="reg-password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  autocomplete="new-password"
                  placeholder="6-20 位，建议字母 + 数字"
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
          </div>

          <p v-if="errorMessage" class="error-message error-with-icon" role="alert">
            <AlertCircle :size="16" aria-hidden="true" />{{ errorMessage }}
          </p>

          <button type="submit" class="button button-primary register-submit" :disabled="submitting">
            <span v-if="submitting" class="spinner" aria-hidden="true"></span>
            <UserPlus v-else :size="19" aria-hidden="true" />
            {{ submitting ? '正在注册…' : '创建账号' }}
          </button>
        </form>

        <div class="panel-links">
          <RouterLink to="/login">已有账号？返回登录</RouterLink>
          <RouterLink to="/activities">先逛一逛，暂不注册 →</RouterLink>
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
  grid-template-columns: 0.95fr 1.05fr;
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
  font-size: clamp(28px, 3.2vw, 42px);
  line-height: 1.12;
  letter-spacing: -0.04em;
}

.brand-title-mark {
  border-bottom: 4px solid var(--color-accent);
  padding-bottom: 2px;
}

.brand-desc {
  max-width: 20em;
  margin: 0 0 26px;
  color: rgba(255, 255, 255, 0.78);
  font-size: 15px;
}

.brand-list {
  display: grid;
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.brand-list li {
  position: relative;
  padding-left: 22px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
}

.brand-list li::before {
  content: "";
  position: absolute;
  left: 0;
  top: 9px;
  width: 10px;
  height: 10px;
  background: var(--color-accent);
}

/* 几何装饰（与登录页镜像） */
.brand-deco {
  position: absolute;
  left: -40px;
  bottom: -40px;
  width: 200px;
  height: 200px;
  opacity: 0.5;
  pointer-events: none;
}

.block {
  position: absolute;
  display: block;
}

.block-a {
  left: 0;
  bottom: 0;
  width: 110px;
  height: 110px;
  background: var(--color-accent);
}

.block-b {
  left: 88px;
  bottom: 96px;
  width: 50px;
  height: 50px;
  background: var(--color-info);
}

.block-c {
  left: 34px;
  bottom: 126px;
  width: 30px;
  height: 30px;
  border: 5px solid var(--color-accent);
  border-radius: 50%;
}

/* 右侧表单 */
.auth-panel {
  padding: 44px 40px 36px;
}

.panel-title {
  margin: 0 0 24px;
  font-size: 26px;
}

.register-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px 18px;
}

.full {
  grid-column: 1 / -1;
}

.input-shell {
  display: flex;
  align-items: center;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: #fff;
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

.required {
  color: var(--color-error);
}

.error-with-icon {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 14px;
  color: var(--color-error);
  font-weight: 700;
}

.register-submit {
  width: 100%;
  margin-top: 20px;
  box-shadow: 4px 4px 0 var(--color-brand);
  transition: transform 120ms ease-out, box-shadow 120ms ease-out;
}

.register-submit:hover:not(:disabled) {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 var(--color-brand);
}

.register-submit:active:not(:disabled) {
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
  margin-top: 20px;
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
    padding: 30px 26px;
  }

  .register-grid {
    grid-template-columns: 1fr;
  }

  .brand-deco {
  position: absolute;
  left: -40px;
  bottom: -40px;
  width: 200px;
  height: 200px;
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
