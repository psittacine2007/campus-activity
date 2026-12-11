<script setup>
import { Search } from 'lucide-vue-next'

defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'search'])
</script>

<template>
  <form class="search-bar" role="search" @submit.prevent="emit('search')">
    <Search :size="24" aria-hidden="true" />
    <label class="sr-only" for="activity-keyword">搜索活动名称</label>
    <input
      id="activity-keyword"
      :value="modelValue"
      type="search"
      placeholder="输入活动名称，例如“人工智能”"
      @input="emit('update:modelValue', $event.target.value)"
    />
    <button type="submit" class="search-submit">搜索活动</button>
  </form>
</template>
