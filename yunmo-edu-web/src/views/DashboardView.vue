<template>
  <div class="dashboard">
    <header class="page-header">
      <div class="page-header-meta">
        <h1>数据工作台</h1>
        <p>实时汇总部门、班级、教职工与学员核心规模，快速直达高频管理操作。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-secondary" :disabled="loading" @click="loadAll">
          <RefreshCw :size="15" :class="{ spin: loading }" />
          刷新数据
        </button>
        <RouterLink to="/emps" class="btn btn-primary">
          <UserPlus :size="15" />
          员工管理
        </RouterLink>
      </div>
    </header>

    <!-- 四列核心 KPI 卡片 -->
    <section class="kpi-grid" aria-label="核心指标">
      <RouterLink v-for="card in kpiCards" :key="card.label" :to="card.to" class="kpi-card">
        <div class="kpi-top">
          <span class="kpi-label">{{ card.label }}</span>
          <span class="kpi-icon-box">
            <component :is="card.icon" :size="17" />
          </span>
        </div>
        <div v-if="loading" class="skeleton kpi-skeleton" />
        <div v-else class="kpi-value">{{ card.value }}</div>
        <div class="kpi-foot">
          <span>{{ card.hint }}</span>
          <ArrowUpRight :size="14" class="kpi-arrow" />
        </div>
      </RouterLink>
    </section>

    <!-- 核心图表双列 -->
    <section class="charts-grid">
      <EChartCard
        title="各部门人员分布"
        subtitle="基于实时员工档案按所属部门统计"
        :option="deptChartOption"
        :loading="loading"
        :error="errorMsg"
        :empty="!loading && !errorMsg && deptData.length === 0"
        :height="300"
        @retry="loadAll"
      />

      <EChartCard
        title="学员学历结构"
        subtitle="中心显示统计总人数，悬停查看各学历人数与占比"
        :option="degreeChartOption"
        :loading="loading"
        :error="errorMsg"
        :empty="!loading && !errorMsg && degreeData.length === 0"
        :height="300"
        @retry="loadAll"
      />
    </section>

    <!-- 下半区：快捷操作 + 最近操作审计 -->
    <section class="lower-grid">
      <div class="panel-card">
        <header class="panel-header">
          <div>
            <h3>高频快捷入口</h3>
            <p>减少多级跳转，一键直达日常教务与人事工作流</p>
          </div>
        </header>
        <div class="quick-list">
          <RouterLink v-for="item in quickEntries" :key="item.title" :to="item.to" class="quick-item">
            <span class="quick-icon">
              <component :is="item.icon" :size="17" />
            </span>
            <div class="quick-text">
              <div class="quick-title">{{ item.title }}</div>
              <div class="quick-desc">{{ item.desc }}</div>
            </div>
            <ChevronRight :size="16" class="quick-arrow" />
          </RouterLink>
        </div>
      </div>

      <div class="panel-card">
        <header class="panel-header">
          <div>
            <h3>最近操作动态</h3>
            <p>来自系统 AOP 审计切面记录的最新业务操作</p>
          </div>
          <RouterLink to="/logs" class="action-link">查看全部</RouterLink>
        </header>

        <SkeletonTable v-if="loading" :rows="4" :cols="3" />
        <StateError v-else-if="errorMsg" :message="errorMsg" @retry="loadAll" />
        <StateEmpty
          v-else-if="recentLogs.length === 0"
          title="暂无操作记录"
          description="系统执行增删改业务操作后将自动写入审计日志。"
        />
        <div v-else class="activity-list">
          <div v-for="log in recentLogs" :key="log.id" class="activity-item">
            <div class="activity-main">
              <span class="activity-user">{{ log.operateEmpName || `员工 #${log.operateEmpId || '-'}` }}</span>
              <span class="activity-method cell-mono">{{ shortClassName(log.className) }}.{{ log.methodName }}()</span>
            </div>
            <div class="activity-meta">
              <span class="badge badge-neutral">{{ log.costTime ?? 0 }} ms</span>
              <span class="activity-time">{{ formatDateTime(log.operateTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import {
  ArrowUpRight,
  BarChart3,
  BookOpen,
  Building2,
  ChevronRight,
  FileClock,
  GraduationCap,
  RefreshCw,
  UserPlus,
  Users
} from 'lucide-vue-next'
import EChartCard from '@/components/EChartCard.vue'
import SkeletonTable from '@/components/SkeletonTable.vue'
import StateEmpty from '@/components/StateEmpty.vue'
import StateError from '@/components/StateError.vue'
import { listDeptsApi } from '@/api/dept'
import { pageClazzsApi } from '@/api/clazz'
import { pageEmpsApi } from '@/api/emp'
import { pageStudentsApi } from '@/api/student'
import { getEmpDeptDataApi, getStudentDegreeDataApi } from '@/api/report'
import { pageLogsApi } from '@/api/log'
import { formatDateTime, shortClassName } from '@/utils/format'

const loading = ref(true)
const errorMsg = ref('')

const counts = ref({ depts: 0, clazzs: 0, emps: 0, students: 0 })
const deptData = ref([])
const degreeData = ref([])
const recentLogs = ref([])

const kpiCards = computed(() => [
  { label: '组织部门数', value: counts.value.depts, hint: '维护组织架构', icon: Building2, to: '/depts' },
  { label: '开设班级数', value: counts.value.clazzs, hint: '查看排期状态', icon: BookOpen, to: '/clazzs' },
  { label: '在职教职工', value: counts.value.emps, hint: '教职工档案库', icon: Users, to: '/emps' },
  { label: '在籍学员数', value: counts.value.students, hint: '学员成长追踪', icon: GraduationCap, to: '/students' }
])

const quickEntries = [
  { title: '班级排期与开班管理', desc: '创建新班级、指派班主任与维护教室', to: '/clazzs', icon: BookOpen },
  { title: '学员入班与违纪记分', desc: '按学历与班级筛选学员，支持批量操作', to: '/students', icon: GraduationCap },
  { title: '员工建档与经历维护', desc: '上传头像、配置岗位薪资及工作履历', to: '/emps', icon: Users },
  { title: '多维经营统计报表', desc: '查看教职工岗位与学员学历班级分布', to: '/reports/emp', icon: BarChart3 },
  { title: '全链路操作审计日志', desc: '检索接口调用参数、返回值与执行耗时', to: '/logs', icon: FileClock }
]

const deptChartOption = computed(() => {
  const names = deptData.value.map((d) => d.name)
  const values = deptData.value.map((d) => Number(d.value || 0))
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { top: 20, right: 24, bottom: 32, left: 16, containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: '#E5EAF1' } },
      axisLabel: { color: '#526079', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: '#EFF2F6', type: 'dashed' } },
      axisLabel: { color: '#7B879C', fontSize: 12 }
    },
    series: [
      {
        name: '人数',
        type: 'bar',
        barMaxWidth: 34,
        data: values,
        itemStyle: { color: '#356AE6', borderRadius: [6, 6, 0, 0] },
        label: { show: true, position: 'top', color: '#172033', fontSize: 12, fontWeight: 600 }
      }
    ]
  }
})

