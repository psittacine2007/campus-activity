import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 局域网演示时，浏览器来源会变成笔记本的 IP。
// 通过 Vite 代理统一转发接口并去掉 Origin，避免后端 CORS 只放行 localhost。
function stripOrigin(proxy) {
  proxy.on('proxyReq', (proxyReq) => {
    proxyReq.removeHeader('origin')
  })
}

const proxy = {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
    configure: stripOrigin
  },
  '/uploads': {
    target: 'http://localhost:8080',
    changeOrigin: true,
    configure: stripOrigin
  }
}

export default defineConfig({
  plugins: [vue()],
  server: {
    host: true,
    allowedHosts: true,
    port: 5173,
    proxy
  },
  preview: {
    host: true,
    port: 4173,
    proxy
  }
})