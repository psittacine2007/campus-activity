<script setup>
import { ArrowUpRight, Building2, CalendarCheck2, Clock3, ImageOff, MapPin, UserCheck, UsersRound } from 'lucide-vue-next'
import { computed } from 'vue'
import { formatDateTime, statusMeta } from '../utils/activity.js'

const props = defineProps({
  activity: { type: Object, required: true },
  showCancel: { type: Boolean, default: false },
  cancelling: { type: Boolean, default: false }
})

const emit = defineEmits(['cancel'])
const status = computed(() => statusMeta(props.activity.status))
const coverStyle = computed(() =>
  props.activity.image ? { '--activity-cover': `url("${props.activity.image}")` } : {}
)
</script>

<template>
  <article class="activity-card">
    <RouterLink
      :to="`/activities/${activity.id}`"
      class="card-image-link"
      :style="coverStyle"
      tabindex="-1"
      aria-hidden="true"
    >
      <img v-if="activity.image" :src="activity.image" :alt="`${activity.title}活动配图`" class="card-image" />
      <div v-else class="card-image card-image-placeholder">
        <ImageOff :size="28" aria-hidden="true" />
        <span>暂无封面</span>
      </div>
    </RouterLink>
    <div class="card-body">
      <div class="card-labels">
        <span class="category-label">{{ activity.category }}</span>
        <span class="status-badge" :class="status.className">{{ status.label }}</span>
        <span v-if="activity.joined" class="joined-label">
          <UserCheck :size="14" aria-hidden="true" />已参加
        </span>
      </div>
      <h2 class="card-title">
        <RouterLink :to="`/activities/${activity.id}`">{{ activity.title }}</RouterLink>
      </h2>
      <div class="card-meta">
        <span><Clock3 :size="17" aria-hidden="true" />{{ formatDateTime(activity.startTime) }}</span>
        <span><MapPin :size="17" aria-hidden="true" />{{ activity.location }}</span>
        <span><Building2 :size="17" aria-hidden="true" />{{ activity.college }}</span>
        <span><UsersRound :size="17" aria-hidden="true" />{{ activity.joinCount ?? 0 }} 人已报名</span>
        <span v-if="activity.joinedAt"><CalendarCheck2 :size="17" aria-hidden="true" />报名于 {{ formatDateTime(activity.joinedAt) }}</span>
      </div>
      <div class="card-actions">
        <RouterLink :to="`/activities/${activity.id}`" class="detail-link">
          查看详情<ArrowUpRight :size="18" aria-hidden="true" />
        </RouterLink>
        <button
          v-if="showCancel"
          type="button"
          class="button button-small button-outline"
          :disabled="cancelling"
          @click="emit('cancel', activity.id)"
        >
          {{ cancelling ? '取消中…' : '取消参加' }}
        </button>
      </div>
    </div>
  </article>
</template>
