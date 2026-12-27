<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  AlertCircle,
  Check,
  CheckCircle2,
  CirclePlus,
  ImagePlus,
  Pencil,
  RefreshCw,
  Trash2,
  Upload,
  X
} from 'lucide-vue-next'
import { createActivity, deleteActivity, getAdminActivities, updateActivity, uploadActivityCover } from '../api/admin.js'
import { CATEGORY_OPTIONS, COLLEGE_OPTIONS, statusMeta } from '../utils/activity.js'
import { useAutoRefresh } from '../utils/autoRefresh.js'

const router = useRouter()

const activities = ref([])
const loading = ref(true)
const errorMessage = ref('')
const message = ref('')
const formOpen = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const deletingId = ref(null)
const formError = ref('')
const coverInput = ref(null)
const uploadingCover = ref(false)

const formTitle = computed(() => (editingId.value ? '编辑活动' : '新增活动'))
const form = ref(emptyForm())

function emptyForm() {
  return {
    title: '',
    category: CATEGORY_OPTIONS[0],
    college: COLLEGE_OPTIONS[0],
    image: '',
    location: '',
    startTime: '',
    endTime: '',
    description: '',
    organizer: ''
  }
}

function toDateTimeLocal(value) {
  return value ? String(value).replace(' ', 'T').slice(0, 16) : ''
}

function toApiDateTime(value) {
  if (!value) return ''
  return value.length === 16 ? `${value}:00` : value
}

function formatTableDateTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}

async function loadAdminActivities({ silent = false } = {}) {
  if (silent && loading.value) return
  if (!silent) {
    loading.value = true
    errorMessage.value = ''
  }
  try {
    activities.value = await getAdminActivities()
  } catch (error) {
    if (error.httpStatus === 403) {
      router.push('/activities')
      return
    }
    if (!silent) {
      errorMessage.value = error.userMessage || '活动加载失败，请稍后重试'
    }
  } finally {
    if (!silent) loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.value = emptyForm()
  formError.value = ''
  message.value = ''
  errorMessage.value = ''
  formOpen.value = true
}

function openEdit(activity) {
  editingId.value = activity.id
  form.value = {
    title: activity.title || '',
    category: activity.category || CATEGORY_OPTIONS[0],
    college: activity.college || '',
    image: activity.image || '',
    location: activity.location || '',
    startTime: toDateTimeLocal(activity.startTime),
    endTime: toDateTimeLocal(activity.endTime),
    description: activity.description || '',
    organizer: activity.organizer || ''
  }
  formError.value = ''
  message.value = ''
  errorMessage.value = ''
  formOpen.value = true
}

function closeForm() {
  if (submitting.value || uploadingCover.value) return
  formOpen.value = false
  formError.value = ''
  editingId.value = null
}

function chooseCover() {
  if (submitting.value || uploadingCover.value) return
  coverInput.value?.click()
}

async function handleCoverChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    formError.value = '请选择图片文件'
    return
  }
  if (file.size > 8 * 1024 * 1024) {
    formError.value = '封面图片不能超过 8MB'
    return
  }
  uploadingCover.value = true
  formError.value = ''
  try {
    form.value.image = await uploadActivityCover(file)
  } catch (error) {
    formError.value = error.userMessage || '封面上传失败，请稍后重试'
  } finally {
    uploadingCover.value = false
  }
}

function validateForm() {
  if (!form.value.title.trim()) return '活动标题不能为空'
  if (!form.value.category) return '活动类别不能为空'
  if (!form.value.location.trim()) return '活动地点不能为空'
  if (!form.value.startTime) return '开始时间不能为空'
  if (!form.value.endTime) return '结束时间不能为空'
  if (!form.value.image.trim()) return '请先上传封面图片'
  if (new Date(form.value.endTime) <= new Date(form.value.startTime)) {
    return '结束时间必须晚于开始时间'
  }
  return ''
}

