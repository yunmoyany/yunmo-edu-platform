<template>
  <section class="chart-card">
    <header class="chart-header">
      <div>
        <h3>{{ title }}</h3>
        <p v-if="subtitle">{{ subtitle }}</p>
      </div>
      <slot name="extra" />
    </header>

    <div class="chart-body" :style="{ height: `${height}px` }">
      <div v-if="loading" class="chart-skeleton">
        <div class="skeleton" style="width: 100%; height: 100%" />
      </div>
      <StateError v-else-if="error" :message="error" @retry="$emit('retry')" />
      <StateEmpty v-else-if="empty" title="暂无统计数据" description="当前维度暂无可展示的数据记录。" />
      <div v-else ref="chartEl" class="chart-canvas" />
    </div>
  </section>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import StateEmpty from './StateEmpty.vue'
import StateError from './StateError.vue'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  option: { type: Object, default: null },
  loading: { type: Boolean, default: false },
  error: { type: String, default: '' },
  empty: { type: Boolean, default: false },
  height: { type: Number, default: 300 }
})

defineEmits(['retry'])

const chartEl = ref(null)
let chartInstance = null
let resizeObserver = null

async function renderChart() {
  if (props.loading || props.error || props.empty || !props.option) return
  await nextTick()
  if (!chartEl.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartEl.value)
    resizeObserver = new ResizeObserver(() => {
      chartInstance?.resize()
    })
    resizeObserver.observe(chartEl.value)
  }
  chartInstance.setOption(props.option, true)
}

watch(
  () => [props.option, props.loading, props.error, props.empty],
  () => {
    if (props.loading || props.error || props.empty) {
      chartInstance?.dispose()
      chartInstance = null
      resizeObserver?.disconnect()
      resizeObserver = null
      return
    }
    renderChart()
  },
  { deep: true }
)

onMounted(() => {
  renderChart()
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  chartInstance?.dispose()
})
</script>

<style scoped>
.chart-card {
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xs);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chart-header {
  padding: 16px 20px 10px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}
.chart-header h3 {
  font-size: 15.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.chart-header p {
  margin-top: 2px;
  font-size: 12.5px;
  color: var(--text-secondary);
}
.chart-body {
  padding: 4px 16px 16px;
  position: relative;
}
.chart-canvas,
.chart-skeleton {
  width: 100%;
  height: 100%;
}
</style>
