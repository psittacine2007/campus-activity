import request from './request.js'

export function loginRequest({ username, password }) {
  return request.post('/auth/login', { username, password })
}

export function registerRequest(payload) {
  return request.post('/auth/register', payload)
}

export function getMe() {
  return request.get('/users/me')
}

export function updateMe(payload) {
  return request.put('/users/me', payload)
}