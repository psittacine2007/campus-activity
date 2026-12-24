<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { RotateCcw, X } from 'lucide-vue-next'
import { getActivities, getMyActivities } from '../api/activity.js'
import { useAuth } from '../stores/auth.js'
import ActivityCard from '../components/ActivityCard.vue'
import ActivityRail from '../components/ActivityRail.vue'
import SearchBar from '../components/SearchBar.vue'
import FilterBar from '../components/FilterBar.vue'
import EmptyState from '../components/EmptyState.vue'
import LoadingState from '../components/LoadingState.vue'
import { clearRecentlyViewed, loadRecentlyViewed } from '../utils/recentlyViewed.js'
import { buildRecommendations } from '../utils/recommendation.js'
import { useAutoRefresh } from '../utils/autoRefresh.js'

const { auth } = useAuth()
const activities = ref([])
const loading = ref(false)
const errorMessage = ref('')
let requestSequence = 0
const recentlyViewed = ref(loadRecentlyViewed())
const recommendations = ref([])
const recommendationTitle = ref('猜你喜欢')
let recommendationSequence = 0

const filters = reactive({
  keyword: '',
  category: '',
  status: '',
  college: '',
  sort: 'time'
})

const activeFilterCount = computed(() => {
  return [filters.keyword, filters.category, filters.status, filters.college].filter(Boolean).length
})

const recommendationKicker = computed(() =>
  recommendationTitle.value === '猜你喜欢' ? 'FOR YOU' : 'TRENDING NOW'
)

async function loadActivities() {
  const currentRequest = ++requestSequence
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await getActivities(filters)
    if (currentRequest === requestSequence) {
      activities.value = data
    }
  } catch (error) {
    if (currentRequest === requestSequence) {
      errorMessage.value = error.userMessage || '活动加载失败，请稍后重试'
    }
  } finally {
    if (currentRequest === requestSequence) {
      loading.value = false
    }
  }
}

async function refreshActivities() {
  if (loading.value) return
  const currentRequest = ++requestSequence
  try {
    const data = await getActivities(filters)
    if (currentRequest === requestSequence) {
      activities.value = data
    }
  } catch {
    // 自动刷新失败时保留当前列表，避免打断用户。
  }
}

async function loadRecommendations() {
  const currentRequest = ++recommendationSequence
  const recent = loadRecentlyViewed()
  try {
    const [upcomingActivities, joinedActivities] = await Promise.all([
      getActivities({ status: 'upcoming' }),
      auth.token ? getMyActivities('') : Promise.resolve([])
    ])
    if (currentRequest !== recommendationSequence) return
    recommendations.value = buildRecommendations({
      activities: upcomingActivities,
      joinedActivities,
      recentlyViewed: recent,
      limit: 3
    })
    recommendationTitle.value = joinedActivities.length || recent.length ? '猜你喜欢' : '近期热门'
  } catch {
    if (currentRequest === recommendationSequence) recommendations.value = []
  }
}

function clearRecent() {
  clearRecentlyViewed()
  recentlyViewed.value = []
  loadRecommendations()
}

function resetFilters() {
  Object.assign(filters, {
    keyword: '', category: '', status: '', college: '', sort: 'time'
  })
  loadActivities()
}

onMounted(() => {
  recentlyViewed.value = loadRecentlyViewed()
  loadActivities()
  loadRecommendations()
})

watch(() => auth.token, () => {
  recentlyViewed.value = loadRecentlyViewed()
  loadActivities()
  loadRecommendations()
})

useAutoRefresh(() => {
  refreshActivities()
  loadRecommendations()
})
</script>

