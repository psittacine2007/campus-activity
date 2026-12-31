<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Building2, CalendarClock, CheckCircle2, Clock3, ImageOff, MapPin, UserRound } from 'lucide-vue-next'
import { cancelActivity, getActivityById, getMyActivities, joinActivity } from '../api/activity.js'
import { useAuth } from '../stores/auth.js'
import { formatDateTime, formatFullDateTime, statusMeta } from '../utils/activity.js'
import { rememberActivity } from '../utils/recentlyViewed.js'
import { useAutoRefresh } from '../utils/autoRefresh.js'
import LoadingState from '../components/LoadingState.vue'

const route = useRoute()
const router = useRouter()
const { auth } = useAuth()
const activity = ref(null)
const loading = ref(true)
const operating = ref(false)
const errorMessage = ref('')
const operationError = ref('')
const operationMessage = ref('')

const status = computed(() => statusMeta(activity.value?.status))
const buttonText = computed(() => {
  if (operating.value) return activity.value?.joined ? '正在取消…' : '正在报名…'
  if (activity.value?.status === 'ended') return '活动已结束'
  return activity.value?.joined ? '取消参加' : '我要参加'
})

async function loadDetail() {
  loading.value = true
  errorMessage.value = ''
  try {
    activity.value = await getActivityById(route.params.id)
    rememberActivity(activity.value)
  } catch (error) {
    errorMessage.value = error.userMessage || '活动详情加载失败'
  } finally {
    loading.value = false
  }
}

async function refreshDetail() {
  if (loading.value || operating.value) return
  const activityId = route.params.id
  try {
    const data = await getActivityById(activityId)
    if (String(route.params.id) === String(activityId)) {
      activity.value = data
    }
  } catch {
    // 自动刷新失败时保留当前详情，避免打断阅读。
  }
}

async function handleJoinOrCancel() {
  if (!auth.token) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (!activity.value || activity.value.status === 'ended') return

  operating.value = true
  operationError.value = ''
  operationMessage.value = ''
  const wasJoined = activity.value.joined
  const activityId = activity.value.id
  try {
    if (!wasJoined) {
      const conflict = await findTimeConflict(activity.value)
      if (conflict) {
        operationError.value = `该活动与「${conflict.title}」时间重叠（${formatDateTime(conflict.startTime)} 开始），同一时间只能参加一项活动，无法报名。`
        return
      }
    }
    if (wasJoined) {
      await cancelActivity(activityId)
    } else {
      await joinActivity(activityId)
    }
    // 报名与取消接口只返回 true，成功后重新查询详情以同步 joined 和 joinCount。
    activity.value = await getActivityById(activityId)
    operationMessage.value = wasJoined ? '已取消参加，可以重新报名未结束的活动。' : '报名成功，活动已加入“我的活动”。'
  } catch (error) {
    operationError.value = error.userMessage || '操作失败，请稍后重试'
  } finally {
    operating.value = false
  }
}

async function findTimeConflict(currentActivity) {
  const myActivities = await getMyActivities('')
  const currentStart = new Date(currentActivity.startTime).getTime()
  const currentEnd = new Date(currentActivity.endTime).getTime()
  const now = Date.now()
  return myActivities.find((item) => {
    if (String(item.id) === String(currentActivity.id)) return false
    // 已经结束的活动只属于历史行程，不再阻止当前或未来的报名。
    if (new Date(item.endTime).getTime() <= now) return false
    const itemStart = new Date(item.startTime).getTime()
    const itemEnd = new Date(item.endTime).getTime()
    return currentStart < itemEnd && currentEnd > itemStart
  }) || null
}

onMounted(loadDetail)
watch(() => route.params.id, loadDetail)
useAutoRefresh(refreshDetail)
</script>

<template>
  <div class="container page-container detail-page">
    <RouterLink to="/activities" class="back-link">
      <ArrowLeft :size="19" aria-hidden="true" />返回活动列表
    </RouterLink>

    <LoadingState v-if="loading" :cards="1" />

    <section v-else-if="errorMessage" class="error-state" role="alert">
      <h1>无法打开活动详情</h1>
      <p>{{ errorMessage }}</p>
      <button type="button" class="button button-primary" @click="loadDetail">重新加载</button>
    </section>

    <template v-else-if="activity">
      <section class="detail-heading">
        <div>
          <div class="card-labels">
            <span class="category-label">{{ activity.category }}</span>
            <span class="status-badge" :class="status.className" title="状态按当前时间自动计算">{{ status.label }}</span>
          </div>
          <h1>{{ activity.title }}</h1>
        </div>
        <div class="detail-host">
      <p class="detail-host-label"><Building2 :size="13" aria-hidden="true" />HOSTED BY</p>
      <p class="detail-host-name">{{ activity.organizer }}</p>
    </div>
      </section>

      <div class="detail-layout">
        <div class="detail-image-wrap">
          <img
            v-if="activity.image"
            :src="activity.image"
            :alt="`${activity.title}活动配图`"
            class="detail-image"
          />
          <div v-else class="detail-image-placeholder">
            <ImageOff :size="38" aria-hidden="true" />
            <span>该活动暂未设置封面</span>
          </div>
        </div>

        <section class="detail-info" aria-label="活动基本信息">

          <div class="detail-info-head">
            <span class="detail-info-title">活动信息</span>
            <span class="detail-info-count">已报名 <strong>{{ activity.joinCount ?? 0 }}</strong> 人</span>
          </div>

          <dl class="detail-list">
            <div>
              <dt><CalendarClock :size="18" aria-hidden="true" />开始时间</dt>
              <dd>{{ formatFullDateTime(activity.startTime) }}</dd>
            </div>
            <div>
              <dt><Clock3 :size="18" aria-hidden="true" />结束时间</dt>
              <dd>{{ formatFullDateTime(activity.endTime) }}</dd>
            </div>
            <div>
              <dt><MapPin :size="18" aria-hidden="true" />活动地点</dt>
              <dd>{{ activity.location }}</dd>
            </div>
            <div>
              <dt><Building2 :size="18" aria-hidden="true" />主办学院</dt>
              <dd>{{ activity.college }}</dd>
            </div>
            <div>
              <dt><UserRound :size="18" aria-hidden="true" />主办方</dt>
              <dd>{{ activity.organizer }}</dd>
            </div>
          </dl>

          <div class="join-panel">
            <p v-if="activity.joined" class="joined-message">
              <CheckCircle2 :size="18" aria-hidden="true" />你已参加本场活动
            </p>
            <button
              type="button"
              class="button join-button"
              :class="activity.joined ? 'button-outline' : 'button-primary'"
              :disabled="operating || activity.status === 'ended'"
              @click="handleJoinOrCancel"
            >
              {{ buttonText }}
            </button>
            <p v-if="!auth.token && activity.status !== 'ended'" class="form-hint">点击后将先进入登录页。</p>
            <p v-if="operationMessage" class="success-message" role="status">{{ operationMessage }}</p>
            <p v-if="operationError" class="error-message" role="alert">{{ operationError }}</p>
          </div>
        </section>
      </div>

            <section class="description-section">
        <div class="description-heading">
          <p class="section-kicker">ABOUT THIS EVENT</p>
          <h2>活动简介</h2>
        </div>
        <p class="description-text">{{ activity.description }}</p>
      </section>
    </template>
  </div>
