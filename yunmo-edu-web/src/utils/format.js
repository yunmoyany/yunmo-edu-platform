export const GENDER_OPTIONS = [
  { value: 1, label: '男' },
  { value: 2, label: '女' }
]

export const JOB_OPTIONS = [
  { value: 1, label: '班主任' },
  { value: 2, label: '讲师' },
  { value: 3, label: '学工主管' },
  { value: 4, label: '教研主管' },
  { value: 5, label: '咨询师' }
]

export const DEGREE_OPTIONS = [
  { value: 1, label: '初中' },
  { value: 2, label: '高中' },
  { value: 3, label: '大专' },
  { value: 4, label: '本科' },
  { value: 5, label: '硕士' },
  { value: 6, label: '博士' }
]

export const SUBJECT_OPTIONS = [
  { value: 1, label: 'Java 全栈工程' },
  { value: 2, label: '前端架构与工程化' },
  { value: 3, label: '大数据与实时计算' },
  { value: 4, label: 'Python 与 AI 应用' },
  { value: 5, label: 'Go 云原生开发' },
  { value: 6, label: '软件测试与自动化' }
]

export const COLLEGE_OPTIONS = [
  { value: 1, label: '是（院校学员）' },
  { value: 0, label: '否（社会学员）' }
]

export function getGenderLabel(val) {
  return GENDER_OPTIONS.find((item) => item.value === Number(val))?.label || '-'
}

export function getJobLabel(val) {
  return JOB_OPTIONS.find((item) => item.value === Number(val))?.label || '其他'
}

export function getDegreeLabel(val) {
  return DEGREE_OPTIONS.find((item) => item.value === Number(val))?.label || '-'
}

export function getSubjectLabel(val) {
  return SUBJECT_OPTIONS.find((item) => item.value === Number(val))?.label || `学科 #${val ?? '-'}`
}

export function getClazzStatusVariant(status) {
  if (status === '已开班' || status === '在读中') return 'success'
  if (status === '未开班') return 'warning'
  if (status === '已结课') return 'neutral'
  return 'brand'
}

export function formatDateTime(value) {
  if (!value) return '-'
  const str = String(value).replace('T', ' ')
  return str.length > 19 ? str.slice(0, 19) : str
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}

export function formatCurrency(value) {
  if (value === null || value === undefined || value === '') return '-'
  return `¥${Number(value).toLocaleString('zh-CN')}`
}

export function getInitials(name) {
  if (!name) return 'YM'
  const trimmed = String(name).trim()
  return trimmed.length <= 2 ? trimmed : trimmed.slice(-2)
}

export function shortClassName(fullName) {
  if (!fullName) return '-'
  const parts = String(fullName).split('.')
  return parts[parts.length - 1]
}
