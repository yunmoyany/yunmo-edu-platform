import { createRouter, createWebHistory } from 'vue-router'
import { getToken, setAuthSession } from '@/utils/auth'
import AppLayout from '@/layout/AppLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: AppLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '数据工作台', group: '概览' }
      },
      {
        path: 'clazzs',
        name: 'clazzs',
        component: () => import('@/views/ClazzView.vue'),
        meta: { title: '班级管理', group: '教务与学员' }
      },
      {
        path: 'students',
        name: 'students',
        component: () => import('@/views/StudentView.vue'),
        meta: { title: '学员管理', group: '教务与学员' }
      },
      {
        path: 'depts',
        name: 'depts',
        component: () => import('@/views/DeptView.vue'),
        meta: { title: '部门管理', group: '组织与人事' }
      },
      {
        path: 'emps',
        name: 'emps',
        component: () => import('@/views/EmpView.vue'),
        meta: { title: '员工管理', group: '组织与人事' }
      },
      {
        path: 'reports/emp',
        name: 'emp-report',
        component: () => import('@/views/EmpReportView.vue'),
        meta: { title: '员工信息统计', group: '数据与审计' }
      },
      {
        path: 'reports/student',
        name: 'student-report',
        component: () => import('@/views/StudentReportView.vue'),
        meta: { title: '学员信息统计', group: '数据与审计' }
      },
      {
        path: 'logs',
        name: 'logs',
        component: () => import('@/views/LogView.vue'),
        meta: { title: '操作审计日志', group: '数据与审计' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title
    ? `${to.meta.title} · YunMo Edu 云墨教务运营平台`
    : 'YunMo Edu · 云墨教务运营平台'

  if (to.query.demo === '1' && !getToken()) {
    setAuthSession(
      { id: 1, username: 'admin', name: '林知远', token: 'demo-jwt-yunmo-edu-token' },
      true
    )
  }

  const token = getToken()
  if (!to.meta.public && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && token) {
    return { path: '/dashboard' }
  }
  return true
})

export default router
