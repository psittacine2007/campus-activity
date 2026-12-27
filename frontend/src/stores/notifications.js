import { computed, reactive } from 'vue'
import {
  getNotifications,
  getUnreadNotificationCount,
  markAllNotificationsRead,
  markNotificationRead
} from '../api/notification.js'

const state = reactive({
  items: [],
  unreadCount: 0,
  loading: false,
  loaded: false
})

async function refreshUnreadCount() {
  try {
    state.unreadCount = await getUnreadNotificationCount()
  } catch {
    // 401 由 Axios 拦截器统一处理；其他错误保留当前计数即可。
  }
}

async function loadNotifications() {
  state.loading = true
  try {
    const items = await getNotifications()
    state.items = items
    state.loaded = true
    state.unreadCount = items.filter((item) => !item.isRead).length
  } finally {
    state.loading = false
  }
}

async function markRead(id) {
  const item = state.items.find((entry) => entry.id === id)
  if (item?.isRead) return
  await markNotificationRead(id)
  if (item) {
    item.isRead = true
    state.unreadCount = Math.max(0, state.unreadCount - 1)
  } else {
    await refreshUnreadCount()
  }
}

async function markAllRead() {
  await markAllNotificationsRead()
  state.items.forEach((item) => {
    item.isRead = true
  })
  state.unreadCount = 0
}

function clear() {
  state.items = []
  state.unreadCount = 0
  state.loaded = false
  state.loading = false
}

export function useNotifications() {
  return {
    state,
    unreadCount: computed(() => state.unreadCount),
    loadNotifications,
    refreshUnreadCount,
    markRead,
    markAllRead,
    clear
  }
}
