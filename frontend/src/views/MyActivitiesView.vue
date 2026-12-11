<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { cancelActivity, getMyActivities } from '../api/activity.js'
import { STATUS_OPTIONS } from '../utils/activity.js'
import ActivityCard from '../components/ActivityCard.vue'
import EmptyState from '../components/EmptyState.vue'
import LoadingState from '../components/LoadingState.vue'

const router = useRouter()
const activities = ref([])
const selectedStatus = ref('')
const loading = ref(true)
const errorMessage = ref('')
const actionMessage = ref('')
const cancellingId = ref(null)

async function loadMyActivities() {
  loading.value = true
  errorMessage.value = ''
  try {
    activities.value = await getMyActivities(selectedStatus.value)
  } catch (error) {
    errorMessage.value = error.userMessage || '我的活动加载失败'
    if (error.httpStatus === 401) {
      router.push({ name: 'login', query: { redirect: '/my-activities' } })
    }
  } finally {
    loading.value = false
  }
}

async function handleCancel(id) {
  cancellingId.value = id
  actionMessage.value = ''
  errorMessage.value = ''
  try {
    await cancelActivity(id)
    activities.value = activities.value.filter((item) => item.id !== id)
    actionMessage.value = '已取消参加，首页和详情页的参加状态也已同步更新。'
  } catch (error) {
    errorMessage.value = error.userMessage || '取消失败，请稍后重试'
  } finally {
    cancellingId.value = null
  }
}

function goBrowse() {
  router.push('/activities')
}

onMounted(loadMyActivities)
watch(selectedStatus, loadMyActivities)
</script>

<template>
  <div class="container page-container">
    <section class="simple-page-heading">
      <div>
        <p class="section-kicker">MY SCHEDULE</p>
        <h1>我的活动</h1>
      </div>
      <p>这里只显示当前账号已报名的活动。取消参加后，列表与活动详情会同步更新。</p>
    </section>

    <div class="status-tabs" role="group" aria-label="按活动状态筛选">
      <button
        v-for="item in STATUS_OPTIONS"
        :key="item.value"
        type="button"
        :class="{ active: selectedStatus === item.value }"
        :aria-pressed="selectedStatus === item.value"
        @click="selectedStatus = item.value"
      >
        {{ item.label }}
      </button>
    </div>

    <p v-if="actionMessage" class="success-message page-message" role="status">{{ actionMessage }}</p>
    <p v-if="errorMessage" class="error-message page-message" role="alert">{{ errorMessage }}</p>

    <LoadingState v-if="loading" :cards="3" />

    <EmptyState
      v-else-if="activities.length === 0"
      :title="selectedStatus ? '该状态下暂无已参加活动' : '暂未参加活动'"
      :description="selectedStatus ? '可以切换到其他状态查看。' : '去活动首页看看，找到感兴趣的校园活动吧。'"
      :action-text="selectedStatus ? '查看全部已参加活动' : '去浏览活动'"
      @action="selectedStatus ? (selectedStatus = '') : goBrowse()"
    />

    <section v-else class="activity-grid my-activity-grid" aria-label="我参加的活动">
      <ActivityCard
        v-for="activity in activities"
        :key="activity.id"
        :activity="activity"
        show-cancel
        :cancelling="cancellingId === activity.id"
        @cancel="handleCancel"
      />
    </section>
  </div>
</template>
