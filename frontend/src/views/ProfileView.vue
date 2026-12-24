<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { AlertCircle, Check, CheckCircle2, ClipboardPaste, ImagePlus, LogOut, Pencil, UserRound, X } from 'lucide-vue-next'
import { getMe, updateMe } from '../api/auth.js'
import { useAuth } from '../stores/auth.js'

const router = useRouter()
const { auth, updateUser, logout } = useAuth()

const form = ref({
  nickname: '',
  college: '',
  email: '',
  phone: '',
  bio: '',
  avatar: ''
})
const editMode = ref(false)
const submitting = ref(false)
const loading = ref(true)
const message = ref('')
const errorMessage = ref('')
const avatarError = ref(false)
const avatarInput = ref(null)
const avatarZone = ref(null)
const avatarTip = ref('')
const avatarProcessing = ref(false)

// 修改任意字段时清除旧提示
watch(form, () => {
  errorMessage.value = ''
  message.value = ''
}, { deep: true })

watch(() => form.value.avatar, () => {
  avatarError.value = false
})

const joinedAt = computed(() => {
  const value = auth.user?.createdAt
  return value ? String(value).slice(0, 10).replaceAll('-', '/') : '—'
})

function fillForm(user) {
  avatarError.value = false
  avatarTip.value = ''
  form.value = {
    nickname: user?.nickname || '',
    college: user?.college || '',
    email: user?.email || '',
    phone: user?.phone || '',
    bio: user?.bio || '',
    avatar: user?.avatar || ''
  }
}

onMounted(async () => {
  document.addEventListener('paste', handlePaste)
  fillForm(auth.user)
  try {
    const user = await getMe()
    fillForm(user)
    updateUser(user)
  } catch (error) {
    errorMessage.value = error.userMessage || '加载资料失败'
  } finally {
    loading.value = false
  }
})

onUnmounted(() => {
  document.removeEventListener('paste', handlePaste)
})

function startEdit() {
  message.value = ''
  errorMessage.value = ''
  avatarTip.value = ''
  editMode.value = true
}

function cancelEdit() {
  fillForm(auth.user)
  editMode.value = false
  errorMessage.value = ''
  avatarTip.value = ''
}

function handleAvatarZoneClick() {
  if (!editMode.value) {
    startEdit()
    return
  }
  avatarZone.value?.focus()
}

function pickAvatar() {
  if (!editMode.value) startEdit()
  avatarInput.value?.click()
}

function handleAvatarFileChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (file) applyAvatarFile(file)
}

function handleAvatarDrop(event) {
  const file = event.dataTransfer?.files?.[0]
  if (file) applyAvatarFile(file)
}

function handlePaste(event) {
  const clipboard = event.clipboardData
  if (!clipboard) return
  const items = Array.from(clipboard.items || [])
  const imageItem = items.find((item) => item.type.startsWith('image/'))
  let file = imageItem ? imageItem.getAsFile() : null
  if (!file) {
    file = Array.from(clipboard.files || []).find((item) => item.type.startsWith('image/'))
  }
  if (!file) return
  event.preventDefault()
  applyAvatarFile(file)
}

async function pasteAvatarFromClipboard() {
  if (!editMode.value) startEdit()
  if (avatarProcessing.value) return
  if (!navigator.clipboard?.read) {
    errorMessage.value = '当前浏览器不支持读取剪贴板，请直接按 Ctrl+V 粘贴'
    return
  }
  try {
    const items = await navigator.clipboard.read()
    for (const item of items) {
      const type = item.types.find((value) => value.startsWith('image/'))
      if (type) {
        const blob = await item.getType(type)
        await applyAvatarFile(new File([blob], 'avatar', { type }))
        return
      }
    }
    errorMessage.value = '剪贴板里没有图片，请先复制一张照片'
  } catch (error) {
    errorMessage.value = '读取剪贴板失败，请点击页面后直接按 Ctrl+V 粘贴'
  }
}

