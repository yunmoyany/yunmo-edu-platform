<template>
  <div class="brand-logo" :class="{ compact, dark }">
    <span class="brand-mark" aria-hidden="true">
      <svg viewBox="0 0 32 32" fill="none">
        <rect width="32" height="32" rx="8" :fill="dark ? '#FFFFFF' : '#172033'" />
        <path
          d="M9.5 9.5L16 17.2L22.5 9.5"
          :stroke="dark ? '#172033' : '#FFFFFF'"
          stroke-width="2.6"
          stroke-linecap="round"
          stroke-linejoin="round"
        />
        <path
          d="M16 17.2V23.5"
          :stroke="dark ? '#172033' : '#FFFFFF'"
          stroke-width="2.6"
          stroke-linecap="round"
        />
        <circle cx="24" cy="9" r="2.5" fill="#356AE6" />
      </svg>
    </span>
    <div v-if="!compact" class="brand-text">
      <span class="brand-name">YunMo Edu</span>
      <span class="brand-sub">云墨教务运营平台</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  compact: { type: Boolean, default: false },
  dark: { type: Boolean, default: false }
})
</script>

<style scoped>
.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.brand-mark {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  display: inline-flex;
}
.brand-mark svg {
  width: 100%;
  height: 100%;
}
.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
  min-width: 0;
}
.brand-name {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: var(--text-primary);
}
.brand-sub {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.brand-logo.dark .brand-name {
  color: #ffffff;
}
.brand-logo.dark .brand-sub {
  color: rgba(255, 255, 255, 0.62);
}
</style>
