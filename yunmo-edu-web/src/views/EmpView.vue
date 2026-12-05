<template>
  <div>
    <header class="page-header">
      <div class="page-header-meta">
        <h1>员工管理</h1>
        <p>管理教职工基础档案、岗位归属、头像素材及多段工作经历记录。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-primary" @click="openCreate">
          <Plus :size="16" />
          新增员工
        </button>
      </div>
    </header>

    <section class="fusion-card">
      <form class="fusion-filter" @submit.prevent="handleSearch">
        <div class="filter-fields">
          <div class="filter-item" style="min-width: 190px;">
            <label for="emp-name">员工姓名</label>
            <input
              id="emp-name"
              v-model.trim="query.name"
              type="text"
              class="input"
              placeholder="输入员工姓名"
            />
          </div>
          <div class="filter-item">
            <label for="emp-gender">性别</label>
            <select id="emp-gender" v-model="query.gender" class="select">
              <option value="">全部</option>
              <option v-for="g in GENDER_OPTIONS" :key="g.value" :value="g.value">{{ g.label }}</option>
            </select>
          </div>
          <div class="filter-item">
            <label for="emp-begin">入职日期（起）</label>
            <input id="emp-begin" v-model="query.begin" type="date" class="input" />
          </div>
          <div class="filter-item">
            <label for="emp-end">入职日期（止）</label>
            <input id="emp-end" v-model="query.end" type="date" class="input" />
          </div>
        </div>
        <div class="filter-actions">
          <button type="submit" class="btn btn-brand">
            <Search :size="14" />
            查询
          </button>
          <button type="button" class="btn btn-secondary" @click="handleReset">重置</button>
        </div>
      </form>

      <div class="fusion-toolbar">
        <div class="toolbar-left">
          <button
            type="button"
            class="btn btn-danger-outline btn-sm"
            :disabled="selectedIds.length === 0"
            @click="askBatchDelete"
          >
            <Trash2 :size="14" />
            批量删除{{ selectedIds.length ? ` (${selectedIds.length})` : '' }}
          </button>
        </div>
        <span class="toolbar-meta">
          已选 <strong>{{ selectedIds.length }}</strong> 项 · 共 <strong>{{ total }}</strong> 位教职工
        </span>
      </div>

      <SkeletonTable v-if="loading" :rows="6" :cols="7" />
      <StateError v-else-if="errorMsg" :message="errorMsg" @retry="fetchEmps" />
      <StateEmpty
        v-else-if="rows.length === 0"
        title="暂无匹配的员工档案"
        description="您可以调整筛选条件，或点击右上角新增教职工。"
        :action-text="hasFilter ? '清除筛选' : ''"
        @action="handleReset"
      />
      <div v-else class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th class="col-check">
                <input
                  type="checkbox"
                  class="checkbox"
                  :checked="allSelected"
                  aria-label="全选当前页员工"
                  @change="toggleAll"
                />
              </th>
              <th>员工信息</th>
              <th>性别</th>
              <th>岗位 / 部门</th>
              <th>入职日期</th>
              <th>月薪</th>
              <th class="col-right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="item.id">
              <td class="col-check">
                <input
                  type="checkbox"
                  class="checkbox"
                  :checked="selectedIds.includes(item.id)"
                  :aria-label="`选择员工 ${item.name}`"
                  @change="toggleOne(item.id)"
                />
              </td>
              <td>
                <div class="emp-cell">
                  <img v-if="item.image" :src="item.image" :alt="item.name" class="emp-avatar-img" />
                  <span v-else class="emp-avatar-fallback">{{ getInitials(item.name) }}</span>
                  <div>
                    <div class="cell-primary">{{ item.name }}</div>
                    <div class="cell-sub cell-mono">@{{ item.username }} · {{ item.phone || '-' }}</div>
                  </div>
                </div>
              </td>
              <td>{{ getGenderLabel(item.gender) }}</td>
              <td>
                <span class="badge badge-brand">{{ getJobLabel(item.job) }}</span>
                <span class="dept-text">{{ item.deptName || '未分配' }}</span>
              </td>
              <td class="cell-mono">{{ formatDate(item.entryDate) }}</td>
              <td class="cell-mono">{{ formatCurrency(item.salary) }}</td>
              <td class="col-right">
                <div class="row-actions">
                  <button type="button" class="action-link" @click="openEdit(item)">编辑</button>
                  <button type="button" class="action-link danger" @click="askSingleDelete(item)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <PaginationBar
        v-if="!loading && !errorMsg && total > 0"
        :total="total"
        :page="query.page"
        :page-size="query.pageSize"
        @update:page="onPageChange"
        @update:page-size="onPageSizeChange"
      />
    </section>

    <!-- 抽屉式新增/编辑员工表单 -->
    <ModalDialog
      :open="drawerOpen"
      variant="drawer"
      size="lg"
      :title="editingId ? '编辑员工档案' : '新增员工档案'"
      subtitle="支持上传员工头像，并可动态维护多段过往工作经历"
      :loading="submitting"
      @close="drawerOpen = false"
    >
      <form class="emp-form" @submit.prevent="handleSave">
        <!-- 头像上传区 -->
        <div class="avatar-row">
          <div class="avatar-preview">
            <img v-if="form.image" :src="form.image" alt="员工头像预览" />
            <span v-else>{{ getInitials(form.name || 'YM') }}</span>
          </div>
          <div class="avatar-controls">
            <label class="btn btn-secondary btn-sm upload-btn">
              <Upload :size="14" />
              {{ uploading ? '上传中...' : '上传头像 (OSS)' }}
              <input
                type="file"
                accept="image/*"
                hidden
                :disabled="uploading"
                @change="handleAvatarChange"
              />
            </label>
            <button v-if="form.image" type="button" class="btn btn-ghost btn-sm" @click="form.image = ''">
              移除头像
            </button>
            <p class="form-hint">支持 JPG / PNG 格式，单张不超过 10MB。</p>
          </div>
        </div>

        <div class="form-grid">
          <div class="form-field">
            <label class="form-label" for="e-username">登录用户名 <span class="req">*</span></label>
            <input
              id="e-username"
              v-model.trim="form.username"
              type="text"
              class="input"
              :class="{ error: errors.username }"
              placeholder="2-20 位字母或数字"
            />
            <span v-if="errors.username" class="form-error">{{ errors.username }}</span>
          </div>

          <div class="form-field">
            <label class="form-label" for="e-name">真实姓名 <span class="req">*</span></label>
            <input
              id="e-name"
              v-model.trim="form.name"
              type="text"
              class="input"
              :class="{ error: errors.name }"
              placeholder="请输入员工姓名"
            />
            <span v-if="errors.name" class="form-error">{{ errors.name }}</span>
          </div>

          <div class="form-field">
            <label class="form-label" for="e-gender">性别 <span class="req">*</span></label>
            <select id="e-gender" v-model.number="form.gender" class="select">
              <option v-for="g in GENDER_OPTIONS" :key="g.value" :value="g.value">{{ g.label }}</option>
            </select>
          </div>

          <div class="form-field">
            <label class="form-label" for="e-phone">手机号 <span class="req">*</span></label>
            <input
              id="e-phone"
              v-model.trim="form.phone"
              type="tel"
              class="input"
              :class="{ error: errors.phone }"
              maxlength="11"
            />
            <span v-if="errors.phone" class="form-error">{{ errors.phone }}</span>
          </div>

          <div class="form-field">
            <label class="form-label" for="e-job">职位</label>
            <select id="e-job" v-model.number="form.job" class="select">
              <option v-for="j in JOB_OPTIONS" :key="j.value" :value="j.value">{{ j.label }}</option>
            </select>
          </div>

          <div class="form-field">
            <label class="form-label" for="e-dept">所属部门</label>
            <select id="e-dept" v-model="form.deptId" class="select">
              <option :value="null">暂未分配</option>
              <option v-for="d in deptOptions" :key="d.id" :value="d.id">{{ d.name }}</option>
            </select>
          </div>

          <div class="form-field">
            <label class="form-label" for="e-salary">月薪（元）</label>
            <input id="e-salary" v-model.number="form.salary" type="number" min="0" class="input" placeholder="例如：15000" />
          </div>

          <div class="form-field">
            <label class="form-label" for="e-entry">入职日期</label>
            <input id="e-entry" v-model="form.entryDate" type="date" class="input" />
          </div>
        </div>

        <!-- 工作经历动态子表单 -->
        <div class="expr-section">
          <div class="expr-header">
            <div>
              <h4>工作经历</h4>
              <p>可记录入职前的相关教研或企业履历</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm" @click="addExpr">
              <Plus :size="14" />
              添加经历
            </button>
          </div>

          <div v-if="form.exprList.length === 0" class="expr-empty">
            暂未填写工作经历，点击右上角「添加经历」录入。
          </div>

          <div v-for="(expr, idx) in form.exprList" :key="idx" class="expr-card">
            <div class="expr-grid">
              <div class="form-field">
                <label class="form-label">开始日期</label>
                <input v-model="expr.begin" type="date" class="input" />
              </div>
              <div class="form-field">
                <label class="form-label">结束日期</label>
                <input v-model="expr.end" type="date" class="input" />
              </div>
              <div class="form-field">
                <label class="form-label">所在单位</label>
                <input v-model.trim="expr.company" type="text" class="input" placeholder="公司或机构名称" />
              </div>
              <div class="form-field">
                <label class="form-label">担任职位</label>
                <input v-model.trim="expr.job" type="text" class="input" placeholder="职位头衔" />
              </div>
            </div>
            <button
              type="button"
              class="btn btn-ghost btn-icon expr-remove"
              aria-label="删除此条经历"
              @click="removeExpr(idx)"
            >
              <Trash2 :size="15" />
            </button>
          </div>
        </div>
      </form>

      <template #footer>
        <button type="button" class="btn btn-secondary" :disabled="submitting" @click="drawerOpen = false">
          取消
        </button>
        <button type="button" class="btn btn-primary" :disabled="submitting" @click="handleSave">
          <Loader2 v-if="submitting" :size="15" class="spin" />
          {{ editingId ? '保存修改' : '确认创建' }}
        </button>
      </template>
    </ModalDialog>

    <ConfirmDialog
      :open="deleteIds.length > 0"
      title="删除员工档案"
      :message="deleteConfirmText"
      detail="删除员工将同步清理其关联的工作经历记录，且不可撤销。"
      :loading="deleting"
      @close="deleteIds = []"
      @confirm="confirmDelete"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Loader2, Plus, Search, Trash2, Upload } from 'lucide-vue-next'
