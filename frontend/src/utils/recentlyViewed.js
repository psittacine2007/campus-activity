const STORAGE_KEY = 'campus-recently-viewed'
const MAX_ITEMS = 6

function isUsable(activity) {
  return activity
    && activity.id != null
    && typeof activity.title === 'string'
    && activity.title.trim()
}

export function loadRecentlyViewed() {
  try {
    const parsed = JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]')
    if (!Array.isArray(parsed)) return []
    return parsed.filter(isUsable).slice(0, MAX_ITEMS)
  } catch {
    return []
  }
}

export function rememberActivity(activity) {
  if (!isUsable(activity)) return
  const record = {
    id: activity.id,
    title: activity.title,
    category: activity.category,
    image: activity.image,
    startTime: activity.startTime,
    location: activity.location
  }
  const next = [
    record,
    ...loadRecentlyViewed().filter((item) => String(item.id) !== String(record.id))
  ].slice(0, MAX_ITEMS)
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next))
  } catch {
    // localStorage 不可用时不影响详情页本身。
  }
}

export function clearRecentlyViewed() {
  try {
    localStorage.removeItem(STORAGE_KEY)
  } catch {
    // 忽略存储不可用的情况。
  }
}
