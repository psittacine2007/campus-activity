export const STATUS_OPTIONS = [
  { value: '', label: '全部状态' },
  { value: 'upcoming', label: '即将开始' },
  { value: 'ongoing', label: '进行中' },
  { value: 'ended', label: '已结束' }
]

export const CATEGORY_OPTIONS = ['学术讲座', '文体活动', '志愿活动', '社团活动']
export const COLLEGE_OPTIONS = [
  '计算机学院', '软件学院', '电子信息学院', '自动化学院',
  '体育学院', '艺术学院', '人文学院', '教育学院',
  '理学院', '环境学院', '生命科学学院', '图书馆'
]

export function statusMeta(status) {
  return {
    upcoming: { label: '即将开始', className: 'status-upcoming' },
    ongoing: { label: '进行中', className: 'status-ongoing' },
    ended: { label: '已结束', className: 'status-ended' }
  }[status] || { label: '状态未知', className: 'status-ended' }
}

function toDate(value) {
  return new Date(value.replace(' ', 'T'))
}

export function formatDateTime(value) {
  if (!value) return '时间待定'
  return new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  }).format(toDate(value))
}

export function formatFullDateTime(value) {
  if (!value) return '时间待定'
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'short',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  }).format(toDate(value))
}