import ModalDialog from '@/components/ModalDialog.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import SkeletonTable from '@/components/SkeletonTable.vue'
import StateEmpty from '@/components/StateEmpty.vue'
import StateError from '@/components/StateError.vue'
import { listDeptsApi } from '@/api/dept'
import {
  createEmpApi,
  deleteEmpsApi,
  getEmpApi,
  pageEmpsApi,
  updateEmpApi,
  uploadAvatarApi
} from '@/api/emp'
import {
  formatCurrency,
  formatDate,
  GENDER_OPTIONS,
  getGenderLabel,
  getInitials,
  getJobLabel,
  JOB_OPTIONS
} from '@/utils/format'
import { toast } from '@/utils/toast'

const route = useRoute()

const loading = ref(true)
const errorMsg = ref('')
const rows = ref([])
const total = ref(0)
const deptOptions = ref([])
const selectedIds = ref([])

const query = reactive({
  page: 1,
  pageSize: 10,
  name: '',
  gender: '',
  begin: '',
  end: ''
})

const hasFilter = computed(() => Boolean(query.name || query.gender || query.begin || query.end))
const allSelected = computed(() => rows.value.length > 0 && rows.value.every((r) => selectedIds.value.includes(r.id)))

const drawerOpen = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const uploading = ref(false)