async function handleSubmit() {
  if (submitting.value || uploadingCover.value) return
  formError.value = ''
  message.value = ''
  errorMessage.value = ''
  const problem = validateForm()
  if (problem) {
    formError.value = problem
    return
  }

  submitting.value = true
  const payload = {
    title: form.value.title.trim(),
    category: form.value.category,
    college: form.value.college,
    image: form.value.image.trim(),
    location: form.value.location.trim(),
    startTime: toApiDateTime(form.value.startTime),
    endTime: toApiDateTime(form.value.endTime),
    description: form.value.description.trim(),
    organizer: form.value.organizer.trim()
  }
  try {
    if (editingId.value != null) {
      await updateActivity(editingId.value, payload)
      message.value = '活动已更新'
    } else {
      await createActivity(payload)
      message.value = '活动已创建'
    }
    formOpen.value = false
    editingId.value = null
    await loadAdminActivities({ silent: true })
  } catch (error) {
    if (error.httpStatus === 403) {
      formOpen.value = false
      router.push('/activities')
      return
    }
    formError.value = error.userMessage || '保存失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}

async function handleDelete(activity) {
  if (!window.confirm(`确定删除「${activity.title}」吗？删除后不可恢复。`)) return
  deletingId.value = activity.id
  message.value = ''
  errorMessage.value = ''
  try {
    await deleteActivity(activity.id)
    message.value = '活动已删除'
    await loadAdminActivities({ silent: true })
  } catch (error) {
    if (error.httpStatus === 403) {
      router.push('/activities')
      return
    }
    errorMessage.value = error.userMessage || '删除失败，请稍后重试'
  } finally {
    deletingId.value = null
  }
}

onMounted(() => loadAdminActivities())

useAutoRefresh(() => {
  if (!formOpen.value) loadAdminActivities({ silent: true })
})
</script>

<template>
  <div class="container page-container admin-page">
    <section class="simple-page-heading admin-heading">
      <div>
        <p class="section-kicker">ADMIN CONSOLE</p>
        <h1>活动管理</h1>
        <p>管理员可新增、编辑和删除活动；修改时间后状态会自动重新计算，并通知已报名用户；若产生冲突由用户自行决定保留哪一项。</p>
      </div>
      <div class="admin-heading-actions">
        <button
          type="button"
          class="button button-outline"
          :disabled="loading"
          @click="loadAdminActivities()"
        >
          <RefreshCw :size="18" aria-hidden="true" />刷新
        </button>
        <button type="button" class="button button-primary" @click="openCreate">
          <CirclePlus :size="18" aria-hidden="true" />新增活动
        </button>
      </div>
    </section>

    <p v-if="message" class="success-message page-message" role="status">
      <CheckCircle2 :size="16" aria-hidden="true" />{{ message }}
    </p>
    <p
      v-if="errorMessage && activities.length"
      class="error-message page-message"
      role="alert"
    >
      <AlertCircle :size="16" aria-hidden="true" />{{ errorMessage }}
    </p>

    <p v-if="loading" class="admin-loading">正在加载活动…</p>

    <section v-else-if="errorMessage && !activities.length" class="error-state" role="alert">
      <h2>无法加载活动</h2>
      <p>{{ errorMessage }}</p>
      <button type="button" class="button button-primary" @click="loadAdminActivities()">
        重新加载
      </button>
    </section>

    <p v-else-if="activities.length === 0" class="admin-empty">
      暂无活动，点击“新增活动”开始创建。
    </p>

    <div v-else class="admin-table-wrap">
      <table class="admin-table" aria-label="全部活动列表">
        <thead>
          <tr>
            <th>活动</th>
            <th>类别</th>
            <th>学院</th>
            <th>地点</th>
            <th>开始 / 结束时间</th>
            <th>状态</th>
            <th>报名</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="activity in activities" :key="activity.id">
            <td>
              <div class="admin-activity-cell">
                <img
                  v-if="activity.image"
                  :src="activity.image"
                  alt=""
                  class="admin-cover"
                  loading="lazy"
                />
                <RouterLink :to="`/activities/${activity.id}`" class="admin-title">
                  {{ activity.title }}
                </RouterLink>
              </div>
            </td>
            <td>
              <span class="category-label">{{ activity.category }}</span>
            </td>
            <td>{{ activity.college || '—' }}</td>
            <td>{{ activity.location || '—' }}</td>
            <td>
              <div class="admin-time-cell">
                <span>开始 {{ formatTableDateTime(activity.startTime) }}</span>
                <span>结束 {{ formatTableDateTime(activity.endTime) }}</span>
              </div>
            </td>
            <td>
              <span
                class="status-badge"
                :class="statusMeta(activity.status).className"
              >
                {{ statusMeta(activity.status).label }}
              </span>
            </td>
            <td>{{ activity.joinCount ?? 0 }} 人</td>
            <td>
              <div class="admin-row-actions">
                <button
                  type="button"
                  class="button button-small button-outline"
                  @click="openEdit(activity)"
                >
                  <Pencil :size="15" aria-hidden="true" />编辑
                </button>
                <button
                  type="button"
                  class="button button-small admin-danger"
                  :disabled="deletingId === activity.id"
                  @click="handleDelete(activity)"
                >
                  <Trash2 :size="15" aria-hidden="true" />
                  {{ deletingId === activity.id ? '删除中…' : '删除' }}
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <p v-if="!loading && !errorMessage && activities.length" class="admin-count">
      共 {{ activities.length }} 场活动（含已结束）
    </p>

    <div v-if="formOpen" class="admin-modal-backdrop" @click.self="closeForm">
      <section
        class="admin-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="admin-form-title"
      >
        <header class="admin-modal-header">
          <div>
            <p class="section-kicker">ACTIVITY FORM</p>
            <h2 id="admin-form-title">{{ formTitle }}</h2>
          </div>
          <button
            type="button"
            class="admin-close"
            aria-label="关闭"
            :disabled="submitting || uploadingCover"
            @click="closeForm"
          >
            <X :size="22" aria-hidden="true" />
          </button>
        </header>

        <form class="admin-form" novalidate @submit.prevent="handleSubmit">
          <div class="admin-field full">
            <label for="admin-title">标题</label>
            <input
              id="admin-title"
              v-model="form.title"
              type="text"
              maxlength="100"
              placeholder="活动标题"
              :disabled="submitting"
            />
          </div>

          <div class="admin-field">
            <label for="admin-category">类别</label>
            <select id="admin-category" v-model="form.category" :disabled="submitting">
              <option v-for="item in CATEGORY_OPTIONS" :key="item" :value="item">
                {{ item }}
              </option>
            </select>
          </div>

          <div class="admin-field">
            <label for="admin-college">学院</label>
            <select id="admin-college" v-model="form.college" :disabled="submitting">
              <option value="">未指定学院</option>
              <option v-for="item in COLLEGE_OPTIONS" :key="item" :value="item">
                {{ item }}
              </option>
            </select>
          </div>

          <div class="admin-field">
            <label for="admin-location">地点</label>
            <input
              id="admin-location"
              v-model="form.location"
              type="text"
              maxlength="100"
              placeholder="活动地点"
              :disabled="submitting"
            />
          </div>

          <div class="admin-field">
            <label for="admin-organizer">主办方</label>
            <input
              id="admin-organizer"
              v-model="form.organizer"
              type="text"
              maxlength="100"
              placeholder="主办方"
              :disabled="submitting"
            />
          </div>

          <div class="admin-field">
            <label for="admin-start">开始时间</label>
            <input
              id="admin-start"
              v-model="form.startTime"
              type="datetime-local"
              :disabled="submitting"
            />
          </div>

          <div class="admin-field">
            <label for="admin-end">结束时间</label>
            <input
              id="admin-end"
              v-model="form.endTime"
              type="datetime-local"
              :disabled="submitting"
            />
          </div>

          <p class="admin-hint full">
            修改活动时间后，系统会向已报名用户发送通知；如果新时间与其他已报名活动冲突，用户会收到冲突提醒并自行决定保留哪一项，不会自动取消报名。
          </p>

          <div class="admin-field full">
            <label>封面图片</label>
            <div class="admin-cover-upload">
              <div v-if="form.image" class="admin-cover-preview">
                <img :src="form.image" alt="封面预览" />
              </div>
              <div v-else class="admin-cover-placeholder" aria-label="封面待设置">
                <ImagePlus :size="22" aria-hidden="true" />
                <span>封面待设置</span>
              </div>
              <div class="admin-cover-upload-actions">
                <button
                  type="button"
                  class="button button-outline button-small"
                  :disabled="uploadingCover || submitting"
                  @click="chooseCover"
                >
                  <Upload :size="16" aria-hidden="true" />
                  {{ uploadingCover ? '上传中…' : '从电脑选择图片' }}
                </button>
                <p class="admin-hint">
                  支持 JPG / PNG / WebP / GIF，单张不超过 8MB；上传成功后保存活动生效。
                </p>
                <code v-if="form.image" class="admin-cover-path">{{ form.image }}</code>
              </div>
            </div>
            <input
              ref="coverInput"
              class="admin-file-input"
              type="file"
              accept="image/jpeg,image/png,image/webp,image/gif"
              @change="handleCoverChange"
            />
          </div>

          <div class="admin-field full">
            <label for="admin-description">活动简介</label>
            <textarea
              id="admin-description"
              v-model="form.description"
              rows="4"
              maxlength="2000"
              placeholder="活动简介"
              :disabled="submitting"
            ></textarea>
          </div>

          <p v-if="formError" class="error-message error-with-icon full" role="alert">
            <AlertCircle :size="16" aria-hidden="true" />{{ formError }}
          </p>

          <div class="admin-form-actions full">
            <button
              type="button"
              class="button button-outline"
              :disabled="submitting || uploadingCover"
              @click="closeForm"
            >
              取消
            </button>
            <button type="submit" class="button button-primary" :disabled="submitting || uploadingCover">
              <span v-if="submitting" class="spinner" aria-hidden="true"></span>
              <Check v-else :size="18" aria-hidden="true" />
              {{ submitting ? '保存中…' : '保存' }}
            </button>
          </div>
        </form>
      </section>
    </div>
  </div>
</template>

<style scoped>
.admin-page {
  padding-bottom: 80px;
}

.admin-heading {
  align-items: end;
}

.admin-heading p {
  max-width: 62ch;
  margin: 12px 0 0;
  color: var(--color-text-muted);
  font-size: 16px;
}

.admin-heading-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.admin-heading-actions .button {
  min-height: 44px;
  padding: 8px 16px;
}

.admin-loading,
.admin-empty {
  padding: 40px 20px;
  border: 1px dashed var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-surface);
  color: var(--color-text-muted);
  text-align: center;
}

.admin-table-wrap {
  overflow-x: auto;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: #fff;
  box-shadow: var(--shadow-sm);
}

.admin-table {
  width: 100%;
  min-width: 1080px;
  border-collapse: collapse;
  font-size: 13px;
}

.admin-table th {
  padding: 12px 14px;
  background: var(--color-brand);
  color: #fff;
  text-align: left;
  font-weight: 700;
  white-space: nowrap;
}

.admin-table td {
  padding: 12px 14px;
  border-bottom: 1px solid var(--color-border);
  color: var(--color-text);
  vertical-align: middle;
}

.admin-table tbody tr:last-child td {
  border-bottom: 0;
}

.admin-table tbody tr:hover {
  background: color-mix(in oklab, var(--color-brand) 3%, white);
}

.admin-activity-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 240px;
}

