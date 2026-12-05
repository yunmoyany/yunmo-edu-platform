<template>
  <div class="login-page">
    <!-- 左侧品牌展示区（桌面端约 42%） -->
    <section class="login-brand-panel" aria-label="产品介绍">
      <div class="brand-panel-inner">
        <BrandLogo dark />

        <div class="brand-copy">
          <span class="brand-tag">一体化教务与师资运营中台</span>
          <h1>让班级、学员与教职工协同井然有序</h1>
          <p>
            YunMo Edu 云墨教务运营平台围绕教培与实训机构核心管理链路打造，统一整合班级排期、学员成长与违纪追踪、组织人事档案、多维统计报表与 AOP 操作审计。
          </p>

          <ul class="brand-highlights">
            <li>
              <CheckCircle2 :size="16" />
              <span>Spring Boot 3 + MyBatis-Plus 稳定 REST 服务与 JWT 无状态鉴权</span>
            </li>
            <li>
              <CheckCircle2 :size="16" />
              <span>融合式数据工作台与多维 ECharts 经营分析视图</span>
            </li>
            <li>
              <CheckCircle2 :size="16" />
              <span>支持 Ctrl / ⌘ + K 全局命令面板与全键盘高效操作</span>
            </li>
          </ul>
        </div>

        <footer class="brand-footer">
          <span>YunMo Edu Platform · v1.0</span>
          <span>Spring Boot 3 · Vue 3 · ECharts</span>
        </footer>
      </div>
    </section>

    <!-- 右侧表单区 -->
    <main class="login-form-panel">
      <div class="login-card">
        <div class="mobile-brand">
          <BrandLogo />
        </div>

        <header class="login-header">
          <h2>欢迎回来</h2>
          <p>请使用教职工账号登录云墨教务运营平台</p>
        </header>

        <div v-if="expiredNotice" class="login-alert">
          <AlertCircle :size="15" />
          <span>当前登录状态已过期，请重新验证身份。</span>
        </div>

        <div v-if="errorMsg" class="login-alert is-error" role="alert">
          <AlertCircle :size="15" />
          <span>{{ errorMsg }}</span>
        </div>

        <form class="login-form" @submit.prevent="handleLogin">
          <div class="form-field">
            <label class="form-label" for="login-username">用户名</label>
            <input
              id="login-username"
              v-model.trim="form.username"
              type="text"
              class="input"
              placeholder="请输入员工用户名（如 admin）"
              autocomplete="username"
              :disabled="submitting"
            />
          </div>

          <div class="form-field">
            <label class="form-label" for="login-password">密码</label>
            <input
              id="login-password"
              v-model="form.password"
              type="password"
              class="input"
              placeholder="请输入登录密码"
              autocomplete="current-password"
              :disabled="submitting"
            />
          </div>

          <button type="submit" class="btn btn-primary login-submit" :disabled="submitting">
            <Loader2 v-if="submitting" :size="16" class="spin" />
            {{ submitting ? '正在验证身份...' : '登录系统' }}
          </button>
        </form>

        <div class="login-divider">
          <span>或无需启动数据库直接预览</span>
        </div>

        <button
          type="button"
          class="btn btn-secondary demo-btn"
          :disabled="submitting"
          @click="enterDemoMode"
        >
          <Sparkles :size="15" />
          进入演示模式体验全部页面
        </button>

        <p class="login-footnote">
          真实登录将请求 <code>/api/login</code>（代理至 <code>localhost:8080</code>）。演示模式仅在浏览器本地运行模拟数据，方便快速预览与展示。
        </p>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { AlertCircle, CheckCircle2, Loader2, Sparkles } from 'lucide-vue-next'
import BrandLogo from '@/components/BrandLogo.vue'
import { loginApi } from '@/api/auth'
import { setAuthSession } from '@/utils/auth'
import { toast } from '@/utils/toast'

const route = useRoute()
const router = useRouter()

const form = reactive({
  username: '',
  password: ''
})
const submitting = ref(false)
const errorMsg = ref('')

