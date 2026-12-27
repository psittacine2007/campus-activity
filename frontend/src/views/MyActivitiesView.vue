<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, CalendarDays, Info, List as ListIcon } from 'lucide-vue-next'
import { cancelActivity, getMyActivities } from '../api/activity.js'
import { STATUS_OPTIONS } from '../utils/activity.js'
import { useAutoRefresh } from '../utils/autoRefresh.js'
import { useNotifications } from '../stores/notifications.js'
import ActivityCard from '../components/ActivityCard.vue'
import ActivityCalendar from '../components/ActivityCalendar.vue'
import EmptyState from '../components/EmptyState.vue'
import LoadingState from '../components/LoadingState.vue'

const router = useRouter()
const { unreadCount } = useNotifications()
const activities = ref([])
const selectedStatus = ref('')
const loading = ref(true)
const errorMessage = ref('')
const actionMessage = ref('')
const cancellingId = ref(null)
const viewMode = ref('list')

async function loadMyActivities() {
  loading.value = true
  errorMessage.value = ''
  try {
    activities.value = await getMyActivities(selectedStatus.value)
  } catch (error) {
    errorMessage.value = error.userMessage || '我的活动加载失败'
    if (error.httpStatus === 401) {
      router.push({ name: 'login', query: { redirect: '/my-activities' } })
    }
  } finally {
    loading.value = false
  }
}

async function refreshMyActivities() {
  if (loading.value || cancellingId.value) return
  const status = selectedStatus.value
  try {
    const data = await getMyActivities(status)
    if (status === selectedStatus.value) {
      activities.value = data
    }
  } catch (error) {
    if (error.httpStatus === 401) {
      router.push({ name: 'login', query: { redirect: '/my-activities' } })
    }
  }
}

async function handleCancel(id) {
  cancellingId.value = id
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    await cancelActivity(id)
    activities.value = activities.value.filter((item) => item.id !== id)
    actionMessage.value = '已取消参加，首页和详情页的参加状态也已同步更新。'
  } catch (error) {
    errorMessage.value = error.userMessage || '取消失败，请稍后重试'
  } finally {
    cancellingId.value = null
  }
}

function goBrowse() {
  router.push('/activities')
}

onMounted(loadMyActivities)
watch(selectedStatus, loadMyActivities)
useAutoRefresh(refreshMyActivities)
</script>

<template>
  <div class="container page-container my-activities-page">
    <section class="simple-page-heading">
      <div>
        <p class="section-kicker">MY SCHEDULE</p>
        <h1>我的活动</h1>
      </div>
      <div class="schedule-note">
        <Info :size="17" aria-hidden="true" />
        <p>这里只显示当前账号已报名的活动。取消参加后，列表与活动详情会同步更新；活动状态会按当前时间自动更新。</p>
      </div>
    </section>

    <div v-if="unreadCount > 0" class="notification-banner">
      <div class="notification-banner-copy">
        <Bell :size="20" aria-hidden="true" />
        <div>
          <strong>你有 {{ unreadCount }} 条未读通知</strong>
          <span>可能是活动改期或时间冲突提醒，请及时查看。</span>
        </div>
      </div>
      <RouterLink to="/notifications" class="button button-small button-outline">
        查看通知
      </RouterLink>
    </div>

    <div class="activities-toolbar">
      <div class="status-tabs" role="group" aria-label="按活动状态筛选">
        <button
          v-for="item in STATUS_OPTIONS"
          :key="item.value"
          type="button"
          :class="{ active: selectedStatus === item.value }"
          :aria-pressed="selectedStatus === item.value"
          @click="selectedStatus = item.value"
        >
          {{ item.label }}
        </button>
      </div>

      <div class="view-switch" role="group" aria-label="我的活动视图切换">
        <button
          type="button"
          :class="{ active: viewMode === 'list' }"
          :aria-pressed="viewMode === 'list'"
          @click="viewMode = 'list'"
        >
          <ListIcon :size="16" aria-hidden="true" />列表
        </button>
        <button
          type="button"
          :class="{ active: viewMode === 'calendar' }"
          :aria-pressed="viewMode === 'calendar'"
          @click="viewMode = 'calendar'"
        >
          <CalendarDays :size="16" aria-hidden="true" />月历
        </button>
      </div>
    </div>

    <p v-if="actionMessage" class="success-message page-message" role="status">{{ actionMessage }}</p>
    <p v-if="errorMessage" class="error-message page-message" role="alert">{{ errorMessage }}</p>

    <LoadingState v-if="loading" :cards="3" />

    <EmptyState
      v-else-if="activities.length === 0"
      :title="selectedStatus ? '该状态下暂无已参加活动' : '暂未参加活动'"
      :description="selectedStatus ? '可以切换到其他状态查看。' : '去活动首页看看，找到感兴趣的校园活动吧。'"
      :action-text="selectedStatus ? '查看全部已参加活动' : '去浏览活动'"
      @action="selectedStatus ? (selectedStatus = '') : goBrowse()"
    />

    <ActivityCalendar
      v-else-if="viewMode === 'calendar'"
      :activities="activities"
    />

    <section v-else class="activity-grid my-activity-grid" aria-label="我参加的活动">
      <ActivityCard
        v-for="activity in activities"
        :key="activity.id"
        :activity="activity"
        show-cancel
        :cancelling="cancellingId === activity.id"
        @cancel="handleCancel"
      />
    </section>
  </div>
</template>

<style scoped>
.notification-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 20px;
  padding: 14px 18px;
  border: 1px solid color-mix(in oklab, var(--color-brand) 25%, var(--color-border));
  border-left: 4px solid var(--color-brand);
  border-radius: var(--radius-md);
  background: color-mix(in oklab, var(--color-info) 32%, white);
}

.notification-banner-copy {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  color: var(--color-brand);
}

.notification-banner-copy div {
  display: grid;
  gap: 2px;
}

.notification-banner-copy span {
  color: var(--color-text-muted);
  font-size: 13px;
}

.my-activities-page {
  padding-block: 32px 56px;
}

.my-activities-page .simple-page-heading {
  margin-bottom: 20px;
}

.my-activities-page .simple-page-heading h1 {
  font-size: clamp(32px, 3.6vw, 44px);
}
.schedule-note {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 46ch;
  padding: 14px 16px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-surface);
  box-shadow: var(--shadow-sm);
  color: var(--color-text-muted);
  font-size: 14px;
  line-height: 1.7;
}

.schedule-note svg {
  flex: 0 0 auto;
  margin-top: 3px;
  color: var(--color-brand);
}

.schedule-note p {
  margin: 0;
}
.activities-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 28px;
}

.activities-toolbar .status-tabs {
  margin-bottom: 0;
}

.view-switch {
  display: inline-flex;
  gap: 0;
  padding: 3px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: var(--color-surface);
}

.view-switch button {
  min-height: 38px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border: 0;
  border-radius: calc(var(--radius-sm) - 2px);
  background: transparent;
  color: var(--color-text-muted);
  font-weight: 700;
  transition: background-color 180ms ease-out, color 180ms ease-out;
}

.view-switch button:hover {
  color: var(--color-brand);
  background: var(--primitive-gray-50);
}

.view-switch button.active {
  background: var(--color-brand);
  color: var(--color-surface);
}
</style>
