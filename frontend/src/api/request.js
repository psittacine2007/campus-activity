import axios from 'axios'
import router from '../router/index.js'
import { useAuth } from '../stores/auth.js'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => response.data.data,
  (error) => {
    if (error.response?.status === 401) {
      const { logout } = useAuth()
      logout()
      if (router.currentRoute.value.name !== 'login') {
        router.push({
          name: 'login',
          query: { redirect: router.currentRoute.value.fullPath }
        })
      }
    }

    const message = error.response?.data?.message
      || (error.code === 'ECONNABORTED' ? '请求超时，请检查后端是否启动' : '无法连接服务器，请检查网络和后端服务')
    error.userMessage = message
    error.httpStatus = error.response?.status
    return Promise.reject(error)
  }
)

export default request
