<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { RotateCcw } from 'lucide-vue-next'
import { getActivities } from '../api/activity.js'
import { useAuth } from '../stores/auth.js'
import ActivityCard from '../components/ActivityCard.vue'
import SearchBar from '../components/SearchBar.vue'
import FilterBar from '../components/FilterBar.vue'
import EmptyState from '../components/EmptyState.vue'
import LoadingState from '../components/LoadingState.vue'

const { auth } = useAuth()
const activities = ref([])
const loading = ref(false)
const errorMessage = ref('')
let requestSequence = 0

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

function resetFilters() {
  Object.assign(filters, {
    keyword: '', category: '', status: '', college: '', sort: 'time'
  })
  loadActivities()
}

onMounted(loadActivities)
watch(() => auth.token, loadActivities)
</script>

<template>
  <div class="container page-container">
    <section class="listing-hero">
      <div>
        <p class="section-kicker">CAMPUS EVENTS</p>
        <h1>发现下一场<br />值得参加的活动</h1>
      </div>
      <p class="hero-description">
        讲座、比赛、志愿服务与社团体验集中在这里。按自己的时间和兴趣筛选，把想去的活动加入个人计划。
      </p>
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

    <div class="result-toolbar">
      <p v-if="!loading && !errorMessage" aria-live="polite">
        共找到 <strong>{{ activities.length }}</strong> 场活动
        <span v-if="activeFilterCount">｜已应用 {{ activeFilterCount }} 个条件</span>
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