.admin-cover {
  flex: 0 0 auto;
  width: 84px;
  height: 48px;
  object-fit: cover;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  background: var(--color-surface);
}

.admin-title {
  color: var(--color-brand);
  font-weight: 700;
  line-height: 1.4;
}

.admin-title:hover {
  text-decoration: underline;
}

.admin-time-cell {
  display: grid;
  gap: 3px;
  min-width: 158px;
  color: var(--color-text-muted);
  font-size: 12px;
  white-space: nowrap;
}

.admin-row-actions {
  display: flex;
  gap: 8px;
  white-space: nowrap;
}

.admin-row-actions .button {
  min-height: 36px;
  padding: 6px 10px;
  font-size: 12px;
}

.admin-danger {
  border-color: var(--color-error);
  background: transparent;
  color: var(--color-error);
}

.admin-danger:hover:not(:disabled) {
  background: var(--color-error);
  color: #fff;
}

.admin-count {
  margin: 12px 0 0;
  color: var(--color-text-muted);
  font-size: 13px;
}

.admin-modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: rgba(2, 13, 62, 0.58);
  backdrop-filter: blur(3px);
}

.admin-modal {
  width: min(760px, 100%);
  max-height: 94vh;
  overflow-y: auto;
  border-radius: var(--radius-md);
  background: #fff;
  box-shadow: 0 24px 70px rgba(2, 13, 62, 0.28);
}

