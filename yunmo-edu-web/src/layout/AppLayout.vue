<template>
  <div class="app-shell" :class="{ collapsed: sidebarCollapsed }">
    <!-- 移动端抽屉遮罩 -->
    <div
      v-if="mobileMenuOpen"
      class="mobile-mask"
      aria-hidden="true"
      @click="mobileMenuOpen = false"
    />

    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ 'mobile-open': mobileMenuOpen }" aria-label="主导航">
      <div class="sidebar-top">
        <RouterLink to="/dashboard" class="sidebar-brand" @click="mobileMenuOpen = false">
          <BrandLogo :compact="sidebarCollapsed && !mobileMenuOpen" />
        </RouterLink>
        <button
          type="button"
          class="btn btn-ghost btn-icon mobile-close"
          aria-label="关闭菜单"
          @click="mobileMenuOpen = false"
        >
          <X :size="18" />
        </button>
      </div>

      <nav class="sidebar-nav">
        <div v-for="section in navSections" :key="section.label" class="nav-section">
          <div v-if="!sidebarCollapsed || mobileMenuOpen" class="nav-section-title">
            {{ section.label }}
          </div>
          <RouterLink
            v-for="item in section.items"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: isActive(item.path) }"
            :title="sidebarCollapsed ? item.title : undefined"
            @click="mobileMenuOpen = false"
          >
            <component :is="item.icon" :size="17" class="nav-icon" />
            <span v-if="!sidebarCollapsed || mobileMenuOpen" class="nav-label">{{ item.title }}</span>
          </RouterLink>
        </div>
      </nav>

      <div class="sidebar-bottom">
        <button
          type="button"
          class="collapse-btn"
          :aria-label="sidebarCollapsed ? '展开侧边栏' : '折叠侧边栏'"
          @click="toggleCollapse"
        >
          <PanelLeftOpen v-if="sidebarCollapsed" :size="16" />
          <PanelLeftClose v-else :size="16" />
          <span v-if="!sidebarCollapsed">收起导航</span>
        </button>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-column">
      <header class="topbar">
        <div class="topbar-left">
          <button
            type="button"
            class="btn btn-ghost btn-icon mobile-trigger"
            aria-label="打开导航菜单"
            @click="mobileMenuOpen = true"
          >
            <Menu :size="19" />
          </button>

          <nav class="breadcrumb" aria-label="面包屑">
            <span class="crumb-group">{{ route.meta.group || '云墨教务' }}</span>
            <ChevronRight :size="14" class="crumb-sep" />
            <span class="crumb-current">{{ route.meta.title || '数据工作台' }}</span>
          </nav>
        </div>

        <div class="topbar-right">
          <span v-if="demoMode" class="demo-pill" title="当前使用本地模拟数据，可随时退出并连接真实后端">
            <Sparkles :size="13" />
            演示模式
          </span>

          <button
            type="button"
            class="search-trigger"
            aria-label="打开全局搜索"
            @click="cmdOpen = true"
          >
            <Search :size="15" />
            <span class="search-placeholder">快速跳转或搜索...</span>
            <kbd class="search-kbd">Ctrl K</kbd>
          </button>

          <div ref="userMenuRef" class="user-menu">
            <button
              type="button"
              class="user-trigger"
              aria-haspopup="menu"
              :aria-expanded="userMenuOpen"
              @click="userMenuOpen = !userMenuOpen"
            >
              <span class="user-avatar">{{ userInitials }}</span>
              <span class="user-name">{{ user?.name || user?.username || '管理员' }}</span>
              <ChevronDown :size="14" class="user-caret" />
            </button>

            <Transition name="dropdown">
              <div v-if="userMenuOpen" class="user-dropdown" role="menu">
                <div class="dropdown-header">
                  <div class="dropdown-name">{{ user?.name || '管理员' }}</div>
                  <div class="dropdown-account">@{{ user?.username || 'admin' }}</div>
                </div>
                <div class="dropdown-divider" />
                <button
                  type="button"
                  class="dropdown-item"
                  role="menuitem"
                  @click="openPwdModal"
                >
                  <KeyRound :size="15" />
                  修改密码
                </button>
                <button
                  type="button"
                  class="dropdown-item danger"
                  role="menuitem"
                  @click="handleLogout"
                >
                  <LogOut :size="15" />
                  退出登录
                </button>
              </div>
            </Transition>
          </div>
        </div>
      </header>

      <main class="page-main">
        <div class="page-container">
          <RouterView />
        </div>
      </main>
    </div>

    <CommandPalette :open="cmdOpen" @close="cmdOpen = false" />
    <ChangePasswordModal
      :open="pwdOpen"
      @close="pwdOpen = false"
      @success="handlePwdUpdated"
    />
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  BarChart3,
  BookOpen,
  Building2,
  ChevronDown,
  ChevronRight,
  FileClock,
  GraduationCap,
  KeyRound,
  LayoutDashboard,
  LogOut,
  Menu,
  PanelLeftClose,
  PanelLeftOpen,
  PieChart,
  Search,
  Sparkles,
  Users,
  X
} from 'lucide-vue-next'
import BrandLogo from '@/components/BrandLogo.vue'
import CommandPalette from '@/components/CommandPalette.vue'
import ChangePasswordModal from '@/components/ChangePasswordModal.vue'
import {
  clearAuthSession,
  getSidebarCollapsed,
  getUser,
  isDemoMode,
  setSidebarCollapsed
} from '@/utils/auth'
import { getInitials } from '@/utils/format'
import { toast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()

const sidebarCollapsed = ref(getSidebarCollapsed())
const mobileMenuOpen = ref(false)
const userMenuOpen = ref(false)
const cmdOpen = ref(false)
const pwdOpen = ref(false)
const userMenuRef = ref(null)

const user = computed(() => getUser())
const demoMode = computed(() => isDemoMode())
const userInitials = computed(() => getInitials(user.value?.name || user.value?.username))

const navSections = [
  {
    label: '概览',
    items: [{ title: '数据工作台', path: '/dashboard', icon: LayoutDashboard }]
  },
  {
    label: '教务与学员',
    items: [
      { title: '班级管理', path: '/clazzs', icon: BookOpen },
      { title: '学员管理', path: '/students', icon: GraduationCap }
    ]
  },
  {
    label: '组织与人事',
    items: [
      { title: '部门管理', path: '/depts', icon: Building2 },
      { title: '员工管理', path: '/emps', icon: Users }
    ]
  },
  {
    label: '数据与审计',
    items: [
      { title: '员工信息统计', path: '/reports/emp', icon: BarChart3 },
      { title: '学员信息统计', path: '/reports/student', icon: PieChart },
      { title: '操作审计日志', path: '/logs', icon: FileClock }
    ]
  }
]

function isActive(path) {
  return route.path === path
}

function toggleCollapse() {
  sidebarCollapsed.value = !sidebarCollapsed.value
  setSidebarCollapsed(sidebarCollapsed.value)
}

function openPwdModal() {
  userMenuOpen.value = false
  pwdOpen.value = true
}

function handleLogout() {
  userMenuOpen.value = false
  clearAuthSession()
  toast.info('已退出当前账号')
  router.replace('/login')
}

function handlePwdUpdated() {
  pwdOpen.value = false
  clearAuthSession()
  router.replace('/login')
}

function onGlobalKeydown(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
    e.preventDefault()
    cmdOpen.value = !cmdOpen.value
  }
}