const form = reactive({
  username: '',
  name: '',
  gender: 1,
  phone: '',
  job: 2,
  salary: 12000,
  image: '',
  entryDate: '',
  deptId: null,
  exprList: []
})
const errors = reactive({ username: '', name: '', phone: '' })

const deleteIds = ref([])
const deleteConfirmText = ref('')
const deleting = ref(false)

async function fetchEmps() {
  loading.value = true
  errorMsg.value = ''
  try {
    const params = { page: query.page, pageSize: query.pageSize }
    if (query.name) params.name = query.name
    if (query.gender) params.gender = Number(query.gender)
    if (query.begin && query.end) {
      params.begin = query.begin
      params.end = query.end
    }
    const res = await pageEmpsApi(params)
    rows.value = res?.rows || []
    total.value = res?.total || 0
    selectedIds.value = []
  } catch (err) {
    errorMsg.value = err.message || '加载员工数据失败'
  } finally {
    loading.value = false
  }
}

async function loadDeptOptions() {
  try {
    const list = await listDeptsApi()
    deptOptions.value = Array.isArray(list) ? list : []
  } catch {
    deptOptions.value = []
  }
}

function handleSearch() {
  if ((query.begin && !query.end) || (!query.begin && query.end)) {
    toast.warning('按入职日期筛选时请同时选择起始与结束日期')
    return
  }
  query.page = 1
  fetchEmps()
}

