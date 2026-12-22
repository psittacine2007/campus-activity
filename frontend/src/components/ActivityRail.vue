<script setup>
import { CalendarClock, MapPin, Sparkles } from 'lucide-vue-next'
import { formatDateTime } from '../utils/activity.js'

defineProps({
  activities: { type: Array, default: () => [] }
})
</script>

<template>
  <ul class="activity-rail">
    <li v-for="activity in activities" :key="activity.id" class="rail-item">
      <RouterLink :to="`/activities/${activity.id}`" class="rail-card">
        <div class="rail-image-wrap">
          <img
            v-if="activity.image"
            :src="activity.image"
            :alt="`${activity.title}活动配图`"
            class="rail-image"
            loading="lazy"
          />
          <div v-else class="rail-image-placeholder">活动</div>
          <span class="rail-category">{{ activity.category || '校园活动' }}</span>
        </div>

        <div class="rail-body">
          <h3>{{ activity.title }}</h3>
          <p class="rail-meta">
            <CalendarClock :size="15" aria-hidden="true" />
            {{ formatDateTime(activity.startTime) }}
          </p>
          <p class="rail-meta">
            <MapPin :size="15" aria-hidden="true" />
            {{ activity.location || '地点待定' }}
          </p>
          <p v-if="activity.reason" class="rail-reason">
            <Sparkles :size="14" aria-hidden="true" />
            {{ activity.reason }}
          </p>
        </div>
      </RouterLink>
    </li>
  </ul>
</template>

<style scoped>
.activity-rail {
  display: flex;
  gap: 16px;
  margin: 0;
  padding: 0 0 8px;
  overflow-x: auto;
  list-style: none;
  scroll-snap-type: x proximity;
}

.rail-item {
  flex: 0 0 min(280px, 82vw);
  scroll-snap-align: start;
}

.rail-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-surface);
  box-shadow: var(--shadow-sm);
  transition: background-color 180ms ease-out, box-shadow 180ms ease-out, transform 180ms ease-out;
}

.rail-card:hover {
  background: var(--primitive-gray-50);
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.rail-image-wrap {
  position: relative;
  overflow: hidden;
  background: var(--primitive-gray-50);
  border-bottom: 1px solid var(--color-border);
}

.rail-image,
.rail-image-placeholder {
  width: 100%;
  aspect-ratio: 16 / 9;
}

.rail-image {
  display: block;
  object-fit: contain;
}

.rail-image-placeholder {
  display: grid;
  place-items: center;
  color: var(--color-text-muted);
  font-weight: 700;
}

.rail-category {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 3px 9px;
  border: 1px solid color-mix(in oklab, var(--color-accent) 45%, white);
  border-radius: var(--radius-sm);
  background: color-mix(in oklab, var(--color-accent) 22%, white);
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 800;
  box-shadow: var(--shadow-sm);
}

.rail-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: var(--space-4);
}

.rail-body h3 {
  margin: 0 0 10px;
  color: var(--color-brand);
  font-size: 18px;
  line-height: 1.35;
  letter-spacing: -0.02em;
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.rail-meta {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin: 0 0 4px;
  color: var(--color-text-muted);
  font-size: 13px;
}

.rail-meta svg {
  flex: 0 0 auto;
  margin-top: 3px;
}

.rail-reason {
  display: flex;
  align-items: flex-start;
  gap: 5px;
  margin: auto 0 0;
  padding-top: 10px;
  color: var(--color-brand);
  font-size: 12px;
  font-weight: 700;
}

.rail-reason svg {
  flex: 0 0 auto;
  margin-top: 3px;
}
</style>