<template>
  <div class="container page-container">
        <section class="listing-hero">
      <div class="hero-copy">
        <p class="section-kicker"><span class="kicker-mark" aria-hidden="true"></span>CAMPUS EVENTS</p>
        <h1>发现下一场<br /><span class="title-mark">值得参加</span>的活动</h1>
      </div>
      <div class="hero-aside">
        <p class="hero-side-label">ABOUT</p>
        <p class="hero-description">
          讲座、比赛、志愿服务与社团体验集中在这里。按自己的时间和兴趣筛选，把想去的活动加入个人计划。
        </p>
      </div>
      <span class="hero-deco hero-deco-a" aria-hidden="true"></span>
      <span class="hero-deco hero-deco-b" aria-hidden="true"></span>
      <span class="hero-deco hero-deco-c" aria-hidden="true"></span>
      <span class="hero-deco hero-deco-d" aria-hidden="true"></span>
    </section>

    <section class="search-section" aria-label="搜索活动">
      <SearchBar v-model="filters.keyword" @search="loadActivities" />
      <FilterBar
        v-model:category="filters.category"
        v-model:status="filters.status"
        v-model:college="filters.college"
        v-model:sort="filters.sort"
        @change="loadActivities"
      />
    </section>

    <section
      v-if="recentlyViewed.length && !activeFilterCount"
      class="personal-section"
      aria-labelledby="recent-viewed-heading"
    >
      <div class="personal-heading">
        <div>
          <p class="section-kicker">RECENTLY VIEWED</p>
          <h2 id="recent-viewed-heading">最近浏览</h2>
        </div>
        <button type="button" class="text-button" @click="clearRecent">
          <X :size="16" aria-hidden="true" />清空
        </button>
      </div>
      <ActivityRail :activities="recentlyViewed" />
    </section>

    <section
      v-if="recommendations.length && !activeFilterCount"
      class="personal-section"
      aria-labelledby="recommendation-heading"
    >
      <div class="personal-heading">
        <div>
          <p class="section-kicker">{{ recommendationKicker }}</p>
          <h2 id="recommendation-heading">{{ recommendationTitle }}</h2>
        </div>
      </div>
      <ActivityRail :activities="recommendations" />
    </section>

    <div class="result-toolbar">
      <p v-if="!loading && !errorMessage" aria-live="polite">
        共找到 <strong>{{ activities.length }}</strong> 场活动
        <span v-if="activeFilterCount">｜已应用 {{ activeFilterCount }} 个条件</span>
        <span class="auto-refresh-note">状态按当前时间自动更新</span>
      </p>
      <button type="button" class="text-button reset-button" @click="resetFilters">
        <RotateCcw :size="16" aria-hidden="true" />重置条件
      </button>
    </div>

    <LoadingState v-if="loading" :cards="6" />

    <section v-else-if="errorMessage" class="error-state" role="alert">
      <h2>暂时无法加载活动</h2>
      <p>{{ errorMessage }}</p>
      <button type="button" class="button button-primary" @click="loadActivities">重新加载</button>
    </section>

    <EmptyState
      v-else-if="activities.length === 0"
      title="没有找到匹配的活动"
      description="试试减少筛选条件，或搜索其他活动名称。"
      action-text="清除筛选"
      @action="resetFilters"
    />

    <section v-else class="activity-grid" aria-label="活动列表">
      <ActivityCard
        v-for="(activity, index) in activities"
        :key="activity.id"
        :activity="activity"
        :class="{ featured: index === 0 && activities.length > 2 }"
      />
    </section>
  </div>
</template>

<style scoped>

.listing-hero {
  position: relative;
  isolation: isolate;
}

.hero-copy,
.hero-aside {
  position: relative;
  z-index: 1;
}

.kicker-mark {
  display: inline-block;
  width: 10px;
  height: 10px;
  margin-right: 8px;
  background: var(--color-accent);
  vertical-align: 1px;
}

.title-mark {
  padding: 0 4px;
  background: linear-gradient(transparent 58%, var(--color-accent) 58%);
}

.hero-aside {
  align-self: end;
  padding-left: 16px;
  border-left: 3px solid var(--color-accent);
}

.hero-side-label {
  margin: 0 0 8px;
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.16em;
}

.hero-aside .hero-description {
  margin-bottom: 0;
}

.hero-deco {
  position: absolute;
  z-index: -1;
  pointer-events: none;
}

.hero-deco-a {
  top: -14px;
  right: 37%;
  width: 76px;
  height: 76px;
  border: 2px solid var(--primitive-blue);
  border-radius: var(--radius-sm);
  transform: rotate(9deg);
  opacity: 0.65;
}

.hero-deco-b {
  top: 62px;
  right: 34%;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--color-info);
  opacity: 0.9;
}

.hero-deco-c {
  top: 16px;
  right: 32%;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: color-mix(in oklab, var(--color-accent) 85%, white);
  transform: rotate(-12deg);
  opacity: 0.9;
}

.hero-deco-d {
  top: 88px;
  right: 32%;
  width: 16px;
  height: 16px;
}

.hero-deco-d::before,
.hero-deco-d::after {
  content: "";
  position: absolute;
  border-radius: 999px;
  background: var(--color-coral);
}

.hero-deco-d::before {
  top: 0;
  left: 50%;
  width: 4px;
  height: 100%;
  transform: translateX(-50%);
}

.hero-deco-d::after {
  top: 50%;
  left: 0;
  width: 100%;
  height: 4px;
  transform: translateY(-50%);
}

.personal-section {
  margin-top: 36px;
  margin-bottom: 40px;
}

.personal-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.personal-heading .section-kicker {
  margin-bottom: 6px;
}

.personal-heading h2 {
  margin: 0;
  color: var(--color-brand);
  font-size: 26px;
}

.auto-refresh-note {
  margin-left: 10px;
  padding-left: 10px;
  border-left: 1px solid var(--color-border);
  font-size: 12px;
}

@media (max-width: 720px) {
  .hero-deco {
    display: none;
  }

  .hero-aside {
    padding-left: 0;
    border-left: 0;
  }
}
</style>