</template>
<style scoped>
.detail-page {
  padding-block: 32px 48px;
}

.back-link {
  min-height: 36px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  color: var(--color-brand);
  font-size: 14px;
  font-weight: 750;
}

.detail-heading {
  align-items: end;
  gap: 24px;
  margin-bottom: 20px;
}

.detail-heading h1 {
  font-size: clamp(30px, 3.2vw, 42px);
  overflow-wrap: anywhere;
}

.detail-host {
  align-self: end;
  justify-self: end;
  max-width: 28ch;
  padding-left: 14px;
  border-left: 3px solid var(--color-accent);
}

.detail-host-label {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0 0 4px;
  color: var(--color-text-muted);
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.14em;
}

.detail-host-name {
  margin: 0;
  color: var(--color-brand);
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
}

.detail-heading .card-labels {
  margin-bottom: 10px;
}

.detail-layout {
  align-items: start;
}

.detail-image-wrap {
  position: relative;
  isolation: isolate;
  align-self: start;
  width: 100%;
  max-width: 100%;
  min-width: 0;
  aspect-ratio: 16 / 9;
  min-height: 300px;
  overflow: hidden;
  background: var(--primitive-gray-50);
  border-right: 1px solid var(--color-border);
}

.detail-image-wrap::before {
  display: none;
}

.detail-image {
  position: absolute;
  inset: 0;
  z-index: 1;
  width: 100%;
  height: 100%;
  min-height: 0;
  object-fit: cover;
  object-position: center;
  background: var(--primitive-gray-50);
}

.detail-info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  padding: 22px 24px;
}

.detail-info-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 12px;
  margin-bottom: 2px;
  border-bottom: 1px solid var(--color-border);
}

.detail-info-title {
  color: var(--color-text-muted);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.detail-info-count {
  color: var(--color-text-muted);
  font-size: 13px;
}

.detail-info-count strong {
  color: var(--color-brand);
  font-size: 18px;
}

.detail-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 18px;
  margin: 0;
}

.detail-list > div {
  padding-block: 8px;
  border-bottom: 1px solid var(--color-border);
}

.detail-list > div:last-child {
  grid-column: 1 / -1;
  border-bottom: 0;
}

.detail-list dt {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
  color: var(--color-text-muted);
  font-size: 13px;
  font-weight: 700;
}

.detail-list dd {
  margin: 0;
  color: var(--color-brand);
  font-size: 15px;
  font-weight: 700;
  overflow-wrap: anywhere;
}

.join-panel {
  margin-top: auto;
  padding-top: 16px;
}

.join-button {
  width: 100%;
  min-height: 50px;
}

.description-section {
  max-width: none;
  margin-top: 24px;
  padding: 20px 24px;
  border: 1px solid var(--color-border);
  border-left: 3px solid var(--color-accent);
  border-radius: var(--radius-md);
  background: var(--color-surface);
  box-shadow: var(--shadow-sm);
}

.description-heading .section-kicker {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.description-heading .section-kicker::before {
  content: "";
  width: 10px;
  height: 10px;
  background: var(--color-accent);
}

.description-heading h2 {
  margin: 0;
  color: var(--color-brand);
  font-size: 26px;
}

.detail-page .description-section .description-text {
  margin: 14px 0 0;
  max-width: 80ch;
  color: var(--color-text);
  font-size: 16px;
  line-height: 1.8;
  white-space: pre-line;
}

@media (max-width: 1024px) {
  .detail-image-wrap {
    min-height: 0;
    border-right: 0;
    border-bottom: 1px solid var(--color-border);
  }
}

@media (max-width: 720px) {
  .detail-heading h1 {
    font-size: 30px;
  }

  .detail-host {
    justify-self: start;
  }

  .detail-list {
    grid-template-columns: 1fr;
  }

  .detail-list > div:last-child {
    grid-column: auto;
  }

  .description-section {
    padding: 18px;
  }
}
</style>