function onDocumentClick(e) {
  if (userMenuOpen.value && userMenuRef.value && !userMenuRef.value.contains(e.target)) {
    userMenuOpen.value = false
  }
}

onMounted(() => {
  window.addEventListener('keydown', onGlobalKeydown)
  document.addEventListener('click', onDocumentClick)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onGlobalKeydown)
  document.removeEventListener('click', onDocumentClick)
})
</script>

<style scoped>
.app-shell {
  display: flex;
  min-height: 100vh;
  background: var(--bg-page);
}

.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: var(--bg-surface);
  border-right: 1px solid var(--border-default);
  display: flex;
  flex-direction: column;
  z-index: 120;
  transition: width 0.2s var(--ease-out), transform 0.22s var(--ease-out);
}
.app-shell.collapsed .sidebar {
  width: var(--sidebar-collapsed);
}
.sidebar-top {
  height: var(--topbar-height);
  padding: 0 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-subtle);
}
.app-shell.collapsed .sidebar-top {
  justify-content: center;
  padding: 0 12px;
}
.mobile-close {
  display: none;
}

.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 14px 10px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.nav-section {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.nav-section-title {
  padding: 0 10px 4px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: var(--text-muted);
}
.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  height: 36px;
  padding: 0 10px;
  border-radius: var(--radius-md);
  font-size: 13.5px;
  font-weight: 500;
  color: var(--text-body);
  transition: background-color 0.14s ease, color 0.14s ease;
}
.app-shell.collapsed .nav-item {
  justify-content: center;
  padding: 0;
}
.nav-item:hover {
  background: var(--bg-subtle);
  color: var(--text-primary);
}
.nav-item.active {
  background: var(--brand-soft);
  color: var(--brand);
  font-weight: 600;
}
.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 7px;
  bottom: 7px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: var(--brand);
}
.nav-icon {
  flex-shrink: 0;
}
.nav-label {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.sidebar-bottom {
  padding: 10px;
  border-top: 1px solid var(--border-subtle);
}
.collapse-btn {
  width: 100%;
  height: 34px;
  padding: 0 10px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 12.5px;
  color: var(--text-secondary);
  transition: background-color 0.14s ease, color 0.14s ease;
}
.collapse-btn:hover {
  background: var(--bg-subtle);
  color: var(--text-primary);
}

.main-column {
  flex: 1;
  min-width: 0;
  margin-left: var(--sidebar-width);
  display: flex;
  flex-direction: column;
  transition: margin-left 0.2s var(--ease-out);
}
.app-shell.collapsed .main-column {
  margin-left: var(--sidebar-collapsed);
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 90;
  height: var(--topbar-height);
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--border-default);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
.topbar-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.mobile-trigger {
  display: none;
}
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  min-width: 0;
}
.crumb-group {
  color: var(--text-muted);
  white-space: nowrap;
}
.crumb-sep {
  color: var(--text-muted);
  flex-shrink: 0;
}
.crumb-current {
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
}
.demo-pill {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  border-radius: var(--radius-pill);
  background: var(--warning-soft);
  border: 1px solid var(--warning-border);
  color: var(--warning);
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.search-trigger {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 34px;
  padding: 0 10px 0 12px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-default);
  background: var(--bg-page);
  color: var(--text-muted);
  font-size: 13px;
  transition: border-color 0.15s ease, background-color 0.15s ease;
}
.search-trigger:hover {
  border-color: var(--border-strong);
  background: var(--bg-surface);
  color: var(--text-body);
}
.search-placeholder {
  margin-right: 14px;
}
.search-kbd {
  font-family: var(--font-mono);
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 5px;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  color: var(--text-secondary);
}