async function applyAvatarFile(file) {
  if (!file) return
  if (!editMode.value) startEdit()
  if (avatarProcessing.value) return
  if (file.type && !file.type.startsWith('image/')) {
    errorMessage.value = '请选择图片文件'
    return
  }
  if (file.size > 12 * 1024 * 1024) {
    errorMessage.value = '图片过大，请选择 12MB 以内的图片'
    return
  }
  avatarProcessing.value = true
  avatarTip.value = '正在处理图片…'
  errorMessage.value = ''
  message.value = ''
  try {
    form.value.avatar = await compressAvatar(file)
    avatarTip.value = '头像已更新，点击“保存”生效'
  } catch (error) {
    avatarTip.value = ''
    errorMessage.value = error.message || '头像处理失败，请重试'
  } finally {
    avatarProcessing.value = false
  }
}

function readFileAsDataURL(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = () => reject(new Error('图片读取失败'))
    reader.readAsDataURL(file)
  })
}

function loadImage(src) {
  return new Promise((resolve, reject) => {
    const image = new Image()
    image.onload = () => resolve(image)
    image.onerror = () => reject(new Error('图片读取失败，请换一张图片'))
    image.src = src
  })
}

async function compressAvatar(file) {
  const source = await readFileAsDataURL(file)
  const image = await loadImage(source)
  const width = image.naturalWidth || image.width
  const height = image.naturalHeight || image.height
  if (!width || !height) throw new Error('图片读取失败')
  const size = 512
  const canvas = document.createElement('canvas')
  canvas.width = size
  canvas.height = size
  const context = canvas.getContext('2d')
  if (!context) throw new Error('当前浏览器不支持图片处理')
  const side = Math.min(width, height)
  const sx = (width - side) / 2
  const sy = (height - side) / 2
  context.fillStyle = '#ffffff'
  context.fillRect(0, 0, size, size)
  context.drawImage(image, sx, sy, side, side, 0, 0, size, size)
  return canvas.toDataURL('image/jpeg', 0.86)
}

function validate() {
  if (!form.value.nickname.trim()) return '昵称不能为空'
  if (form.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)) return '邮箱格式不正确'
  if (form.value.phone && !/^1[3-9]\d{9}$/.test(form.value.phone)) return '手机号格式不正确'
  const avatar = form.value.avatar.trim()
  if (avatar && !/^(https?:\/\/|\/|data:image\/)/i.test(avatar)) return '头像格式不正确，请重新粘贴或选择图片'
  if (avatar.startsWith('data:image/') && avatar.length > 2_000_000) return '头像图片过大，请重新选择'
  return ''
}

