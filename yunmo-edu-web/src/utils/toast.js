import { reactive } from 'vue'

let seed = 1

export const toastState = reactive({
  items: []
})

export function showToast(message, type = 'info', duration = 3000) {
  const id = seed++
  toastState.items.push({ id, message, type })
  if (duration > 0) {
    setTimeout(() => {
      removeToast(id)
    }, duration)
  }
  return id
}

export function removeToast(id) {
  const idx = toastState.items.findIndex((t) => t.id === id)
  if (idx !== -1) {
    toastState.items.splice(idx, 1)
  }
}

export const toast = {
  success: (msg) => showToast(msg, 'success', 2600),
  error: (msg) => showToast(msg, 'error', 4200),
  warning: (msg) => showToast(msg, 'warning', 3200),
  info: (msg) => showToast(msg, 'info', 2800)
}