function handleReset() {
  query.name = ''
  query.gender = ''
  query.begin = ''
  query.end = ''
  query.page = 1
  fetchEmps()
}

function onPageChange(p) {
  query.page = p
  fetchEmps()
}

function onPageSizeChange(ps) {
  query.pageSize = ps
  query.page = 1
  fetchEmps()
}

function toggleAll(e) {
  selectedIds.value = e.target.checked ? rows.value.map((r) => r.id) : []
}

function toggleOne(id) {
  if (selectedIds.value.includes(id)) {
    selectedIds.value = selectedIds.value.filter((x) => x !== id)
  } else {
    selectedIds.value = [...selectedIds.value, id]
  }
}

function clearErrors() {
  errors.username = ''
  errors.name = ''
  errors.phone = ''
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    username: '',
    name: '',
    gender: 1,
    phone: '',
    job: 2,
    salary: 12000,
    image: '',
    entryDate: '',
    deptId: null,
    exprList: []
  })
  clearErrors()
  drawerOpen.value = true
}

async function openEdit(item) {
  editingId.value = item.id
  clearErrors()
  drawerOpen.value = true
  try {
    const detail = (await getEmpApi(item.id)) || item
    Object.assign(form, {
      username: detail.username || '',
      name: detail.name || '',
      gender: Number(detail.gender || 1),
      phone: detail.phone || '',
      job: Number(detail.job || 2),
      salary: detail.salary ?? 0,
      image: detail.image || '',
      entryDate: formatDate(detail.entryDate) === '-' ? '' : formatDate(detail.entryDate),
      deptId: detail.deptId ?? null,
      exprList: Array.isArray(detail.exprList)
        ? detail.exprList.map((e) => ({
            begin: formatDate(e.begin) === '-' ? '' : formatDate(e.begin),
            end: formatDate(e.end) === '-' ? '' : formatDate(e.end),
            company: e.company || '',
            job: e.job || ''
          }))
        : []
    })
  } catch (err) {
    toast.error(err.message || '加载员工详情失败')
  }
}

function addExpr() {
  form.exprList.push({ begin: '', end: '', company: '', job: '' })
}

function removeExpr(idx) {
  form.exprList.splice(idx, 1)
}

async function handleAvatarChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const url = await uploadAvatarApi(file)
    form.image = url
    toast.success('头像上传成功')
  } catch (err) {
    toast.error(err.message || '头像上传失败，请检查 OSS 配置')
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}

