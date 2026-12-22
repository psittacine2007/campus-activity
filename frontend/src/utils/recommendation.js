function increase(map, key, amount = 1) {
  if (!key) return
  map.set(key, (map.get(key) || 0) + amount)
}

function countMap(list, field) {
  const result = new Map()
  list.forEach((item) => increase(result, item?.[field]))
  return result
}

/**
 * 轻量推荐：优先参考已报名活动的类别和主办学院，其次参考最近浏览类别和报名人数。
 * 数据都来自已有接口与 localStorage，不依赖外部服务。
 */
export function buildRecommendations({
  activities,
  joinedActivities = [],
  recentlyViewed = [],
  limit = 3
}) {
  if (!Array.isArray(activities)) return []

  const joined = Array.isArray(joinedActivities) ? joinedActivities : []
  const recent = Array.isArray(recentlyViewed) ? recentlyViewed : []
  const joinedIds = new Set(joined.map((item) => String(item.id)))
  const recentIds = new Set(recent.map((item) => String(item.id)))
  const joinedCategories = countMap(joined, 'category')
  const joinedColleges = countMap(joined, 'college')
  const recentCategories = countMap(recent, 'category')

  const candidates = activities.filter((activity) =>
    activity
      && activity.status === 'upcoming'
      && !joinedIds.has(String(activity.id))
  )
  const freshCandidates = candidates.filter((activity) => !recentIds.has(String(activity.id)))
  const pool = freshCandidates.length > 0 ? freshCandidates : candidates

  return pool
    .map((activity) => {
      const joinCount = Number(activity.joinCount) || 0
      let score = joinCount * 0.1
      let reason = ''

      if (joinedCategories.has(activity.category)) {
        score += 6 * joinedCategories.get(activity.category)
        reason = `你参加过「${activity.category}」类活动`
      } else if (recentCategories.has(activity.category)) {
        score += 3 * recentCategories.get(activity.category)
        reason = `你最近浏览过「${activity.category}」`
      }

      if (joinedColleges.has(activity.college)) {
        score += 2 * joinedColleges.get(activity.college)
        if (!reason) reason = `关注「${activity.college}」的活动`
      }

      return {
        ...activity,
        reason: reason || (joinCount > 0 ? '近期报名热度较高' : '即将开始的新活动'),
        _score: score
      }
    })
    .sort((left, right) =>
      right._score - left._score
      || (Number(right.joinCount) || 0) - (Number(left.joinCount) || 0)
      || String(left.startTime).localeCompare(String(right.startTime))
    )
    .slice(0, limit)
    .map(({ _score, ...activity }) => activity)
}
