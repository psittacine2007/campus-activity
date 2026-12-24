import { onMounted, onUnmounted } from 'vue'

/**
 * 页面可见时自动调用回调：定时刷新、切回标签页或窗口重新获得焦点时立即刷新。
 * 用于让活动状态（即将开始 / 进行中 / 已结束）随时间自动更新。
 */
export function useAutoRefresh(callback, interval = 60000) {
  let timer = null
  let lastRun = 0

  function run() {
    if (document.visibilityState !== 'visible') return
    const now = Date.now()
    if (now - lastRun < 1500) return
    lastRun = now
    callback()
  }

  onMounted(() => {
    timer = window.setInterval(run, interval)
    document.addEventListener('visibilitychange', run)
    window.addEventListener('focus', run)
  })

  onUnmounted(() => {
    if (timer) window.clearInterval(timer)
    document.removeEventListener('visibilitychange', run)
    window.removeEventListener('focus', run)
  })
}
