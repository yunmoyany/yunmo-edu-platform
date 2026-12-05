<template>
  <div class="skeleton-table" aria-busy="true" aria-label="数据加载中">
    <div v-for="row in rows" :key="row" class="skeleton-row">
      <div
        v-for="col in cols"
        :key="col"
        class="skeleton skeleton-cell"
        :style="{ width: colWidth(col) }"
      />
    </div>
  </div>
</template>

<script setup>
defineProps({
  rows: { type: Number, default: 6 },
  cols: { type: Number, default: 5 }
})

function colWidth(col) {
  const widths = ['22%', '16%', '18%', '20%', '14%', '12%']
  return widths[(col - 1) % widths.length]
}
</script>

<style scoped>
.skeleton-table {
  padding: 14px 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.skeleton-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 8px 0;
  border-bottom: 1px solid var(--border-subtle);
}
.skeleton-row:last-child {
  border-bottom: none;
}
.skeleton-cell {
  height: 15px;
}
</style>