const degreeChartOption = computed(() => {
  const data = degreeData.value.map((d) => ({ name: d.name, value: Number(d.value || 0) }))
  const total = data.reduce((sum, item) => sum + item.value, 0)
  return {
    color: ['#356AE6', '#5B8FF9', '#172033', '#64748B', '#94A3B8', '#CBD5E1'],
    tooltip: { trigger: 'item', formatter: '{b}: {c} 人 ({d}%)' },
    legend: {
      orient: 'vertical',
      right: 8,
      top: 'center',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: '#4B5873', fontSize: 12.5 },
      formatter: (name) => {
        const hit = data.find((d) => d.name === name)
        const val = hit ? hit.value : 0
        const pct = total > 0 ? Math.round((val / total) * 100) : 0
        return `${name}  ${val}人 (${pct}%)`
      }
    },
    title: {
      text: String(total),
      subtext: '学员总数',
      left: '31%',
      top: '41%',
      textAlign: 'center',
      textStyle: { fontSize: 24, fontWeight: 700, color: '#172033' },
      subtextStyle: { fontSize: 12, color: '#7B879C' }
    },
    series: [
      {
        name: '学历分布',
        type: 'pie',
        radius: ['56%', '76%'],
        center: ['32%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderColor: '#FFFFFF', borderWidth: 2 },
        label: { show: false },
        data
      }
    ]
  }
})

