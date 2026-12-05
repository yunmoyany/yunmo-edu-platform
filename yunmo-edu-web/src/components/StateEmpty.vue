<template>
  <div class="state-box">
    <div class="state-icon">
      <Inbox :size="24" />
    </div>
    <h3>{{ title }}</h3>
    <p>{{ description }}</p>
    <div v-if="actionText" class="state-actions">
      <button type="button" class="btn btn-secondary btn-sm" @click="$emit('action')">
        {{ actionText }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { Inbox } from 'lucide-vue-next'

defineProps({
  title: { type: String, default: '暂无匹配数据' },
  description: { type: String, default: '可尝试调整筛选条件，或点击右上角新建记录。' },
  actionText: { type: String, default: '' }
})

defineEmits(['action'])
</script>

<style scoped>
.state-box {
  padding: 52px 20px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.state-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--bg-subtle);
  color: var(--text-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}
.state-box h3 {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}
.state-box p {
  margin-top: 5px;
  font-size: 13px;
  color: var(--text-secondary);
  max-width: 340px;
}
.state-actions {
  margin-top: 16px;
}
</style>