.admin-modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 28px 12px;
  border-bottom: 1px solid var(--color-border);
}

.admin-modal-header .section-kicker {
  margin-bottom: 4px;
}

.admin-modal-header h2 {
  margin: 0;
  color: var(--color-brand);
  font-size: 26px;
}

.admin-close {
  flex: 0 0 auto;
  width: 40px;
  height: 40px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--color-border);
  border-radius: 50%;
  background: #fff;
  color: var(--color-brand);
  cursor: pointer;
}

.admin-close:hover:not(:disabled) {
  border-color: var(--color-brand);
}

.admin-form {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 18px;
  padding: 18px 28px 22px;
}

.admin-form .full {
  grid-column: 1 / -1;
}

.admin-field {
  display: grid;
  gap: 6px;
}

.admin-field label {
  color: var(--color-brand);
  font-size: 13px;
  font-weight: 750;
}

.admin-field input,
.admin-field select,
.admin-field textarea {
  width: 100%;
  min-height: 42px;
  padding: 8px 12px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: var(--color-surface);
  color: var(--color-text);
  font: inherit;
}

.admin-field textarea {
  min-height: 86px;
  resize: vertical;
}

.admin-field input:focus,
.admin-field select:focus,
.admin-field textarea:focus {
  border-color: var(--color-brand);
  outline: 2px solid color-mix(in oklab, var(--color-info) 70%, transparent);
  outline-offset: 1px;
}

