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

export function uploadActivityCover(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/admin/activities/upload', formData)
}
