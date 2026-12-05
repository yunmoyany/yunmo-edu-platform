<template>
  <div>
    <header class="page-header">
      <div class="page-header-meta">
        <h1>操作审计日志</h1>
        <p>由后端 Spring AOP 环绕切面自动采集，完整追踪接口调用人、参数、返回值与执行耗时。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-secondary" :disabled="loading" @click="fetchLogs">
          <RefreshCw :size="15" :class="{ spin: loading }" />
          刷新日志
        </button>
      </div>
    </header>

    <section class="fusion-card">
      <div class="fusion-toolbar">
        <span class="toolbar-meta">
          共记录 <strong>{{ total }}</strong> 条审计流水（按操作时间倒序）
        </span>
        <span class="toolbar-meta">已自动排除登录、查日志与改密码接口</span>
      </div>

      <SkeletonTable v-if="loading" :rows="7" :cols="6" />
      <StateError v-else-if="errorMsg" :message="errorMsg" @retry="fetchLogs" />
      <StateEmpty
        v-else-if="rows.length === 0"
        title="暂无操作审计日志"
        description="执行任意业务增删改操作后，AOP 切面会自动在此记录流水。"
      />
      <div v-else class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>操作人</th>
              <th>调用控制器 / 方法</th>
              <th>参数摘要</th>
              <th>执行耗时</th>
              <th>操作时间</th>
              <th class="col-right">详情</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="item.id">
              <td>
                <div class="cell-primary">{{ item.operateEmpName || `员工 #${item.operateEmpId ?? '-'}` }}</div>
                <div class="cell-sub cell-mono">ID: {{ item.operateEmpId ?? '-' }}</div>
              </td>
              <td>
                <div class="cell-mono method-badge">
                  {{ shortClassName(item.className) }}.<strong>{{ item.methodName }}()</strong>
                </div>
                <div class="cell-sub cell-mono">{{ item.className }}</div>
              </td>
              <td>
                <div class="param-preview cell-mono">{{ item.methodParams || '-' }}</div>
              </td>
              <td>
                <span class="badge" :class="costBadgeClass(item.costTime)">
                  <span class="badge-dot" />
                  {{ item.costTime ?? 0 }} ms
                </span>
              </td>
              <td class="cell-mono">{{ formatDateTime(item.operateTime) }}</td>
              <td class="col-right">
                <button type="button" class="action-link" @click="activeLog = item">
                  查看报文
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <PaginationBar
        v-if="!loading && !errorMsg && total > 0"
        :total="total"
        :page="page"
        :page-size="pageSize"
        @update:page="onPageChange"
        @update:page-size="onPageSizeChange"
      />
    </section>

    <!-- 报文详情抽屉 -->
    <ModalDialog
      :open="!!activeLog"
      variant="drawer"
      size="md"
      title="审计报文详情"
      :subtitle="activeLog ? `${shortClassName(activeLog.className)}.${activeLog.methodName}()` : ''"
      @close="activeLog = null"
    >
      <div v-if="activeLog" class="log-detail">
        <div class="detail-meta-grid">
          <div class="meta-item">
            <span class="meta-k">操作人</span>
            <span class="meta-v">{{ activeLog.operateEmpName || `#${activeLog.operateEmpId ?? '-'}` }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-k">执行耗时</span>
            <span class="meta-v cell-mono">{{ activeLog.costTime ?? 0 }} ms</span>
          </div>
          <div class="meta-item">
            <span class="meta-k">操作时间</span>
            <span class="meta-v cell-mono">{{ formatDateTime(activeLog.operateTime) }}</span>
          </div>
          <div class="meta-item full">
            <span class="meta-k">完整类名</span>
            <span class="meta-v cell-mono">{{ activeLog.className }}</span>
          </div>
        </div>

        <div class="code-block-wrap">
          <div class="code-header">
            <span>请求入参（Method Params）</span>
            <button type="button" class="action-link" @click="copyText(activeLog.methodParams)">复制</button>
          </div>
          <pre class="code-box">{{ prettyJson(activeLog.methodParams) }}</pre>
        </div>

        <div class="code-block-wrap">
          <div class="code-header">
            <span>返回结果（Return Value）</span>
            <button type="button" class="action-link" @click="copyText(activeLog.returnValue)">复制</button>
          </div>
          <pre class="code-box">{{ prettyJson(activeLog.returnValue) }}</pre>
        </div>
      </div>
    </ModalDialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { RefreshCw } from 'lucide-vue-next'
import ModalDialog from '@/components/ModalDialog.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import SkeletonTable from '@/components/SkeletonTable.vue'
import StateEmpty from '@/components/StateEmpty.vue'
import StateError from '@/components/StateError.vue'
import { pageLogsApi } from '@/api/log'
import { formatDateTime, shortClassName } from '@/utils/format'
import { toast } from '@/utils/toast'

const loading = ref(true)
const errorMsg = ref('')
const rows = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const activeLog = ref(null)

async function fetchLogs() {
  loading.value = true
  errorMsg.value = ''
  try {
    const res = await pageLogsApi({ page: page.value, pageSize: pageSize.value })
    rows.value = res?.rows || []
    total.value = res?.total || 0
  } catch (err) {
    errorMsg.value = err.message || '加载操作日志失败'
  } finally {
    loading.value = false
  }
}

function onPageChange(p) {
  page.value = p
  fetchLogs()
}

function onPageSizeChange(ps) {
  pageSize.value = ps
  page.value = 1
  fetchLogs()
}

function costBadgeClass(ms) {
  const val = Number(ms || 0)
  if (val >= 200) return 'badge-danger'
  if (val >= 80) return 'badge-warning'
  return 'badge-success'
}

function prettyJson(raw) {
  if (!raw) return 'null'
  try {
    return JSON.stringify(JSON.parse(raw), null, 2)
  } catch {
    return String(raw)
  }
}

async function copyText(text) {
  try {
    await navigator.clipboard.writeText(text || '')
    toast.success('已复制到剪贴板')
  } catch {
    toast.error('复制失败，请手动选中复制')
  }
}

onMounted(fetchLogs)
</script>

<style scoped>
.method-badge {
  color: var(--text-primary);
}
.param-preview {
  max-width: 260px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-secondary);
}
.log-detail {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.detail-meta-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  padding: 14px;
  border-radius: var(--radius-md);
  background: var(--bg-page);
  border: 1px solid var(--border-subtle);
}
.meta-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.meta-item.full {
  grid-column: 1 / -1;
}
.meta-k {
  font-size: 11.5px;
  color: var(--text-muted);
}
.meta-v {
  font-size: 13px;
  color: var(--text-primary);
  word-break: break-all;
}
.code-block-wrap {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.code-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--text-secondary);
}
.code-box {
  margin: 0;
  padding: 12px 14px;
  border-radius: var(--radius-md);
  background: #0f172a;
  color: #e2e8f0;
  font-family: var(--font-mono);
  font-size: 12px;
  line-height: 1.6;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
