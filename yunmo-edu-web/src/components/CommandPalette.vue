<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="open"
        class="cmd-backdrop"
        role="dialog"
        aria-modal="true"
        aria-label="全局命令与快速搜索"
        @click.self="$emit('close')"
      >
        <div class="cmd-panel">
          <div class="cmd-input-row">
            <Search :size="17" class="cmd-search-icon" />
            <input
              ref="inputRef"
              v-model="keyword"
              type="text"
              class="cmd-input"
              placeholder="搜索页面、班级、员工姓名..."
              @keydown.down.prevent="move(1)"
              @keydown.up.prevent="move(-1)"
              @keydown.enter.prevent="selectActive"
              @keydown.esc.prevent="$emit('close')"
            />
            <kbd class="kbd">ESC</kbd>
          </div>

          <div class="cmd-results">
            <div v-if="loadingData" class="cmd-loading">正在同步索引...</div>
            <template v-else-if="flatItems.length">
              <div v-for="group in groupedResults" :key="group.label" class="cmd-group">
                <div class="cmd-group-title">{{ group.label }}</div>
                <button
                  v-for="item in group.items"
                  :key="item.key"
                  type="button"
                  class="cmd-item"
                  :class="{ active: item.flatIndex === activeIndex }"
                  @mouseenter="activeIndex = item.flatIndex"
                  @click="choose(item)"
                >
                  <component :is="item.icon" :size="15" class="cmd-item-icon" />
                  <div class="cmd-item-main">
                    <span class="cmd-item-title">{{ item.title }}</span>
                    <span v-if="item.subtitle" class="cmd-item-sub">{{ item.subtitle }}</span>
                  </div>
                  <CornerDownLeft v-if="item.flatIndex === activeIndex" :size="14" class="cmd-enter" />
                </button>
              </div>
            </template>
            <div v-else class="cmd-empty">
              未找到与 “{{ keyword }}” 匹配的页面或业务数据
            </div>
          </div>

          <footer class="cmd-footer">
            <span><kbd class="kbd">↑</kbd><kbd class="kbd">↓</kbd> 选择</span>
            <span><kbd class="kbd">Enter</kbd> 跳转</span>
            <span><kbd class="kbd">Esc</kbd> 关闭</span>
          </footer>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  BarChart3,
  BookOpen,
  Building2,
  CornerDownLeft,
  FileClock,
  GraduationCap,
  LayoutDashboard,
  PieChart,
  Search,
  Users
} from 'lucide-vue-next'
import { listClazzsApi } from '@/api/clazz'
import { listEmpsApi } from '@/api/emp'

const props = defineProps({
  open: { type: Boolean, default: false }
})
const emit = defineEmits(['close'])

const router = useRouter()
const inputRef = ref(null)
const keyword = ref('')
const activeIndex = ref(0)
const loadingData = ref(false)
const emps = ref([])
const clazzs = ref([])

const pageItems = [
  { key: 'p-dash', title: '数据工作台', subtitle: '概览核心指标与运营趋势', path: '/dashboard', icon: LayoutDashboard },
  { key: 'p-clazz', title: '班级管理', subtitle: '开班排期、教室与班主任维护', path: '/clazzs', icon: BookOpen },
  { key: 'p-stu', title: '学员管理', subtitle: '学员档案、学历与违纪记分', path: '/students', icon: GraduationCap },
  { key: 'p-dept', title: '部门管理', subtitle: '组织架构与部门信息', path: '/depts', icon: Building2 },
  { key: 'p-emp', title: '员工管理', subtitle: '教职工档案与工作经历', path: '/emps', icon: Users },
  { key: 'p-emp-rep', title: '员工信息统计', subtitle: '职位、性别与部门分布报表', path: '/reports/emp', icon: BarChart3 },
  { key: 'p-stu-rep', title: '学员信息统计', subtitle: '班级规模与学历结构分布', path: '/reports/student', icon: PieChart },
  { key: 'p-logs', title: '操作审计日志', subtitle: 'AOP 接口调用记录与耗时追踪', path: '/logs', icon: FileClock }
]

