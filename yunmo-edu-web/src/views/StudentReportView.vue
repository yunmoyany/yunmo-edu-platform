<template>
  <div class="report-page">
    <header class="page-header">
      <div class="page-header-meta">
        <h1>学员信息统计</h1>
        <p>对比各在读班级人数规模与学员学历结构分布，辅助教研排班与招生决策。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-secondary" :disabled="loading" @click="loadData">
          <RefreshCw :size="15" :class="{ spin: loading }" />
          刷新报表
        </button>
      </div>
    </header>

    <section class="report-grid-two">
      <EChartCard
        title="各班级学员人数"
        subtitle="实时统计各班级在籍人数（未分班单独归类）"
        :option="clazzChartOption"
        :loading="loading"
        :error="errorMsg"
        :empty="!loading && !errorMsg && clazzList.length === 0"
        :height="340"
        @retry="loadData"
      />

      <EChartCard
        title="学员学历分布"
        subtitle="展示初中至博士各学历层级人数与占比"
        :option="degreeChartOption"
        :loading="loading"
        :error="errorMsg"
        :empty="!loading && !errorMsg && degreeData.length === 0"
        :height="340"
        @retry="loadData"
      />
    </section>

    <!-- 结构化明细对照表（无障碍文字数值补充，不只依赖图表颜色） -->
    <section v-if="!loading && !errorMsg && degreeData.length" class="fusion-card">
      <div class="fusion-toolbar">
        <span class="toolbar-meta">
          <strong>学历结构明细</strong> · 总计 {{ totalStudents }} 名学员
        </span>
      </div>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>学历层级</th>
              <th>学员人数</th>
              <th>占比</th>
              <th style="width: 38%">分布比例条</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in degreeRows" :key="row.name">
              <td class="cell-primary">{{ row.name }}</td>
              <td class="cell-mono">{{ row.value }} 人</td>
              <td class="cell-mono">{{ row.percent }}%</td>
              <td>
                <div class="bar-track">
                  <div class="bar-fill" :style="{ width: `${row.percent}%` }" />
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { RefreshCw } from 'lucide-vue-next'
import EChartCard from '@/components/EChartCard.vue'
import { getStudentCountDataApi, getStudentDegreeDataApi } from '@/api/report'

const loading = ref(true)
const errorMsg = ref('')
const clazzList = ref([])
const clazzCounts = ref([])
const degreeData = ref([])

const totalStudents = computed(() =>
  degreeData.value.reduce((sum, item) => sum + Number(item.value || 0), 0)
)

const degreeRows = computed(() => {
  const total = totalStudents.value
  return degreeData.value.map((d) => {
    const val = Number(d.value || 0)
    const percent = total > 0 ? Number(((val / total) * 100).toFixed(1)) : 0
    return { name: d.name, value: val, percent }
  })
})

const clazzChartOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { top: 24, right: 20, bottom: 56, left: 16, containLabel: true },
  xAxis: {
    type: 'category',
    data: clazzList.value,
    axisLine: { lineStyle: { color: '#E5EAF1' } },
    axisLabel: {
      color: '#526079',
      fontSize: 12,
      interval: 0,
      rotate: clazzList.value.length > 3 ? 18 : 0,
      formatter: (v) => (v.length > 12 ? `${v.slice(0, 12)}…` : v)
    }
  },
  yAxis: {
    type: 'value',
    minInterval: 1,
    splitLine: { lineStyle: { color: '#EFF2F6', type: 'dashed' } },
    axisLabel: { color: '#7B879C' }
  },
  series: [
    {
      name: '学员数',
      type: 'bar',
      barMaxWidth: 36,
      data: clazzCounts.value,
      itemStyle: { color: '#356AE6', borderRadius: [6, 6, 0, 0] },
      label: { show: true, position: 'top', color: '#172033', fontWeight: 600 }
    }
  ]
}))

const degreeChartOption = computed(() => {
  const data = degreeData.value.map((d) => ({ name: d.name, value: Number(d.value || 0) }))
  const total = totalStudents.value
  return {
    color: ['#356AE6', '#5B8FF9', '#172033', '#64748B', '#94A3B8', '#CBD5E1'],
    tooltip: { trigger: 'item', formatter: '{b}: {c} 人 ({d}%)' },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: '#4B5873', fontSize: 12.5 },
      formatter: (name) => {
        const hit = data.find((x) => x.name === name)
        const val = hit ? hit.value : 0
        const pct = total > 0 ? Math.round((val / total) * 100) : 0
        return `${name}  ${val}人 (${pct}%)`
      }
    },
    title: {
      text: String(total),
      subtext: '统计总数',
      left: '31%',
      top: '42%',
      textAlign: 'center',
      textStyle: { fontSize: 24, fontWeight: 700, color: '#172033' },
      subtextStyle: { fontSize: 12, color: '#7B879C' }
    },
    series: [
      {
        type: 'pie',
        radius: ['56%', '76%'],
        center: ['32%', '50%'],
        itemStyle: { borderColor: '#FFFFFF', borderWidth: 2 },
        label: { show: false },
        data
      }
    ]
  }
})

async function loadData() {
  loading.value = true
  errorMsg.value = ''
  try {
    const [countRes, degreeRes] = await Promise.all([
      getStudentCountDataApi(),
      getStudentDegreeDataApi()
    ])
    clazzList.value = Array.isArray(countRes?.clazzList) ? countRes.clazzList : []
    clazzCounts.value = Array.isArray(countRes?.dataList) ? countRes.dataList : []
    degreeData.value = Array.isArray(degreeRes) ? degreeRes : []
  } catch (err) {
    errorMsg.value = err.message || '加载学员统计数据失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.report-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.report-grid-two {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}
.bar-track {
  height: 8px;
  border-radius: 999px;
  background: var(--bg-subtle);
  overflow: hidden;
}
.bar-fill {
  height: 100%;
  background: var(--brand);
  border-radius: 999px;
}
@media (max-width: 960px) {
  .report-grid-two {
    grid-template-columns: 1fr;
  }
}
</style>
