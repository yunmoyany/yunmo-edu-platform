<template>
  <div class="report-page">
    <header class="page-header">
      <div class="page-header-meta">
        <h1>员工信息统计</h1>
        <p>从职位结构、性别比例与部门归属三个维度洞察师资与运营团队构成。</p>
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
        title="员工职位人数分布"
        subtitle="按在职岗位分类统计（柱顶展示精确人数）"
        :option="jobChartOption"
        :loading="loading"
        :error="errorMsg"
        :empty="!loading && !errorMsg && jobList.length === 0"
        :height="320"
        @retry="loadData"
      />

      <EChartCard
        title="员工性别结构"
        subtitle="中心显示统计总人数，图例附带精确人数与占比"
        :option="genderChartOption"
        :loading="loading"
        :error="errorMsg"
        :empty="!loading && !errorMsg && genderData.length === 0"
        :height="320"
        @retry="loadData"
      />
    </section>

    <EChartCard
      title="各部门人员编制统计"
      subtitle="未分配部门的员工自动归入「未分配」便于核查"
      :option="deptChartOption"
      :loading="loading"
      :error="errorMsg"
      :empty="!loading && !errorMsg && deptData.length === 0"
      :height="300"
      @retry="loadData"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { RefreshCw } from 'lucide-vue-next'
import EChartCard from '@/components/EChartCard.vue'
import { getEmpDeptDataApi, getEmpGenderDataApi, getEmpJobDataApi } from '@/api/report'

const loading = ref(true)
const errorMsg = ref('')
const jobList = ref([])
const jobValues = ref([])
const genderData = ref([])
const deptData = ref([])

const jobChartOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { top: 24, right: 20, bottom: 28, left: 16, containLabel: true },
  xAxis: {
    type: 'category',
    data: jobList.value,
    axisLine: { lineStyle: { color: '#E5EAF1' } },
    axisLabel: { color: '#526079', fontSize: 12.5 }
  },
  yAxis: {
    type: 'value',
    minInterval: 1,
    splitLine: { lineStyle: { color: '#EFF2F6', type: 'dashed' } },
    axisLabel: { color: '#7B879C' }
  },
  series: [
    {
      name: '人数',
      type: 'bar',
      barMaxWidth: 36,
      data: jobValues.value,
      itemStyle: { color: '#356AE6', borderRadius: [6, 6, 0, 0] },
      label: { show: true, position: 'top', color: '#172033', fontWeight: 600 }
    }
  ]
}))

const genderChartOption = computed(() => {
  const data = genderData.value.map((d) => ({ name: d.name, value: Number(d.value || 0) }))
  const total = data.reduce((acc, item) => acc + item.value, 0)
  return {
    color: ['#356AE6', '#172033', '#94A3B8'],
    tooltip: { trigger: 'item', formatter: '{b}: {c} 人 ({d}%)' },
    legend: {
      orient: 'vertical',
      right: 12,
      top: 'center',
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { color: '#4B5873', fontSize: 13 },
      formatter: (name) => {
        const hit = data.find((x) => x.name === name)
        const val = hit ? hit.value : 0
        const pct = total > 0 ? Math.round((val / total) * 100) : 0
        return `${name}  ${val}人 (${pct}%)`
      }
    },
    title: {
      text: String(total),
      subtext: '在职人数',
      left: '33%',
      top: '42%',
      textAlign: 'center',
      textStyle: { fontSize: 24, fontWeight: 700, color: '#172033' },
      subtextStyle: { fontSize: 12, color: '#7B879C' }
    },
    series: [
      {
        type: 'pie',
        radius: ['56%', '76%'],
        center: ['34%', '50%'],
        itemStyle: { borderColor: '#FFFFFF', borderWidth: 2 },
        label: { show: false },
        data
      }
    ]
  }
})

const deptChartOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { top: 16, right: 36, bottom: 16, left: 16, containLabel: true },
  xAxis: {
    type: 'value',
    minInterval: 1,
    splitLine: { lineStyle: { color: '#EFF2F6', type: 'dashed' } },
    axisLabel: { color: '#7B879C' }
  },
  yAxis: {
    type: 'category',
    data: deptData.value.map((d) => d.name),
    axisLine: { lineStyle: { color: '#E5EAF1' } },
    axisLabel: { color: '#4B5873', fontSize: 12.5 }
  },
  series: [
    {
      name: '人数',
      type: 'bar',
      barMaxWidth: 22,
      data: deptData.value.map((d) => Number(d.value || 0)),
      itemStyle: { color: '#172033', borderRadius: [0, 6, 6, 0] },
      label: { show: true, position: 'right', color: '#172033', fontWeight: 600 }
    }
  ]
}))

async function loadData() {
  loading.value = true
  errorMsg.value = ''
  try {
    const [jobRes, genderRes, deptRes] = await Promise.all([
      getEmpJobDataApi(),
      getEmpGenderDataApi(),
      getEmpDeptDataApi()
    ])
    jobList.value = Array.isArray(jobRes?.jobList) ? jobRes.jobList : []
    jobValues.value = Array.isArray(jobRes?.dataList) ? jobRes.dataList : []
    genderData.value = Array.isArray(genderRes) ? genderRes : []
    deptData.value = Array.isArray(deptRes) ? deptRes : []
  } catch (err) {
    errorMsg.value = err.message || '加载员工统计数据失败'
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
@media (max-width: 960px) {
  .report-grid-two {
    grid-template-columns: 1fr;
  }
}
</style>