async function handleSave() {
  clearErrors()
  if (!form.username || form.username.length < 2) errors.username = '请输入至少 2 位用户名'
  if (!form.name) errors.name = '请输入员工姓名'
  if (!/^1\d{10}$/.test(form.phone)) errors.phone = '请输入 11 位有效手机号'
  if (errors.username || errors.name || errors.phone) return

  submitting.value = true
  try {
    const cleanedExprs = form.exprList
      .filter((e) => e.company || e.job || e.begin || e.end)
      .map((e) => ({
        begin: e.begin || null,
        end: e.end || null,
        company: e.company,
        job: e.job
      }))
    const payload = {
      ...form,
      entryDate: form.entryDate || null,
      exprList: cleanedExprs
    }
    if (editingId.value) {
      await updateEmpApi({ id: editingId.value, ...payload })
      toast.success('员工档案已更新')
    } else {
      await createEmpApi(payload)
      toast.success('新员工创建成功（初始密码默认由后端生成）')
    }
    drawerOpen.value = false
    await fetchEmps()
  } catch (err) {
    toast.error(err.message || '保存员工信息失败')
  } finally {
    submitting.value = false
  }
}

function askSingleDelete(item) {
  deleteIds.value = [item.id]
  deleteConfirmText.value = `确认删除员工「${item.name}」吗？`
}

function askBatchDelete() {
  deleteIds.value = [...selectedIds.value]
  deleteConfirmText.value = `确认批量删除已选中的 ${deleteIds.value.length} 位员工吗？`
}

async function confirmDelete() {
  deleting.value = true
  try {
    await deleteEmpsApi(deleteIds.value)
    toast.success(`已删除 ${deleteIds.value.length} 位员工`)
    deleteIds.value = []
    await fetchEmps()
  } catch (err) {
    toast.error(err.message || '删除员工失败')
  } finally {
    deleting.value = false
  }
}

watch(
  () => route.query.q,
  (val) => {
    if (typeof val === 'string') {
      query.name = val
      query.page = 1
      fetchEmps()
    }
  },
  { immediate: true }
)

onMounted(() => {
  loadDeptOptions()
  if (!route.query.q) {
    fetchEmps()
  }
})
</script>

<style scoped>
.emp-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}
.emp-avatar-img,
.emp-avatar-fallback {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  flex-shrink: 0;
}
.emp-avatar-img {
  object-fit: cover;
  border: 1px solid var(--border-default);
}
.emp-avatar-fallback {
  background: var(--bg-subtle);
  color: var(--text-primary);
  border: 1px solid var(--border-default);
  font-size: 12px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.dept-text {
  margin-left: 8px;
  font-size: 13px;
  color: var(--text-secondary);
}

.emp-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.avatar-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  border-radius: var(--radius-md);
  background: var(--bg-page);
  border: 1px solid var(--border-subtle);
}
.avatar-preview {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--text-primary);
  color: #ffffff;
  font-size: 17px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}
.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.avatar-controls {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 10px;
}
.avatar-controls .form-hint {
  width: 100%;
}
.upload-btn {
  cursor: pointer;
}

.expr-section {
  border-top: 1px solid var(--border-subtle);
  padding-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.expr-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.expr-header h4 {
  font-size: 14.5px;
  font-weight: 600;
  color: var(--text-primary);
}
.expr-header p {
  font-size: 12px;
  color: var(--text-secondary);
}
.expr-empty {
  padding: 16px;
  border-radius: var(--radius-md);
  border: 1px dashed var(--border-strong);
  text-align: center;
  font-size: 13px;
  color: var(--text-muted);
}
.expr-card {
  position: relative;
  padding: 14px 44px 14px 14px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-default);
  background: #fafbfd;
}
.expr-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 12px;
}
.expr-remove {
  position: absolute;
  top: 10px;
  right: 8px;
  color: var(--danger);
}
@media (max-width: 640px) {
  .expr-grid {
    grid-template-columns: 1fr;
  }
}
</style>
