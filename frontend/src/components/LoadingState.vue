<script setup>
defineProps({
  text: { type: String, default: '正在加载活动数据…' },
  cards: { type: Number, default: 3 }
})
</script>

<template>
  <div class="loading-wrap" role="status" aria-live="polite">
    <span class="sr-only">{{ text }}</span>
    <div class="loading-grid" aria-hidden="true">
      <div v-for="item in cards" :key="item" class="skeleton-card">
        <div class="skeleton skeleton-image"></div>
        <div class="skeleton skeleton-line short"></div>
        <div class="skeleton skeleton-line title"></div>
        <div class="skeleton skeleton-line"></div>
      </div>
    </div>
    <p class="loading-text">{{ text }}</p>
  </div>
</template>
