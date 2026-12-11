import request from './request.js'

function removeEmptyParams(params) {
  return Object.fromEntries(Object.entries(params).filter(([, value]) => value !== '' && value != null))
}

export function getActivities(params = {}) {
  return request.get('/activities', { params: removeEmptyParams(params) })
}

export function getActivityById(id) {
  return request.get(`/activities/${id}`)
}

export function joinActivity(id) {
  return request.post(`/activities/${id}/join`)
}

export function cancelActivity(id) {
  return request.delete(`/activities/${id}/join`)
}

export function getMyActivities(status = '') {
  return request.get('/users/me/activities', { params: removeEmptyParams({ status }) })
}
