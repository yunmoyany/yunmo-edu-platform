<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
        v-if="open"
        class="modal-backdrop"
        role="dialog"
        aria-modal="true"
        :aria-label="title"
        @click.self="handleClose"
      >
        <div
          ref="panelRef"
          class="modal-panel"
          :class="[variant === 'drawer' ? 'is-drawer' : '', sizeClass]"
          tabindex="-1"
        >
          <header class="modal-header">
            <div>
              <h2 class="modal-title">{{ title }}</h2>
              <p v-if="subtitle" class="modal-subtitle">{{ subtitle }}</p>
            </div>
            <button
              type="button"
              class="btn btn-ghost btn-icon"
              aria-label="关闭弹窗"
              :disabled="loading"
              @click="handleClose"
            >
              <X :size="18" />
            </button>
          </header>

          <div class="modal-body">
            <slot />
          </div>

          <footer v-if="$slots.footer" class="modal-footer">
            <slot name="footer" />
          </footer>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { X } from 'lucide-vue-next'

const props = defineProps({
  open: { type: Boolean, default: false },
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  variant: { type: String, default: 'modal' }, // 'modal' | 'drawer'
  size: { type: String, default: 'md' }, // 'sm' | 'md' | 'lg'
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['close'])
const panelRef = ref(null)
let lastFocused = null

const sizeClass = computed(() => `size-${props.size}`)

function handleClose() {
  if (props.loading) return
  emit('close')
}

function onKeydown(e) {
  if (e.key === 'Escape' && props.open) {
    handleClose()
  }
}

watch(
  () => props.open,
  async (val) => {
    if (val) {
      lastFocused = document.activeElement
      window.addEventListener('keydown', onKeydown)
      document.body.style.overflow = 'hidden'
      await nextTick()
      panelRef.value?.focus()
    } else {
      window.removeEventListener('keydown', onKeydown)
      document.body.style.overflow = ''
      lastFocused?.focus?.()
    }
  }
)

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
  document.body.style.overflow = ''
})
</script>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 2000;
  background: rgba(15, 23, 42, 0.42);
  backdrop-filter: blur(2px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-panel {
  width: 100%;
  max-height: calc(100vh - 40px);
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lg);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  outline: none;
}
.modal-panel.size-sm {
  max-width: 440px;
}
.modal-panel.size-md {
  max-width: 600px;
}
.modal-panel.size-lg {
  max-width: 780px;
}
.modal-panel.is-drawer {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  max-height: 100vh;
  border-radius: 0;
  border-left: 1px solid var(--border-default);
  border-top: none;
  border-right: none;
  border-bottom: none;
}
.modal-header {
  padding: 18px 22px;
  border-bottom: 1px solid var(--border-subtle);
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}
.modal-title {
  font-size: 16.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.modal-subtitle {
  margin-top: 3px;
  font-size: 12.5px;
  color: var(--text-secondary);
}
.modal-body {
  padding: 20px 22px;
  overflow-y: auto;
  flex: 1;
}
.modal-footer {
  padding: 14px 22px;
  border-top: 1px solid var(--border-subtle);
  background: #fafbfd;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
