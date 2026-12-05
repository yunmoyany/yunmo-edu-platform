<template>
  <Teleport to="body">
    <div class="toast-stack" role="status" aria-live="polite">
      <TransitionGroup name="toast">
        <div
          v-for="item in toastState.items"
          :key="item.id"
          class="toast-item"
          :class="`toast-${item.type}`"
        >
          <component :is="iconOf(item.type)" :size="16" class="toast-icon" />
          <span class="toast-msg">{{ item.message }}</span>
          <button
            type="button"
            class="toast-close"
            aria-label="关闭提示"
            @click="removeToast(item.id)"
          >
            <X :size="14" />
          </button>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<script setup>
import { AlertCircle, AlertTriangle, CheckCircle2, Info, X } from 'lucide-vue-next'
import { removeToast, toastState } from '@/utils/toast'

function iconOf(type) {
  if (type === 'success') return CheckCircle2
  if (type === 'error') return AlertCircle
  if (type === 'warning') return AlertTriangle
  return Info
}
</script>

<style scoped>
.toast-stack {
  position: fixed;
  top: 18px;
  right: 20px;
  z-index: 3000;
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 380px;
  pointer-events: none;
}
.toast-item {
  pointer-events: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-md);
  font-size: 13.5px;
  color: var(--text-primary);
}
.toast-icon {
  flex-shrink: 0;
}
.toast-success .toast-icon {
  color: var(--success);
}
.toast-error .toast-icon {
  color: var(--danger);
}
.toast-warning .toast-icon {
  color: var(--warning);
}
.toast-info .toast-icon {
  color: var(--brand);
}
.toast-msg {
  flex: 1;
  line-height: 1.45;
}
.toast-close {
  color: var(--text-muted);
  display: inline-flex;
  padding: 2px;
  border-radius: 4px;
}
.toast-close:hover {
  background: var(--bg-subtle);
  color: var(--text-primary);
}
.toast-enter-active,
.toast-leave-active {
  transition: all 0.2s var(--ease-out);
}
.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(0.98);
}
</style>