.admin-field input:disabled,
.admin-field select:disabled,
.admin-field textarea:disabled {
  opacity: 0.65;
  cursor: wait;
}

.admin-hint {
  margin: 0;
  color: var(--color-text-muted);
  font-size: 12px;
  line-height: 1.5;
}

.admin-cover-preview {
  flex: 0 0 auto;
  margin-top: 0;
}

.admin-cover-preview img {
  display: block;
  width: 160px;
  aspect-ratio: 16 / 9;
  object-fit: cover;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
}

.admin-cover-placeholder {
  flex: 0 0 160px;
  width: 160px;
  aspect-ratio: 16 / 9;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  border: 1px dashed var(--color-border);
  border-radius: var(--radius-sm);
  background: var(--color-surface);
  color: var(--color-text-muted);
  font-size: 12px;
}

.admin-cover-upload {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.admin-cover-upload-actions {
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.admin-cover-upload-actions .button {
  min-height: 40px;
}

.admin-cover-path {
  max-width: 100%;
  margin: 0;
  padding: 6px 8px;
  border: 1px solid var(--color-border);
  border-radius: 4px;
  background: var(--color-surface);
  color: var(--color-text-muted);
  font-size: 11px;
  line-height: 1.5;
  word-break: break-all;
}

.admin-file-input {
  display: none;
}

.admin-form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 4px;
}

.admin-form-actions .button {
  min-width: 104px;
  min-height: 44px;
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

@media (max-width: 760px) {
  .admin-heading {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .admin-heading-actions {
    justify-content: flex-start;
  }

  .admin-form {
    grid-template-columns: 1fr;
  }

  .admin-cover-upload {
    flex-direction: column;
  }

  .admin-modal-header,
  .admin-form {
    padding-inline: 20px;
  }
}
</style>
