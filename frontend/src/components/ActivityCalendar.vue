<script setup>
import { computed, ref, watch } from 'vue'
import { ChevronLeft, ChevronRight } from 'lucide-vue-next'
import { formatDateTime, statusMeta } from '../utils/activity.js'

const props = defineProps({
  activities: { type: Array, default: () => [] }
})

const WEEKDAYS = ['一', '二', '三', '四', '五', '六', '日']

function monthStart(date) {
  return new Date(date.getFullYear(), date.getMonth(), 1)
}

function parseDate(value) {
  if (!value) return null
  const date = new Date(typeof value === 'string' ? value.replace(' ', 'T') : value)
  return Number.isNaN(date.getTime()) ? null : date
}

function dayKey(date) {
  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0')
  ].join('-')
}

function monthPrefix(date) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
}

const today = new Date()
const todayKey = dayKey(today)
const visibleMonth = ref(monthStart(today))
const selectedDate = ref('')

const eventsByDay = computed(() => {
  const result = new Map()
  props.activities.forEach((activity) => {
    const date = parseDate(activity.startTime)
    if (!date) return
    const key = dayKey(date)
    if (!result.has(key)) result.set(key, [])
    result.get(key).push(activity)
  })
  result.forEach((events) => {
    events.sort((left, right) =>
      String(left.startTime).localeCompare(String(right.startTime))
    )
  })
  return result
})

const monthLabel = computed(() =>
  `${visibleMonth.value.getFullYear()}年${visibleMonth.value.getMonth() + 1}月`
)

const calendarCells = computed(() => {
  const year = visibleMonth.value.getFullYear()
  const month = visibleMonth.value.getMonth()
  const firstWeekday = (new Date(year, month, 1).getDay() + 6) % 7
  const cells = []

const daysInMonth = new Date(year, month + 1, 0).getDate()
  const weekCount = Math.ceil((firstWeekday + daysInMonth) / 7)
  for (let index = 0; index < weekCount * 7; index += 1) {
    const date = new Date(year, month, 1 - firstWeekday + index)
    const key = dayKey(date)
    cells.push({
      key,
      day: date.getDate(),
      year: date.getFullYear(),
      month: date.getMonth(),
      inMonth: date.getMonth() === month,
      isToday: key === todayKey,
      events: eventsByDay.value.get(key) || []
    })
  }
  return cells
})

const selectedDayEvents = computed(() => eventsByDay.value.get(selectedDate.value) || [])
const selectedDayLabel = computed(() => {
  const date = parseDate(selectedDate.value)
  if (!date) return ''
  return new Intl.DateTimeFormat('zh-CN', {
    month: 'long',
    day: 'numeric',
    weekday: 'short'
  }).format(date)
})

function dayAriaLabel(cell) {
  const label = `${cell.year}年${cell.month + 1}月${cell.day}日`
  return cell.events.length ? `${label}，有${cell.events.length}场活动` : `${label}，没有活动`
}

function selectDay(cell) {
  selectedDate.value = cell.key
  if (!cell.inMonth) {
    visibleMonth.value = new Date(cell.year, cell.month, 1)
  }
}

function moveMonth(offset) {
  visibleMonth.value = new Date(
    visibleMonth.value.getFullYear(),
    visibleMonth.value.getMonth() + offset,
    1
  )
}

function backToToday() {
  visibleMonth.value = monthStart(today)
  selectedDate.value = todayKey
}

watch(visibleMonth, (month) => {
  if (!selectedDate.value.startsWith(monthPrefix(month))) {
    selectedDate.value = ''
  }
})
</script>

