<template>
  <div class="state-box">
    <div class="state-icon is-error">
      <AlertCircle :size="24" />
    </div>
    <h3>{{ title }}</h3>
    <p>{{ message || '请求未能完成，请检查网络连接或后端服务状态后重试。' }}</p>
    <div class="state-actions">
      <button type="button" class="btn btn-secondary btn-sm" @click="$emit('retry')">
        <RefreshCw :size="14" />
        重新加载
      </button>
    </div>
  </div>
</template>

<script setup>
import { AlertCircle, RefreshCw } from 'lucide-vue-next'

defineProps({
  title: { type: String, default: '数据加载失败' },
  message: { type: String, default: '' }
})

defineEmits(['retry'])
</script>

<style scoped>
.state-box {
  padding: 52px 20px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.state-icon.is-error {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: var(--danger-soft);
  color: var(--danger);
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
  max-width: 380px;
}
.state-actions {
  margin-top: 16px;
}
</style>
