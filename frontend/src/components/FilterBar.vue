<script setup>
import { CATEGORY_OPTIONS, COLLEGE_OPTIONS, STATUS_OPTIONS } from '../utils/activity.js'

defineProps({
  category: { type: String, default: '' },
  status: { type: String, default: '' },
  college: { type: String, default: '' },
  sort: { type: String, default: 'time' }
})

const emit = defineEmits(['update:category', 'update:status', 'update:college', 'update:sort', 'change'])

function update(field, event) {
  emit(`update:${field}`, event.target.value)
  emit('change')
}
</script>

<template>
  <div class="filter-bar" aria-label="活动筛选条件">
    <div class="filter-field">
      <label for="filter-category">活动类别</label>
      <select id="filter-category" :value="category" @change="update('category', $event)">
        <option value="">全部类别</option>
        <option v-for="item in CATEGORY_OPTIONS" :key="item" :value="item">{{ item }}</option>
      </select>
    </div>
    <div class="filter-field">
      <label for="filter-status">活动状态</label>
      <select id="filter-status" :value="status" @change="update('status', $event)">
        <option v-for="item in STATUS_OPTIONS" :key="item.value" :value="item.value">{{ item.label }}</option>
      </select>
    </div>
    <div class="filter-field">
      <label for="filter-college">主办学院</label>
      <select id="filter-college" :value="college" @change="update('college', $event)">
        <option value="">全部学院</option>
        <option v-for="item in COLLEGE_OPTIONS" :key="item" :value="item">{{ item }}</option>
      </select>
    </div>
    <div class="filter-field">
      <label for="filter-sort">排序方式</label>
      <select id="filter-sort" :value="sort" @change="update('sort', $event)">
        <option value="time">开始时间从早到晚</option>
        <option value="hot">报名人数从多到少</option>
      </select>
    </div>
  </div>
</template>