<template>
  <section class="calendar" aria-label="活动月历">
    <header class="calendar-toolbar">
      <h2>{{ monthLabel }}</h2>
      <div class="calendar-actions">
        <button type="button" class="calendar-nav" aria-label="上个月" @click="moveMonth(-1)">
          <ChevronLeft :size="18" aria-hidden="true" />
        </button>
        <button type="button" class="calendar-today" @click="backToToday">今天</button>
        <button type="button" class="calendar-nav" aria-label="下个月" @click="moveMonth(1)">
          <ChevronRight :size="18" aria-hidden="true" />
        </button>
      </div>
    </header>

    <div class="calendar-weekdays" aria-hidden="true">
      <span v-for="weekday in WEEKDAYS" :key="weekday">{{ weekday }}</span>
    </div>

    <div class="calendar-grid">
      <button
        v-for="cell in calendarCells"
        :key="cell.key"
        type="button"
        class="calendar-day"
        :class="{
          'other-month': !cell.inMonth,
          today: cell.isToday,
          'has-active': cell.events.some((event) => event.status !== 'ended'),
          selected: selectedDate === cell.key
        }"
        :aria-label="dayAriaLabel(cell)"
        :aria-pressed="selectedDate === cell.key"
        @click="selectDay(cell)"
      >
        <span class="day-top">
          <span class="day-number">{{ cell.day }}</span>
          <span v-if="cell.events.length" class="day-count">{{ cell.events.length }} 场</span>
        </span>
        <span class="day-events">
          <span
            v-for="event in cell.events.slice(0, 2)"
            :key="event.id"
            class="calendar-event"
            :class="statusMeta(event.status).className"
          >
            {{ event.title }}
          </span>
          <span v-if="cell.events.length > 2" class="more-events">
            +{{ cell.events.length - 2 }}
          </span>
        </span>
      </button>
    </div>

    <div class="calendar-day-detail">
      <template v-if="selectedDate">
        <h3>{{ selectedDayLabel }}</h3>
        <p v-if="selectedDayEvents.length === 0" class="calendar-empty">当天没有活动安排。</p>
        <ul v-else>
          <li v-for="event in selectedDayEvents" :key="event.id">
            <RouterLink :to="`/activities/${event.id}`" class="calendar-event-link">
              <span class="calendar-event-title">{{ event.title }}</span>
              <span class="calendar-event-meta">
                {{ formatDateTime(event.startTime) }}
                <template v-if="event.location"> · {{ event.location }}</template>
              </span>
            </RouterLink>
          </li>
        </ul>
      </template>
      <p v-else class="calendar-empty">点击日期查看当天的活动安排。</p>
    </div>
  </section>
</template>

<style scoped>
.calendar {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-surface);
  box-shadow: var(--shadow-sm);
}

.calendar-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border);
}

.calendar-toolbar h2 {
  margin: 0;
  color: var(--color-brand);
  font-size: 20px;
}

.calendar-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}

.calendar-nav,
.calendar-today {
  min-width: 44px;
  min-height: 44px;
  border: 1px solid var(--color-brand);
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--color-brand);
  font-weight: 700;
}

.calendar-nav {
  display: grid;
  place-items: center;
  padding: 0;
}

.calendar-today {
  padding: 8px 14px;
}

.calendar-nav:hover,
.calendar-today:hover {
  background: var(--color-brand);
  color: var(--color-surface);
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  background: var(--color-surface);
  color: var(--color-text-muted);
  border-bottom: 1px solid var(--color-border);
}

.calendar-weekdays span {
  padding: 8px 4px;
  font-size: 12px;
  font-weight: 700;
  text-align: center;
}

.calendar-weekdays span:nth-child(6),
.calendar-weekdays span:nth-child(7) {
  color: var(--color-brand);
}

.calendar-weekdays span:nth-child(6),
.calendar-weekdays span:nth-child(7) {
  color: var(--color-brand);
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
}

.calendar-day {
  min-width: 0;
  min-height: 78px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 6px 8px;
  border: 0;
  border-right: 1px solid var(--color-border);
  border-bottom: 1px solid var(--color-border);
  background: transparent;
  color: var(--color-text);
  text-align: left;
  transition: background-color 160ms ease-out;
}

.calendar-day:nth-child(7n) {
  border-right: 0;
}