const groupedResults = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  const groups = []
  let idx = 0

  const matchedPages = pageItems
    .filter((p) => !q || p.title.toLowerCase().includes(q) || p.subtitle.toLowerCase().includes(q))
    .map((p) => ({ ...p, flatIndex: idx++ }))
  if (matchedPages.length) {
    groups.push({ label: '页面导航', items: matchedPages })
  }

  const matchedClazzs = clazzs.value
    .filter((c) => !q || c.name?.toLowerCase().includes(q) || c.room?.toLowerCase().includes(q))
    .slice(0, q ? 6 : 3)
    .map((c) => ({
      key: `c-${c.id}`,
      title: c.name,
      subtitle: `${c.room || '未分配教室'} · 班主任 ${c.masterName || '待指派'}`,
      path: '/clazzs',
      query: { q: c.name },
      icon: BookOpen,
      flatIndex: idx++
    }))
  if (matchedClazzs.length) {
    groups.push({ label: '班级档案', items: matchedClazzs })
  }

  const matchedEmps = emps.value
    .filter((e) => !q || e.name?.toLowerCase().includes(q) || e.username?.toLowerCase().includes(q))
    .slice(0, q ? 6 : 3)
    .map((e) => ({
      key: `e-${e.id}`,
      title: e.name,
      subtitle: `${e.deptName || '未分配部门'} · @${e.username}`,
      path: '/emps',
      query: { q: e.name },
      icon: Users,
      flatIndex: idx++
    }))
  if (matchedEmps.length) {
    groups.push({ label: '员工档案', items: matchedEmps })
  }

  return groups
})

const flatItems = computed(() => groupedResults.value.flatMap((g) => g.items))

watch(keyword, () => {
  activeIndex.value = 0
})

watch(
  () => props.open,
  async (val) => {
    if (!val) return
    keyword.value = ''
    activeIndex.value = 0
    await nextTick()
    inputRef.value?.focus()
    if (!emps.value.length && !clazzs.value.length) {
      loadingData.value = true
      try {
        const [empList, clazzList] = await Promise.all([
          listEmpsApi().catch(() => []),
          listClazzsApi().catch(() => [])
        ])
        emps.value = Array.isArray(empList) ? empList : []
        clazzs.value = Array.isArray(clazzList) ? clazzList : []
      } finally {
        loadingData.value = false
      }
    }
  }
)

function move(step) {
  const len = flatItems.value.length
  if (!len) return
  activeIndex.value = (activeIndex.value + step + len) % len
}

function selectActive() {
  const item = flatItems.value[activeIndex.value]
  if (item) choose(item)
}

function choose(item) {
  emit('close')
  router.push({ path: item.path, query: item.query || {} })
}
</script>

<style scoped>
.cmd-backdrop {
  position: fixed;
  inset: 0;
  z-index: 2500;
  background: rgba(15, 23, 42, 0.44);
  backdrop-filter: blur(2px);
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 11vh 16px 24px;
}
.cmd-panel {
  width: 100%;
  max-width: 560px;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
}
.cmd-input-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  border-bottom: 1px solid var(--border-subtle);
}
.cmd-search-icon {
  color: var(--text-muted);
  flex-shrink: 0;
}
.cmd-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14.5px;
  color: var(--text-primary);
  background: transparent;
}
.cmd-results {
  max-height: 360px;
  overflow-y: auto;
  padding: 8px;
}
.cmd-group + .cmd-group {
  margin-top: 8px;
}
.cmd-group-title {
  padding: 6px 10px 4px;
  font-size: 11.5px;
  font-weight: 600;
  color: var(--text-muted);
}
.cmd-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 10px;
  border-radius: var(--radius-md);
  text-align: left;
  transition: background-color 0.12s ease;
}
.cmd-item.active {
  background: var(--brand-soft);
  color: var(--brand);
}
.cmd-item-icon {
  color: var(--text-secondary);
  flex-shrink: 0;
}
.cmd-item.active .cmd-item-icon {
  color: var(--brand);
}
.cmd-item-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.cmd-item-title {
  font-size: 13.5px;
  font-weight: 500;
  color: var(--text-primary);
}
.cmd-item.active .cmd-item-title {
  color: var(--brand);
}
.cmd-item-sub {
  font-size: 12px;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.cmd-enter {
  color: var(--brand);
  flex-shrink: 0;
}
.cmd-empty,
.cmd-loading {
  padding: 36px 16px;
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
}
.cmd-footer {
  padding: 10px 16px;
  border-top: 1px solid var(--border-subtle);
  background: #fafbfd;
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 12px;
  color: var(--text-muted);
}
.kbd {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 5px;
  margin-right: 4px;
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--text-secondary);
  background: var(--bg-subtle);
  border: 1px solid var(--border-default);
  border-radius: 5px;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.16s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