async function save() {
  errorMessage.value = ''
  message.value = ''
  const problem = validate()
  if (problem) {
    errorMessage.value = problem
    return
  }

  submitting.value = true
  try {
    const user = await updateMe({
      nickname: form.value.nickname.trim(),
      college: form.value.college.trim(),
      email: form.value.email.trim(),
      phone: form.value.phone.trim(),
      bio: form.value.bio.trim(),
      avatar: form.value.avatar.trim()
    })
    fillForm(user)
    updateUser(user)
    editMode.value = false
    avatarTip.value = ''
    await nextTick()
    message.value = '资料已保存'
  } catch (error) {
    errorMessage.value = error.userMessage || '保存失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}

function handleLogout() {
  if (!window.confirm('确定要退出登录吗？')) return
  logout()
  router.push('/activities')
}
</script>

<template>
  <div class="container auth-container">
    <section class="auth-shell">
      <!-- 左侧：资料概览 -->
      <aside class="auth-brand">
        <p class="brand-kicker">MY PROFILE</p>

        <div
          class="avatar"
          :class="{ 'avatar-editable': editMode }"
          :role="editMode ? 'button' : undefined"
          :tabindex="editMode ? 0 : undefined"
          :aria-hidden="editMode ? undefined : 'true'"
          :aria-label="editMode ? '更换头像' : undefined"
          @click="editMode && pickAvatar()"
          @keydown.enter.prevent="editMode && pickAvatar()"
        >
          <img
            v-if="form.avatar && !avatarError"
            :src="form.avatar"
            alt=""
            @error="avatarError = true"
          />
          <UserRound v-else :size="30" />
          <span v-if="editMode" class="avatar-overlay">更换</span>
        </div>

        <h1 class="profile-name">{{ form.nickname || auth.user?.username || '未登录' }}</h1>
        <p class="profile-meta">@{{ auth.user?.username }} · {{ form.college || '未填写学院' }}</p>

        <p class="profile-bio">{{ form.bio || '还没有填写个人简介' }}</p>

        <dl class="profile-facts">
          <div>
            <dt>注册时间</dt>
            <dd>{{ joinedAt }}</dd>
          </div>
          <div>
            <dt>邮箱</dt>
            <dd>{{ form.email || '未填写' }}</dd>
          </div>
          <div>
            <dt>手机号</dt>
            <dd>{{ form.phone || '未填写' }}</dd>
          </div>
        </dl>

        <button type="button" class="logout-button" @click="handleLogout">
          <LogOut :size="16" aria-hidden="true" />退出登录
        </button>

                <div class="brand-deco" aria-hidden="true">
          <span class="block block-a"></span>
          <span class="block block-b"></span>
          <span class="block block-c"></span>
          <span class="particle particle-1"></span>
          <span class="particle particle-2"></span>
          <span class="particle particle-3"></span>
          <span class="particle particle-4"></span>
          <span class="particle particle-5"></span>
          <span class="particle particle-6"></span>
        </div>
      </aside>

      <!-- 右侧：可编辑资料 -->
      <div class="auth-panel">
        <p class="section-kicker">ACCOUNT INFO</p>
        <h2 class="panel-title">个人资料</h2>

        <p v-if="loading" class="profile-hint">正在加载资料…</p>

        <form class="login-form" novalidate @submit.prevent="save">
          <div class="profile-grid">
            <div class="login-field full">
              <label>头像</label>
              <div
                ref="avatarZone"
                class="avatar-paste-zone"
                :class="{ active: editMode, processing: avatarProcessing }"
                role="group"
                tabindex="0"
                :aria-label="editMode ? '粘贴或选择头像图片' : '编辑资料后更换头像'"
                @click="handleAvatarZoneClick"
                @keydown.enter.prevent="editMode ? pickAvatar() : startEdit()"
                @dragover.prevent
                @drop.prevent="handleAvatarDrop"
              >
                <div class="avatar-paste-icon" aria-hidden="true">
                  <ImagePlus :size="24" />
                </div>
                <div class="avatar-paste-copy">
                  <strong>{{ editMode ? '复制照片后按 Ctrl+V 粘贴' : '点击“编辑资料”后更换头像' }}</strong>
                  <span>也可以点右侧按钮选择图片；支持 JPG / PNG / WebP，自动裁剪为正方形</span>
                </div>
                <div v-if="editMode" class="avatar-paste-actions">
                  <button
                    type="button"
                    class="avatar-link"
                    :disabled="avatarProcessing"
                    @click.stop="pickAvatar"
                  >
                    <ImagePlus :size="14" aria-hidden="true" />选择图片
                  </button>
                  <button
                    type="button"
                    class="avatar-link"
                    :disabled="avatarProcessing"
                    @click.stop="pasteAvatarFromClipboard"
                  >
                    <ClipboardPaste :size="14" aria-hidden="true" />粘贴照片
                  </button>
                </div>
              </div>
              <input
                ref="avatarInput"
                class="avatar-file-input"
                type="file"
                accept="image/*"
                @change="handleAvatarFileChange"
              />
              <p v-if="avatarTip" class="avatar-tip" role="status">{{ avatarTip }}</p>
            </div>

            <div class="login-field">
              <label for="profile-nickname">昵称</label>
              <div class="input-shell" :class="{ readonly: !editMode }">
                <input
                  id="profile-nickname"
                  v-model="form.nickname"
                  type="text"
                  placeholder="请输入昵称"
                  :disabled="!editMode || submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="profile-college">学院</label>
              <div class="input-shell" :class="{ readonly: !editMode }">
                <input
                  id="profile-college"
                  v-model="form.college"
                  type="text"
                  placeholder="如 软件工程"
                  :disabled="!editMode || submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="profile-email">邮箱</label>
              <div class="input-shell" :class="{ readonly: !editMode }">
                <input
                  id="profile-email"
                  v-model="form.email"
                  type="email"
                  placeholder="选填"
                  :disabled="!editMode || submitting"
                />
              </div>
            </div>

            <div class="login-field">
              <label for="profile-phone">手机号</label>
              <div class="input-shell" :class="{ readonly: !editMode }">
                <input
                  id="profile-phone"
                  v-model="form.phone"
                  type="tel"
                  placeholder="选填，11 位"
                  :disabled="!editMode || submitting"
                />
              </div>
            </div>

            <div class="login-field full">
              <label for="profile-bio">个人简介</label>
              <div class="input-shell" :class="{ readonly: !editMode }">
                <textarea
                  id="profile-bio"
                  v-model="form.bio"
                  rows="4"
                  placeholder="介绍一下自己，最多 255 字"
                  :disabled="!editMode || submitting"
                ></textarea>
              </div>
            </div>
          </div>

          <p v-if="errorMessage" class="error-message error-with-icon" role="alert">
            <AlertCircle :size="16" aria-hidden="true" />{{ errorMessage }}
          </p>
          <p v-if="message" class="success-message" role="status">
            <CheckCircle2 :size="16" aria-hidden="true" />{{ message }}
          </p>

          <div class="profile-actions">
            <template v-if="!editMode">
              <button type="button" class="button button-primary edit-button" @click="startEdit">
                <Pencil :size="18" aria-hidden="true" />编辑资料
              </button>
            </template>
            <template v-else>
              <button type="submit" class="button button-primary edit-button" :disabled="submitting">
                <span v-if="submitting" class="spinner" aria-hidden="true"></span>
                <Check v-else :size="18" aria-hidden="true" />
                {{ submitting ? '保存中…' : '保存' }}
              </button>
              <button type="button" class="button cancel-button" :disabled="submitting" @click="cancelEdit">
                <X :size="18" aria-hidden="true" />取消
              </button>
            </template>
          </div>
        </form>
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

/* 左侧 */
.auth-brand {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 40px 36px 44px;
  background:
    radial-gradient(85% 70% at 86% 8%, color-mix(in oklab, var(--primitive-cyan) 32%, transparent) 0%, transparent 60%),
    radial-gradient(80% 80% at 8% 100%, color-mix(in oklab, var(--primitive-coral) 24%, transparent) 0%, transparent 62%),
    radial-gradient(70% 60% at 100% 96%, color-mix(in oklab, var(--color-accent) 20%, transparent) 0%, transparent 60%),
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
  margin-bottom: 26px;
  color: var(--color-accent);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.22em;
}

.avatar {
  position: relative;
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 12px;
  background: var(--color-accent);
  color: var(--color-brand);
  box-shadow: 0 0 0 6px color-mix(in oklab, var(--color-accent) 18%, transparent);
  margin-bottom: 18px;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-editable {
  cursor: pointer;
}

.avatar-editable:focus-visible {
  outline: 2px solid var(--color-accent);
  outline-offset: 3px;
}

.avatar-overlay {
  position: absolute;
  inset: auto 0 0 0;
  padding: 3px 0;
  background: rgba(2, 13, 62, 0.72);
  color: #fff;
  font-size: 11px;
  line-height: 1.2;
  text-align: center;
}

.avatar-paste-zone {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border: 1px dashed var(--color-border);
  border-radius: var(--radius-sm);
  background: var(--color-surface);
  cursor: pointer;
  transition: border-color 160ms ease, background-color 160ms ease, box-shadow 160ms ease;
}

.avatar-paste-zone:hover {
  border-color: var(--color-brand);
}

.avatar-paste-zone.active {
  border-color: var(--color-brand);
  background: color-mix(in oklab, var(--color-brand) 5%, white);
}

.avatar-paste-zone:focus-visible {
  outline: none;
  border-color: var(--color-brand);
  box-shadow: 0 0 0 3px color-mix(in oklab, var(--color-brand) 16%, transparent);
}

.avatar-paste-zone.processing {
  opacity: 0.7;
}

.avatar-paste-icon {
  flex: 0 0 46px;
  width: 46px;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: color-mix(in oklab, var(--color-brand) 10%, white);
  color: var(--color-brand);
}

.avatar-paste-copy {
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.avatar-paste-copy strong {
  color: var(--color-text);
  font-size: 13px;
  line-height: 1.4;
}

.avatar-paste-copy span {
  color: var(--color-text-muted);
  font-size: 12px;
  line-height: 1.45;
}

.avatar-paste-actions {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.avatar-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 6px 10px;
  border: 1px solid var(--color-border);
  border-radius: 999px;
  background: #fff;
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 700;
  line-height: 1.2;
  white-space: nowrap;
  cursor: pointer;
  transition: border-color 160ms ease, background-color 160ms ease;
}

.avatar-link:hover:not(:disabled) {
  border-color: var(--color-brand);
  background: color-mix(in oklab, var(--color-brand) 7%, white);
}

.avatar-link:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.avatar-file-input {
  display: none;
}

.avatar-tip {
  margin: 0;
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 700;
}

.profile-name {
  margin: 0 0 6px;
  color: #fff;
  font-size: 26px;
  letter-spacing: -0.02em;
}

.profile-meta {
  margin: 0 0 18px;
  color: rgba(255, 255, 255, 0.66);
  font-size: 14px;
}

.profile-bio {
  margin: 0 0 24px;
  color: rgba(255, 255, 255, 0.86);
  font-size: 14px;
  line-height: 1.6;
}

.profile-facts {
  display: grid;
  gap: 12px;
  margin: 0 0 28px;
  padding: 18px 0 0;
  border-top: 1px solid rgba(255, 255, 255, 0.18);
}

.profile-facts div {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 13px;
}

.profile-facts dt {
  color: rgba(255, 255, 255, 0.55);
}

.profile-facts dd {
  margin: 0;
  color: #fff;
  text-align: right;
  word-break: break-all;
}

.logout-button {
  align-self: flex-start;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: auto;
  padding: 10px 16px;
  border: 1px solid rgba(255, 255, 255, 0.4);
  background: transparent;
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  transition: background-color 160ms ease-out, color 160ms ease-out;
}

.logout-button:hover {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: var(--color-brand);
}

.brand-deco {
  position: absolute;
  inset: 0;
  z-index: -1;
  overflow: hidden;
  pointer-events: none;
}

.block {
  position: absolute;
  display: block;
}

.block-a {
  right: -48px;
  bottom: -52px;
  width: 190px;
  height: 190px;
  border-radius: 28px;
  background: color-mix(in oklab, var(--color-accent) 85%, white);
  opacity: 0.5;
  transform: rotate(-12deg);
}

.block-b {
  right: 54px;
  bottom: 138px;
  width: 84px;
  height: 84px;
  border-radius: 18px;
  background: var(--color-info);
  opacity: 0.55;
  transform: rotate(10deg);
}

.block-c {
  right: 24px;
  top: 36px;
  width: 52px;
  height: 52px;
  border: 5px solid color-mix(in oklab, var(--color-accent) 80%, white);
  border-radius: 50%;
  opacity: 0.5;
}

.particle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.65;
  animation: profile-float 7s ease-in-out infinite alternate;
}

.particle-1 { top: 24%; left: 12%; width: 8px; height: 8px; background: var(--color-accent); }
.particle-2 { top: 38%; left: 26%; width: 5px; height: 5px; background: #fff; opacity: 0.4; animation-delay: -2s; }
.particle-3 { top: 62%; left: 18%; width: 10px; height: 10px; background: var(--color-coral); opacity: 0.5; animation-delay: -4s; }
.particle-4 { top: 74%; left: 38%; width: 6px; height: 6px; background: var(--color-info); animation-delay: -1s; }
.particle-5 { top: 18%; left: 72%; width: 4px; height: 4px; background: #fff; opacity: 0.35; animation-delay: -3s; }
.particle-6 { top: 80%; left: 62%; width: 9px; height: 9px; background: var(--color-accent); opacity: 0.35; animation-delay: -5s; }

@keyframes profile-float {
  from {
    transform: translate3d(0, 0, 0) scale(1);
  }
  to {
    transform: translate3d(0, -14px, 0) scale(1.15);
  }
}
/* 右侧 */
.auth-panel {
  padding: 44px 40px 36px;
}

.panel-title {
  margin: 0 0 22px;
  font-size: 26px;
}

.profile-hint {
  color: var(--color-text-muted);
  font-size: 14px;
}

.profile-grid {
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

.input-shell.readonly {
  border-color: var(--color-border);
  background: color-mix(in oklab, var(--color-surface) 70%, var(--color-bg));
}

.input-shell input,
.input-shell textarea {
  flex: 1 1 auto;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  padding: 12px;
  font-size: 15px;
  resize: vertical;
}

.input-shell input:disabled,
.input-shell textarea:disabled {
  color: var(--color-text-muted);
  -webkit-text-fill-color: var(--color-text-muted);
}

.error-with-icon {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 14px;
  color: var(--color-error);
  font-weight: 700;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 14px;
  color: var(--color-brand);
  font-size: 14px;
  font-weight: 700;
}

.profile-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 22px;
}

.edit-button {
  min-width: 140px;
  box-shadow: 4px 4px 0 var(--color-brand);
  transition: transform 120ms ease-out, box-shadow 120ms ease-out;
}

.edit-button:hover:not(:disabled) {
  transform: translate(-2px, -2px);
  box-shadow: 6px 6px 0 var(--color-brand);
}

.edit-button:active:not(:disabled) {
  transform: translate(2px, 2px);
  box-shadow: 2px 2px 0 var(--color-brand);
}

.cancel-button {
  background: transparent;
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

@media (max-width: 860px) {
  .auth-shell {
    grid-template-columns: 1fr;
    margin-block: 32px 56px;
  }

  .auth-brand {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 40px 36px 44px;
  background:
    radial-gradient(85% 70% at 86% 8%, color-mix(in oklab, var(--primitive-cyan) 32%, transparent) 0%, transparent 60%),
    radial-gradient(80% 80% at 8% 100%, color-mix(in oklab, var(--primitive-coral) 24%, transparent) 0%, transparent 62%),
    radial-gradient(70% 60% at 100% 96%, color-mix(in oklab, var(--color-accent) 20%, transparent) 0%, transparent 60%),
    linear-gradient(150deg, color-mix(in oklab, var(--color-brand) 92%, white) 0%, color-mix(in oklab, var(--color-brand) 88%, var(--primitive-blue)) 55%, color-mix(in oklab, var(--color-brand) 82%, var(--primitive-cyan)) 100%);
  color: #fff;
}

  .auth-panel {
    padding: 30px 26px;
  }

  .profile-grid {
    grid-template-columns: 1fr;
  }

  .avatar-paste-zone {
    flex-wrap: wrap;
    align-items: flex-start;
  }

  .avatar-paste-actions {
    flex-direction: row;
    width: 100%;
    padding-left: 60px;
  }

  .logout-button {
    margin-top: 20px;
  }
}
/* 隐藏 Edge/IE 自带的密码显示按钮，避免与页面眼睛图标重复 */
.input-shell input::-ms-reveal,
.input-shell input::-ms-clear {
  display: none;
}
</style>
