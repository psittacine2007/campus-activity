<script setup>
import { onMounted, ref } from 'vue'
import { CheckCheck } from 'lucide-vue-next'
import { formatDateTime } from '../utils/activity.js'
import { useNotifications } from '../stores/notifications.js'

const {
  state,
  unreadCount,
  loadNotifications,
  markRead,
  markAllRead
} = useNotifications()

const errorMessage = ref('')
const markingAll = ref(false)

onMounted(async () => {
  try {
    await loadNotifications()
  } catch (error) {
    errorMessage.value = error.userMessage || '通知加载失败，请稍后重试'
  }
})

async function handleMarkRead(item) {
  if (item.isRead) return
  errorMessage.value = ''
  try {
    await markRead(item.id)
  } catch (error) {
    errorMessage.value = error.userMessage || '标记已读失败，请稍后重试'
  }
}

async function handleMarkAllRead() {
  if (markingAll.value || unreadCount.value === 0) return
  markingAll.value = true
  errorMessage.value = ''
  try {
    await markAllRead()
  } catch (error) {
    errorMessage.value = error.userMessage || '全部标记已读失败，请稍后重试'
  } finally {
    markingAll.value = false
  }
}
</script>

<template>
  <div class="container page-container notifications-page">
    <section class="simple-page-heading">
      <div>
        <p class="section-kicker">NOTIFICATIONS</p>
        <h1>消息通知</h1>
      </div>
      <p>管理员调整你报名的活动时间后会在这里通知你；如果产生时间冲突，请自行决定保留哪一项，并取消另一项报名。</p>
    </section>

    <div class="notifications-toolbar">
      <p class="notifications-summary">
        未读 <strong>{{ unreadCount }}</strong> 条
      </p>
      <button
        v-if="unreadCount > 0"
        type="button"
        class="button button-outline button-small"
        :disabled="markingAll"
        @click="handleMarkAllRead"
      >
        <CheckCheck :size="16" aria-hidden="true" />全部标为已读
      </button>
    </div>

    <p v-if="errorMessage" class="error-message page-message" role="alert">
      {{ errorMessage }}
    </p>

    <p v-if="state.loading && state.items.length === 0" class="notifications-loading">
      正在加载通知…
    </p>
    <p v-else-if="state.items.length === 0" class="notifications-empty">
      暂无通知。管理员调整你报名的活动时间后，会在这里提醒你。
    </p>

    <section v-else class="notification-list" aria-label="通知列表">
      <article
        v-for="item in state.items"
        :key="item.id"
        class="notification-card"
        :class="{ unread: !item.isRead }"
      >
        <div class="notification-meta">
          <span
            class="notification-kind"
            :class="{ danger: item.type === 'reschedule_conflict' }"
          >
            {{ item.type === 'reschedule_conflict' ? '时间冲突' : '改期通知' }}
          </span>
          <span class="notification-time">{{ formatDateTime(item.createdAt) }}</span>
        </div>
        <h2>{{ item.title }}</h2>
        <p>{{ item.content }}</p>
        <div class="notification-actions">
          <RouterLink
            v-if="item.activityId"
            :to="`/activities/${item.activityId}`"
            class="button button-primary button-small"
            @click="handleMarkRead(item)"
          >
            查看改期活动
          </RouterLink>
          <RouterLink
            v-if="item.relatedActivityId"
            :to="`/activities/${item.relatedActivityId}`"
            class="button button-outline button-small"
            @click="handleMarkRead(item)"
          >
            查看冲突活动
          </RouterLink>
          <RouterLink
            to="/my-activities"
            class="button button-outline button-small"
            @click="handleMarkRead(item)"
          >
            去我的活动处理
          </RouterLink>
          <button
            v-if="!item.isRead"
            type="button"
            class="text-button notification-read-button"
            @click="handleMarkRead(item)"
          >
            标为已读
          </button>
        </div>
      </article>
    </section>
  </div>
</template>

<style scoped>
.notifications-page {
  padding-bottom: 80px;
}

.notifications-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.notifications-summary {
  margin: 0;
  color: var(--color-text-muted);
}

.notifications-summary strong {
  color: var(--color-brand);
}

.notifications-loading,
.notifications-empty {
  padding: 40px 20px;
  border: 1px dashed var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-surface);
  color: var(--color-text-muted);
  text-align: center;
}

.notification-list {
  display: grid;
  gap: 14px;
}

.notification-card {
  padding: 20px 22px;
  border: 1px solid var(--color-border);
  border-left: 4px solid var(--color-border);
  border-radius: var(--radius-md);
  background: var(--color-surface);
  box-shadow: var(--shadow-sm);
}

.notification-card.unread {
  border-left-color: var(--color-brand);
  background: color-mix(in oklab, var(--color-info) 28%, white);
}

.notification-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.notification-kind {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 2px 9px;
  border-radius: 999px;
  background: var(--color-info);
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 750;
}

.notification-kind.danger {
  background: var(--color-error-bg);
  color: var(--color-error);
}

.notification-time {
  color: var(--color-text-muted);
  font-size: 12px;
}

.notification-card h2 {
  margin: 12px 0 6px;
  color: var(--color-brand);
  font-size: 20px;
}

.notification-card p {
  margin: 0;
  color: var(--color-text);
  line-height: 1.75;
}

.notification-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 16px;
}

.notification-read-button {
  padding: 8px 4px;
}
</style>
