<script setup>
import { CalendarX2 } from 'lucide-vue-next'

defineProps({
  title: { type: String, default: '暂时没有活动' },
  description: { type: String, default: '可以调整搜索条件后再试试。' },
  actionText: { type: String, default: '' }
})
const emit = defineEmits(['action'])
</script>

<template>
  <section class="empty-state" aria-live="polite">
    <CalendarX2 :size="42" aria-hidden="true" />
    <h2>{{ title }}</h2>
    <p>{{ description }}</p>
    <button v-if="actionText" type="button" class="button button-primary" @click="emit('action')">
      {{ actionText }}
    </button>
  </section>
</template>
