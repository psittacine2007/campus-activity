import request from './request.js'

export function getAdminActivities() {
  return request.get('/admin/activities')
}

export function createActivity(payload) {
  return request.post('/admin/activities', payload)
}

export function updateActivity(id, payload) {
  return request.put(`/admin/activities/${id}`, payload)
}

export function deleteActivity(id) {
  return request.delete(`/admin/activities/${id}`)
}
