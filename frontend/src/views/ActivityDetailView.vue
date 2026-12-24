<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Building2, CalendarClock, CheckCircle2, Clock3, MapPin, UserRound } from 'lucide-vue-next'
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
  return myActivities.find((item) => {
    if (String(item.id) === String(currentActivity.id)) return false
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
        <p>{{ activity.organizer }}</p>
      </section>

      <div class="detail-layout">
        <div class="detail-image-wrap">
          <img :src="activity.image" :alt="`${activity.title}活动配图`" class="detail-image" />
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
