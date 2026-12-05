<template>
  <div>
    <header class="page-header">
      <div class="page-header-meta">
        <h1>班级管理</h1>
        <p>统一管理班级排期、授课教室、班主任指派及实时开班状态。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-primary" @click="openCreate">
          <Plus :size="16" />
          新增班级
        </button>
      </div>
    </header>

    <section class="fusion-card">
      <form class="fusion-filter" @submit.prevent="handleSearch">
        <div class="filter-fields">
          <div class="filter-item" style="min-width: 210px;">
            <label for="clazz-name">班级名称</label>
            <input
              id="clazz-name"
              v-model.trim="query.name"
              type="text"
              class="input"
              placeholder="输入班级名称关键字"
            />
          </div>
          <div class="filter-item">
            <label for="clazz-begin">时间范围（起）</label>
            <input id="clazz-begin" v-model="query.begin" type="date" class="input" />
          </div>
          <div class="filter-item">
            <label for="clazz-end">时间范围（止）</label>
            <input id="clazz-end" v-model="query.end" type="date" class="input" />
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
          <span class="toolbar-meta">
            当前筛选共 <strong>{{ total }}</strong> 个班级
          </span>
        </div>
        <button type="button" class="btn btn-ghost btn-sm" :disabled="loading" @click="fetchClazzs">
          <RefreshCw :size="14" :class="{ spin: loading }" />
          刷新
        </button>
      </div>

      <SkeletonTable v-if="loading" :rows="6" :cols="7" />
      <StateError v-else-if="errorMsg" :message="errorMsg" @retry="fetchClazzs" />
      <StateEmpty
        v-else-if="rows.length === 0"
        title="暂无符合条件的班级"
        description="您可以清除筛选条件查看全部班级，或点击右上角新建班级。"
        :action-text="hasFilter ? '清除筛选' : ''"
        @action="handleReset"
      />
      <div v-else class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>班级名称</th>
              <th>教室</th>
              <th>学科方向</th>
              <th>班主任</th>
              <th>开班 / 结课日期</th>
              <th>状态</th>
              <th class="col-right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="item.id">
              <td>
                <div class="cell-primary">{{ item.name }}</div>
                <div class="cell-sub">更新于 {{ formatDateTime(item.updateTime) }}</div>
              </td>
              <td>{{ item.room || '-' }}</td>
              <td>{{ getSubjectLabel(item.subject) }}</td>
              <td>{{ item.masterName || '待指派' }}</td>
              <td class="cell-mono">
                {{ formatDate(item.beginDate) }} ~ {{ formatDate(item.endDate) }}
              </td>
              <td>
                <span class="badge" :class="`badge-${getClazzStatusVariant(item.status)}`">
                  <span class="badge-dot" />
                  {{ item.status || '待确认' }}
                </span>
              </td>
              <td class="col-right">
                <div class="row-actions">
                  <button type="button" class="action-link" @click="openEdit(item)">编辑</button>
                  <button type="button" class="action-link danger" @click="deleteTarget = item">删除</button>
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

    <!-- 新增/编辑班级弹窗 -->
    <ModalDialog
      :open="modalOpen"
      :title="editingId ? '编辑班级信息' : '新增班级'"
      subtitle="系统将根据开班与结课日期自动计算班级当前运行状态"
      size="md"
      :loading="submitting"
      @close="modalOpen = false"
    >
      <form class="form-grid" @submit.prevent="handleSave">
        <div class="form-field full">
          <label class="form-label" for="f-cname">班级名称 <span class="req">*</span></label>
          <input
            id="f-cname"
            v-model.trim="form.name"
            type="text"
            class="input"
            :class="{ error: errors.name }"
            placeholder="例如：2026 秋季 Java 全栈精英 01 期"
          />
          <span v-if="errors.name" class="form-error">{{ errors.name }}</span>
        </div>

        <div class="form-field">
          <label class="form-label" for="f-room">授课教室</label>
          <input
            id="f-room"
            v-model.trim="form.room"
            type="text"
            class="input"
            placeholder="例如：云墨楼 A-302"
          />
        </div>

        <div class="form-field">
          <label class="form-label" for="f-subject">学科方向 <span class="req">*</span></label>
          <select id="f-subject" v-model.number="form.subject" class="select">
            <option v-for="s in SUBJECT_OPTIONS" :key="s.value" :value="s.value">
              {{ s.label }}
            </option>
          </select>
        </div>

        <div class="form-field">
          <label class="form-label" for="f-begin">开班日期 <span class="req">*</span></label>
          <input
            id="f-begin"
            v-model="form.beginDate"
            type="date"
            class="input"
            :class="{ error: errors.beginDate }"
          />
          <span v-if="errors.beginDate" class="form-error">{{ errors.beginDate }}</span>
        </div>

        <div class="form-field">
          <label class="form-label" for="f-end">结课日期 <span class="req">*</span></label>
          <input
            id="f-end"
            v-model="form.endDate"
            type="date"
            class="input"
            :class="{ error: errors.endDate }"
          />
          <span v-if="errors.endDate" class="form-error">{{ errors.endDate }}</span>
        </div>

        <div class="form-field full">
          <label class="form-label" for="f-master">班主任</label>
          <select id="f-master" v-model="form.masterId" class="select">
            <option :value="null">暂不指派</option>
            <option v-for="emp in empOptions" :key="emp.id" :value="emp.id">
              {{ emp.name }}（{{ emp.deptName || '未分配部门' }}）
            </option>
          </select>
        </div>
      </form>

      <template #footer>
        <button type="button" class="btn btn-secondary" :disabled="submitting" @click="modalOpen = false">
          取消
        </button>
        <button type="button" class="btn btn-primary" :disabled="submitting" @click="handleSave">
          <Loader2 v-if="submitting" :size="15" class="spin" />
          {{ editingId ? '保存修改' : '确认创建' }}
        </button>
      </template>
    </ModalDialog>

    <ConfirmDialog
      :open="!!deleteTarget"
      title="删除班级"
      :message="`确认删除班级「${deleteTarget?.name || ''}」吗？`"
      detail="删除后无法恢复，请确保班内学员已做好转班或归档处理。"
      :loading="deleting"
      @close="deleteTarget = null"
      @confirm="confirmDelete"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Loader2, Plus, RefreshCw, Search } from 'lucide-vue-next'