const expiredNotice = computed(() => route.query.expired === '1')

async function handleLogin() {
  errorMsg.value = ''
  if (!form.username || !form.password) {
    errorMsg.value = '请输入用户名和密码'
    return
  }

  submitting.value = true
  try {
    const info = await loginApi({
      username: form.username,
      password: form.password
    })
    setAuthSession(info, false)
    toast.success(`欢迎回来，${info.name || info.username}`)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.replace(redirect)
  } catch (err) {
    errorMsg.value = err.message || '登录失败，请检查账号密码或后端服务状态'
  } finally {
    submitting.value = false
  }
}

function enterDemoMode() {
  setAuthSession(
    {
      id: 1,
      username: 'admin',
      name: '林知远',
      token: 'demo-jwt-yunmo-edu-token'
    },
    true
  )
  toast.info('已进入演示模式（本地模拟数据，全功能可交互）')
  router.replace('/dashboard')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 42% 58%;
  background: var(--bg-surface);
}
.login-brand-panel {
  background: radial-gradient(circle at 15% 15%, #202d47 0%, #111827 62%, #0c1220 100%);
  color: #ffffff;
  padding: 40px 44px;
  display: flex;
  flex-direction: column;
}
.brand-panel-inner {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 32px;
}
.brand-copy {
  max-width: 440px;
}
.brand-tag {
  display: inline-block;
  padding: 4px 10px;
  border-radius: var(--radius-pill);
  font-size: 12px;
  font-weight: 500;
  color: #93b4ff;
  background: rgba(53, 106, 230, 0.16);
  border: 1px solid rgba(147, 180, 255, 0.22);
  margin-bottom: 18px;
}
.brand-copy h1 {
  font-size: 30px;
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: -0.02em;
}
.brand-copy p {
  margin-top: 14px;
  font-size: 14px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.72);
}
.brand-highlights {
  list-style: none;
  margin-top: 28px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.brand-highlights li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13.5px;
  color: rgba(255, 255, 255, 0.86);
}
.brand-highlights svg {
  color: #60a5fa;
  flex-shrink: 0;
}
.brand-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.48);
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  padding-top: 18px;
}

.login-form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 24px;
  background: var(--bg-page);
}
.login-card {
  width: 100%;
  max-width: 410px;
  background: var(--bg-surface);
  border: 1px solid var(--border-default);
  border-radius: var(--radius-xl);
  padding: 36px 32px;
  box-shadow: var(--shadow-sm);
}
.mobile-brand {
  display: none;
  margin-bottom: 20px;
}
.login-header h2 {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: var(--text-primary);
}
.login-header p {
  margin-top: 6px;
  font-size: 13.5px;
  color: var(--text-secondary);
}

.login-alert {
  margin-top: 18px;
  padding: 10px 12px;
  border-radius: var(--radius-md);
  font-size: 13px;
  display: flex;
  align-items: flex-start;
  gap: 8px;
  background: var(--warning-soft);
  border: 1px solid var(--warning-border);
  color: var(--warning);
}
.login-alert.is-error {
  background: var(--danger-soft);
  border-color: var(--danger-border);
  color: var(--danger);
}

.login-form {
  margin-top: 22px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.login-submit {
  width: 100%;
  height: 40px;
  margin-top: 4px;
  font-size: 14px;
}

.login-divider {
  margin: 20px 0 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--text-muted);
}
.login-divider::before,
.login-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-default);
}
.demo-btn {
  width: 100%;
  height: 38px;
}
.login-footnote {
  margin-top: 18px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--text-muted);
}
.login-footnote code {
  font-family: var(--font-mono);
  font-size: 11.5px;
  background: var(--bg-subtle);
  padding: 1px 5px;
  border-radius: 4px;
  color: var(--text-body);
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
  }
  .login-brand-panel {
    display: none;
  }
  .mobile-brand {
    display: block;
  }
  .login-card {
    padding: 28px 22px;
  }
}
</style>