.calendar-day:hover {
  background: var(--primitive-gray-50);
}

.calendar-day.other-month {
  background: var(--primitive-gray-50);
  color: var(--color-text-muted);
}

.calendar-day.has-active {
  background: color-mix(in oklab, var(--color-accent) 16%, white);
}

.calendar-day.has-active:hover {
  background: color-mix(in oklab, var(--color-accent) 26%, white);
}

.calendar-day.other-month.has-active {
  background: color-mix(in oklab, var(--color-accent) 8%, white);
}
.calendar-day.has-active {
  background: color-mix(in oklab, var(--color-accent) 16%, white);
}

.calendar-day.has-active:hover {
  background: color-mix(in oklab, var(--color-accent) 26%, white);
}

.calendar-day.other-month.has-active {
  background: color-mix(in oklab, var(--color-accent) 8%, white);
}
.calendar-day.selected,
.calendar-day.selected.has-active {
  background: color-mix(in oklab, var(--color-accent) 18%, white);
  box-shadow: inset 0 0 0 2px var(--color-brand);
}

.calendar-day.today .day-number {
  background: var(--color-brand);
  color: var(--color-surface);
}

.day-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 4px;
}

.day-number {
  width: 28px;
  height: 28px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  font-size: 13px;
  font-weight: 800;
}

.day-count {
  padding: 1px 6px;
  border-radius: 999px;
  background: color-mix(in oklab, var(--color-accent) 40%, white);
  color: var(--color-brand);
  font-size: 10px;
  font-weight: 800;
  white-space: nowrap;
}

.calendar-day:not(.has-active) .day-count {
  background: color-mix(in oklab, var(--color-border) 55%, white);
  color: var(--color-text-muted);
}
.day-events {
  display: grid;
  gap: 4px;
  min-width: 0;
}

.calendar-event {
  display: block;
  padding: 2px 6px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  font-size: 11px;
  font-weight: 750;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.more-events {
  color: var(--color-text-muted);
  font-size: 11px;
  font-weight: 700;
}

.calendar-day-detail {
  padding: 14px 16px;
  border-top: 1px solid var(--color-border);
}

.calendar-day-detail h3 {
  margin: 0 0 10px;
  color: var(--color-brand);
  font-size: 18px;
}

.calendar-day-detail ul {
  display: grid;
  gap: 8px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.calendar-event-link {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  justify-content: space-between;
  gap: 4px 12px;
  padding: 10px 12px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  transition: border-color 160ms ease-out, background-color 160ms ease-out;
}

.calendar-event-link:hover {
  border-color: var(--color-brand);
  background: var(--primitive-gray-50);
}

.calendar-event-title {
  color: var(--color-brand);
  font-weight: 750;
}

.calendar-event-meta {
  color: var(--color-text-muted);
  font-size: 13px;
}

.calendar-empty {
  margin: 0;
  color: var(--color-text-muted);
  font-size: 14px;
}

@media (max-width: 720px) {
  .calendar-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border);
}

  .calendar-toolbar h2 {
  margin: 0;
  color: var(--color-brand);
  font-size: 20px;
}

  .calendar-day {
  min-width: 0;
  min-height: 78px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 6px 8px;
  border: 0;
  border-right: 1px solid var(--color-border);
  border-bottom: 1px solid var(--color-border);
  background: transparent;
  color: var(--color-text);
  text-align: left;
  transition: background-color 160ms ease-out;
}

  .day-count {
  padding: 1px 6px;
  border-radius: 999px;
  background: color-mix(in oklab, var(--color-accent) 40%, white);
  color: var(--color-brand);
  font-size: 10px;
  font-weight: 800;
  white-space: nowrap;
}

  .calendar-day:not(.has-active) .day-count {
  background: color-mix(in oklab, var(--color-border) 55%, white);
  color: var(--color-text-muted);
}
.day-events {
    display: none;
  }
}
</style>