import ModalDialog from '@/components/ModalDialog.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import SkeletonTable from '@/components/SkeletonTable.vue'
import StateEmpty from '@/components/StateEmpty.vue'
import StateError from '@/components/StateError.vue'
import { createClazzApi, deleteClazzApi, getClazzApi, pageClazzsApi, updateClazzApi } from '@/api/clazz'
import { listEmpsApi } from '@/api/emp'
import {
  formatDate,
  formatDateTime,
  getClazzStatusVariant,
  getSubjectLabel,
  SUBJECT_OPTIONS
} from '@/utils/format'
import { toast } from '@/utils/toast'

const route = useRoute()

const loading = ref(true)
const errorMsg = ref('')
const rows = ref([])
const total = ref(0)
const empOptions = ref([])

const query = reactive({
  page: 1,
  pageSize: 10,
  name: '',
  begin: '',
  end: ''
})

const hasFilter = computed(() => Boolean(query.name || query.begin || query.end))

const modalOpen = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const form = reactive({
  name: '',
  room: '',
  beginDate: '',
  endDate: '',
  masterId: null,
  subject: 1
})
const errors = reactive({ name: '', beginDate: '', endDate: '' })

const deleteTarget = ref(null)
const deleting = ref(false)

async function fetchClazzs() {
  loading.value = true
  errorMsg.value = ''
  try {
    const params = { page: query.page, pageSize: query.pageSize }
    if (query.name) params.name = query.name
    if (query.begin) params.begin = query.begin
    if (query.end) params.end = query.end
    const res = await pageClazzsApi(params)
    rows.value = res?.rows || []
    total.value = res?.total || 0
  } catch (err) {
    errorMsg.value = err.message || '加载班级数据失败'
  } finally {
    loading.value = false
  }
}

async function loadEmps() {
  try {
    const list = await listEmpsApi()
    empOptions.value = Array.isArray(list) ? list : []
  } catch {
    empOptions.value = []
  }
}

function handleSearch() {
  query.page = 1
  fetchClazzs()
}

function handleReset() {
  query.name = ''
  query.begin = ''
  query.end = ''
  query.page = 1
  fetchClazzs()
}

function onPageChange(p) {
  query.page = p
  fetchClazzs()
}

function onPageSizeChange(ps) {
  query.pageSize = ps
  query.page = 1
  fetchClazzs()
}

function resetErrors() {
  errors.name = ''
  errors.beginDate = ''
  errors.endDate = ''
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', room: '', beginDate: '', endDate: '', masterId: null, subject: 1 })
  resetErrors()
  modalOpen.value = true
}

async function openEdit(item) {
  editingId.value = item.id
  resetErrors()
  modalOpen.value = true
  try {
    const detail = (await getClazzApi(item.id)) || item
    Object.assign(form, {
      name: detail.name || '',
      room: detail.room || '',
      beginDate: formatDate(detail.beginDate) === '-' ? '' : formatDate(detail.beginDate),
      endDate: formatDate(detail.endDate) === '-' ? '' : formatDate(detail.endDate),
      masterId: detail.masterId ?? null,
      subject: Number(detail.subject || 1)
    })
  } catch (err) {
    toast.error(err.message || '加载班级详情失败')
  }
}

async function handleSave() {
  resetErrors()
  if (!form.name) errors.name = '请输入班级名称'
  if (!form.beginDate) errors.beginDate = '请选择开班日期'
  if (!form.endDate) errors.endDate = '请选择结课日期'
  if (form.beginDate && form.endDate && form.endDate < form.beginDate) {
    errors.endDate = '结课日期不能早于开班日期'
  }
  if (errors.name || errors.beginDate || errors.endDate) return

  submitting.value = true
  try {
    const payload = { ...form }
    if (editingId.value) {
      await updateClazzApi({ id: editingId.value, ...payload })
      toast.success('班级信息已更新')
    } else {
      await createClazzApi(payload)
      toast.success('班级创建成功')
    }
    modalOpen.value = false
    await fetchClazzs()
  } catch (err) {
    toast.error(err.message || '保存班级失败')
  } finally {
    submitting.value = false
  }
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteClazzApi(deleteTarget.value.id)
    toast.success(`已删除班级「${deleteTarget.value.name}」`)
    deleteTarget.value = null
    await fetchClazzs()
  } catch (err) {
    toast.error(err.message || '删除班级失败')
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
      fetchClazzs()
    }
  },
  { immediate: true }
)

onMounted(() => {
  loadEmps()
  if (!route.query.q) {
    fetchClazzs()
  }
})
</script>
