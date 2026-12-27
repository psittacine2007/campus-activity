import request from './request.js'

export function getNotifications() {
  return request.get('/users/me/notifications')
}

export function getUnreadNotificationCount() {
  return request.get('/users/me/notifications/unread-count')
}

export function markNotificationRead(id) {
  return request.put(`/users/me/notifications/${id}/read`)
}

export function markAllNotificationsRead() {
  return request.put('/users/me/notifications/read-all')
}
