import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'
import './assets/main.css'

createApp(App).use(router).mount('#app')

// 基础 PWA 支持：页面导航始终请求网络，不缓存 HTML，避免旧页面覆盖新功能。
if ('serviceWorker' in navigator && import.meta.env.PROD) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('/sw.js').catch(() => {
      // Service Worker 不可用时不影响课程项目的主要功能。
    })
  })
}