.user-menu {
  position: relative;
}
.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 34px;
  padding: 0 8px 0 5px;
  border-radius: var(--radius-pill);
  border: 1px solid var(--border-default);
  background: var(--bg-surface);
  transition: border-color 0.14s ease, background-color 0.14s ease;
}
.user-trigger:hover {
  border-color: var(--border-strong);
  background: var(--bg-subtle);
}
.user-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--text-primary);
  color: #ffffff;
  font-size: 11px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.user-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
  max-width: 96px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.user-caret {
  color: var(--text-muted);
}

.user-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  width: 196px;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-md);
  padding: 6px;
  z-index: 200;
}
.dropdown-header {
  padding: 8px 10px;
}
.dropdown-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.dropdown-account {
  font-size: 12px;
  color: var(--text-muted);
}
.dropdown-divider {
  height: 1px;
  background: var(--border-subtle);
  margin: 4px 0;
}
.dropdown-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border-radius: var(--radius-sm);
  font-size: 13px;
  color: var(--text-body);
  text-align: left;
}
.dropdown-item:hover {
  background: var(--bg-subtle);
  color: var(--text-primary);
}
.dropdown-item.danger {
  color: var(--danger);
}
.dropdown-item.danger:hover {
  background: var(--danger-soft);
}

.page-main {
  flex: 1;
  padding: 24px;
}
.page-container {
  max-width: 1320px;
  margin: 0 auto;
  width: 100%;
}

.mobile-mask {
  display: none;
}

.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.14s ease;
}
.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

@media (max-width: 960px) {
  .sidebar {
    transform: translateX(-100%);
    width: 248px !important;
  }
  .sidebar.mobile-open {
    transform: translateX(0);
    box-shadow: var(--shadow-lg);
  }
  .mobile-close {
    display: inline-flex;
  }
  .sidebar-bottom {
    display: none;
  }
  .main-column,
  .app-shell.collapsed .main-column {
    margin-left: 0;
  }
  .mobile-trigger {
    display: inline-flex;
  }
  .mobile-mask {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 110;
    background: rgba(15, 23, 42, 0.36);
  }
  .topbar {
    padding: 0 14px;
  }
  .page-main {
    padding: 16px 14px 28px;
  }
  .search-placeholder,
  .search-kbd,
  .user-name {
    display: none;
  }
  .search-trigger {
    padding: 0 9px;
  }
}
</style>