async function loadAll() {
  loading.value = true
  errorMsg.value = ''
  try {
    const [depts, clazzPage, empPage, studentPage, empDept, stuDegree, logPage] = await Promise.all([
      listDeptsApi(),
      pageClazzsApi({ page: 1, pageSize: 1 }),
      pageEmpsApi({ page: 1, pageSize: 1 }),
      pageStudentsApi({ page: 1, pageSize: 1 }),
      getEmpDeptDataApi(),
      getStudentDegreeDataApi(),
      pageLogsApi({ page: 1, pageSize: 5 })
    ])
    counts.value = {
      depts: Array.isArray(depts) ? depts.length : 0,
      clazzs: clazzPage?.total ?? 0,
      emps: empPage?.total ?? 0,
      students: studentPage?.total ?? 0
    }
    deptData.value = Array.isArray(empDept) ? empDept : []
    degreeData.value = Array.isArray(stuDegree) ? stuDegree : []
    recentLogs.value = Array.isArray(logPage?.rows) ? logPage.rows : []
  } catch (err) {
    errorMsg.value = err.message || '工作台数据加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadAll)
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}
.kpi-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  padding: 18px 20px;
  box-shadow: var(--shadow-xs);
  display: flex;
  flex-direction: column;
  gap: 10px;
  transition: border-color 0.16s ease, transform 0.16s ease, box-shadow 0.16s ease;
}
.kpi-card:hover {
  border-color: var(--brand-border);
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}
.kpi-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.kpi-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}
.kpi-icon-box {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  background: var(--bg-subtle);
  color: var(--text-primary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.kpi-card:hover .kpi-icon-box {
  background: var(--brand-soft);
  color: var(--brand);
}
.kpi-value {
  font-size: 30px;
  font-weight: 700;
  letter-spacing: -0.03em;
  color: var(--text-primary);
  line-height: 1.1;
}
.kpi-skeleton {
  height: 33px;
  width: 72px;
}
.kpi-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-muted);
}
.kpi-arrow {
  transition: transform 0.15s ease;
}
.kpi-card:hover .kpi-arrow {
  color: var(--brand);
  transform: translate(2px, -2px);
}

.charts-grid,
.lower-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.panel-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xs);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-subtle);
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}
.panel-header h3 {
  font-size: 15.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.panel-header p {
  margin-top: 2px;
  font-size: 12.5px;
  color: var(--text-secondary);
}

.quick-list {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.quick-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 12px;
  border-radius: var(--radius-md);
  transition: background-color 0.14s ease;
}
.quick-item:hover {
  background: var(--bg-subtle);
}
.quick-icon {
  width: 34px;
  height: 34px;
  border-radius: var(--radius-md);
  background: var(--bg-subtle);
  color: var(--brand);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.quick-text {
  flex: 1;
  min-width: 0;
}
.quick-title {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.quick-desc {
  font-size: 12px;
  color: var(--text-secondary);
}
.quick-arrow {
  color: var(--text-muted);
  flex-shrink: 0;
}

.activity-list {
  display: flex;
  flex-direction: column;
}
.activity-item {
  padding: 13px 20px;
  border-bottom: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.activity-item:last-child {
  border-bottom: none;
}
.activity-main {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  flex-wrap: wrap;
}
.activity-user {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.activity-method {
  color: var(--text-secondary);
  background: var(--bg-subtle);
  padding: 2px 7px;
  border-radius: 5px;
}
.activity-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}
.activity-time {
  font-size: 12px;
  color: var(--text-muted);
}

@media (max-width: 1100px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .charts-grid,
  .lower-grid {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 560px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }
}
</style>
