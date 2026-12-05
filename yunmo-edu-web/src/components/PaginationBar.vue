<template>
  <div class="pagination-bar">
    <div class="pagination-summary">
      共 <strong>{{ total }}</strong> 条记录，第 {{ page }} / {{ totalPages }} 页
    </div>
    <div class="pagination-controls">
      <label class="page-size-select">
        <span>每页</span>
        <select
          class="select size-picker"
          :value="pageSize"
          aria-label="每页显示条数"
          @change="$emit('update:pageSize', Number($event.target.value))"
        >
          <option v-for="size in sizes" :key="size" :value="size">{{ size }} 条</option>
        </select>
      </label>

      <div class="page-buttons">
        <button
          type="button"
          class="btn btn-secondary btn-sm"
          :disabled="page <= 1"
          aria-label="上一页"
          @click="$emit('update:page', page - 1)"
        >
          <ChevronLeft :size="15" />
        </button>

        <button
          v-for="p in visiblePages"
          :key="p"
          type="button"
          class="btn btn-sm page-num"
          :class="p === page ? 'btn-primary' : 'btn-secondary'"
          @click="$emit('update:page', p)"
        >
          {{ p }}
        </button>

        <button
          type="button"
          class="btn btn-secondary btn-sm"
          :disabled="page >= totalPages"
          aria-label="下一页"
          @click="$emit('update:page', page + 1)"
        >
          <ChevronRight :size="15" />
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ChevronLeft, ChevronRight } from 'lucide-vue-next'

const props = defineProps({
  total: { type: Number, default: 0 },
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  sizes: { type: Array, default: () => [5, 10, 20, 50] }
})

defineEmits(['update:page', 'update:pageSize'])

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

const visiblePages = computed(() => {
  const pages = []
  const max = totalPages.value
  let start = Math.max(1, props.page - 2)
  let end = Math.min(max, start + 4)
  start = Math.max(1, end - 4)
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})
</script>

<style scoped>
.pagination-bar {
  padding: 13px 20px;
  border-top: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  background: #ffffff;
}
.pagination-summary {
  font-size: 12.5px;
  color: var(--text-secondary);
}
.pagination-summary strong {
  color: var(--text-primary);
}
.pagination-controls {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}
.page-size-select {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  color: var(--text-secondary);
}
.size-picker {
  width: auto;
  height: 30px;
  padding: 0 8px;
  font-size: 12.5px;
}
.page-buttons {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.page-num {
  min-width: 30px;
  padding: 0 8px;
}
</style>
