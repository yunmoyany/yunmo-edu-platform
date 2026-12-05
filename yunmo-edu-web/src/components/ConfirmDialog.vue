<template>
  <ModalDialog :open="open" :title="title" size="sm" :loading="loading" @close="$emit('close')">
    <div class="confirm-content">
      <div class="confirm-icon" :class="danger ? 'is-danger' : 'is-warn'">
        <AlertTriangle :size="20" />
      </div>
      <div class="confirm-text">
        <p class="confirm-desc">{{ message }}</p>
        <p v-if="detail" class="confirm-detail">{{ detail }}</p>
      </div>
    </div>
    <template #footer>
      <button type="button" class="btn btn-secondary" :disabled="loading" @click="$emit('close')">
        取消
      </button>
      <button
        type="button"
        class="btn"
        :class="danger ? 'btn-danger' : 'btn-primary'"
        :disabled="loading"
        @click="$emit('confirm')"
      >
        <Loader2 v-if="loading" :size="15" class="spin" />
        {{ confirmText }}
      </button>
    </template>
  </ModalDialog>
</template>

<script setup>
import { AlertTriangle, Loader2 } from 'lucide-vue-next'
import ModalDialog from './ModalDialog.vue'

defineProps({
  open: { type: Boolean, default: false },
  title: { type: String, default: '确认操作' },
  message: { type: String, required: true },
  detail: { type: String, default: '' },
  confirmText: { type: String, default: '确认删除' },
  danger: { type: Boolean, default: true },
  loading: { type: Boolean, default: false }
})

defineEmits(['close', 'confirm'])
</script>

<style scoped>
.confirm-content {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}
.confirm-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.confirm-icon.is-danger {
  background: var(--danger-soft);
  color: var(--danger);
}
.confirm-icon.is-warn {
  background: var(--warning-soft);
  color: var(--warning);
}
.confirm-desc {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.55;
}
.confirm-detail {
  margin-top: 6px;
  font-size: 12.5px;
  color: var(--text-secondary);
}
</style>
