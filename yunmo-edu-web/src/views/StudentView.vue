<template>
  <div>
    <header class="page-header">
      <div class="page-header-meta">
        <h1>学员管理</h1>
        <p>全面管理在籍学员基础档案、所属班级、学历结构及日常违纪扣分记录。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-primary" @click="openCreate">
          <Plus :size="16" />
          新增学员
        </button>
      </div>
    </header>

    <section class="fusion-card">
      <form class="fusion-filter" @submit.prevent="handleSearch">
        <div class="filter-fields">
          <div class="filter-item" style="min-width: 190px;">
            <label for="stu-name">学员姓名</label>
            <input
              id="stu-name"
              v-model.trim="query.name"
              type="text"
              class="input"
              placeholder="按姓名模糊查询"
            />
          </div>
          <div class="filter-item">
            <label for="stu-degree">最高学历</label>
            <select id="stu-degree" v-model="query.degree" class="select">
              <option value="">全部学历</option>
              <option v-for="d in DEGREE_OPTIONS" :key="d.value" :value="d.value">
                {{ d.label }}
              </option>
            </select>
          </div>
          <div class="filter-item" style="min-width: 210px;">
            <label for="stu-clazz">所属班级</label>
            <select id="stu-clazz" v-model="query.clazzId" class="select">
              <option value="">全部班级</option>
              <option v-for="c in clazzOptions" :key="c.id" :value="c.id">
                {{ c.name }}
              </option>
            </select>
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
          已选 <strong>{{ selectedIds.length }}</strong> 项 · 共 <strong>{{ total }}</strong> 名学员
        </span>
      </div>

      <SkeletonTable v-if="loading" :rows="6" :cols="8" />
      <StateError v-else-if="errorMsg" :message="errorMsg" @retry="fetchStudents" />
      <StateEmpty
        v-else-if="rows.length === 0"
        title="暂无符合条件的学员"
        description="尝试清除筛选条件，或点击右上角录入新学员。"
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
                  aria-label="全选当前页学员"
                  @change="toggleAll"
                />
              </th>
              <th>学员姓名 / 学号</th>
              <th>所属班级</th>
              <th>性别 / 学历</th>
              <th>联系电话</th>
              <th>违纪情况</th>
              <th>更新时间</th>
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
                  :aria-label="`选择学员 ${item.name}`"
                  @change="toggleOne(item.id)"
                />
              </td>
              <td>
                <div class="cell-primary">{{ item.name }}</div>
                <div class="cell-sub cell-mono">{{ item.no || '-' }}</div>
              </td>
              <td>{{ item.clazzName || '未分班' }}</td>
              <td>
                <span>{{ getGenderLabel(item.gender) }}</span>
                <span class="sep-dot">·</span>
                <span>{{ getDegreeLabel(item.degree) }}</span>
              </td>
              <td class="cell-mono">{{ item.phone || '-' }}</td>
              <td>
                <span
                  class="badge"
                  :class="(item.violationCount || 0) > 0 ? 'badge-warning' : 'badge-success'"
                >
                  <span class="badge-dot" />
                  <template v-if="(item.violationCount || 0) > 0">
                    {{ item.violationCount }} 次 / -{{ item.violationScore || 0 }} 分
                  </template>
                  <template v-else>表现良好</template>
                </span>
              </td>
              <td>{{ formatDateTime(item.updateTime) }}</td>
              <td class="col-right">
                <div class="row-actions">
                  <button type="button" class="action-link" @click="openEdit(item)">编辑</button>
                  <button type="button" class="action-link warn" @click="openViolation(item)">违纪</button>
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

    <!-- 新增/编辑学员弹窗 -->
    <ModalDialog
      :open="modalOpen"
      :title="editingId ? '编辑学员档案' : '新增学员档案'"
      subtitle="请确保学号、手机号与身份证号格式准确"
      size="lg"
      :loading="submitting"
      @close="modalOpen = false"
    >
      <form class="form-grid" @submit.prevent="handleSave">
        <div class="form-field">
          <label class="form-label" for="s-name">姓名 <span class="req">*</span></label>
          <input id="s-name" v-model.trim="form.name" type="text" class="input" :class="{ error: errors.name }" />
          <span v-if="errors.name" class="form-error">{{ errors.name }}</span>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-no">学号 <span class="req">*</span></label>
          <input id="s-no" v-model.trim="form.no" type="text" class="input" :class="{ error: errors.no }" placeholder="例如：YM20260908" />
          <span v-if="errors.no" class="form-error">{{ errors.no }}</span>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-gender">性别 <span class="req">*</span></label>
          <select id="s-gender" v-model.number="form.gender" class="select">
            <option v-for="g in GENDER_OPTIONS" :key="g.value" :value="g.value">{{ g.label }}</option>
          </select>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-phone">手机号 <span class="req">*</span></label>
          <input id="s-phone" v-model.trim="form.phone" type="tel" class="input" :class="{ error: errors.phone }" maxlength="11" />
          <span v-if="errors.phone" class="form-error">{{ errors.phone }}</span>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-idcard">身份证号 <span class="req">*</span></label>
          <input id="s-idcard" v-model.trim="form.idCard" type="text" class="input" :class="{ error: errors.idCard }" maxlength="18" />
          <span v-if="errors.idCard" class="form-error">{{ errors.idCard }}</span>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-college">是否院校学员 <span class="req">*</span></label>
          <select id="s-college" v-model.number="form.isCollege" class="select">
            <option v-for="c in COLLEGE_OPTIONS" :key="c.value" :value="c.value">{{ c.label }}</option>
          </select>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-degree">最高学历</label>
          <select id="s-degree" v-model.number="form.degree" class="select">
            <option v-for="d in DEGREE_OPTIONS" :key="d.value" :value="d.value">{{ d.label }}</option>
          </select>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-grad">毕业日期</label>
          <input id="s-grad" v-model="form.graduationDate" type="date" class="input" />
        </div>

        <div class="form-field">
          <label class="form-label" for="s-clazz">所属班级</label>
          <select id="s-clazz" v-model="form.clazzId" class="select">
            <option :value="null">暂未分班</option>
            <option v-for="c in clazzOptions" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>

        <div class="form-field">
          <label class="form-label" for="s-addr">联系地址</label>
          <input id="s-addr" v-model.trim="form.address" type="text" class="input" placeholder="省市区及详细地址" />
        </div>
      </form>

      <template #footer>
        <button type="button" class="btn btn-secondary" :disabled="submitting" @click="modalOpen = false">
          取消
        </button>
        <button type="button" class="btn btn-primary" :disabled="submitting" @click="handleSave">
          <Loader2 v-if="submitting" :size="15" class="spin" />
          {{ editingId ? '保存修改' : '确认录入' }}
        </button>
      </template>
    </ModalDialog>

    <!-- 违纪扣分弹窗 -->
    <ModalDialog
      :open="!!violationTarget"
      title="学员违纪记分"
      :subtitle="`学员：${violationTarget?.name || ''}（当前已违纪 ${violationTarget?.violationCount || 0} 次，累计扣 ${violationTarget?.violationScore || 0} 分）`"
      size="sm"
      :loading="violationLoading"
      @close="violationTarget = null"
    >
      <div class="form-field">
        <label class="form-label" for="v-score">本次扣除分值 <span class="req">*</span></label>
        <input
          id="v-score"
          v-model.number="violationScore"
          type="number"
          min="1"
          max="50"
          class="input"
          placeholder="请输入正整数（如 2、5）"
        />
        <span class="form-hint">提交后将在服务端原子累加违纪次数（+1）与违纪扣分。</span>
      </div>
      <template #footer>
        <button type="button" class="btn btn-secondary" :disabled="violationLoading" @click="violationTarget = null">
          取消
        </button>
        <button type="button" class="btn btn-primary" :disabled="violationLoading" @click="submitViolation">
          <Loader2 v-if="violationLoading" :size="15" class="spin" />
          确认记分
        </button>
      </template>
    </ModalDialog>

    <!-- 删除确认 -->
    <ConfirmDialog
      :open="deleteIds.length > 0"
      title="删除学员档案"
      :message="deleteConfirmText"
      detail="删除后学员记录与违纪历史将一并移除且无法撤销。"
      :loading="deleting"
      @close="deleteIds = []"
      @confirm="confirmDelete"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Loader2, Plus, Search, Trash2 } from 'lucide-vue-next'
import ModalDialog from '@/components/ModalDialog.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import SkeletonTable from '@/components/SkeletonTable.vue'
import StateEmpty from '@/components/StateEmpty.vue'
import StateError from '@/components/StateError.vue'
import { listClazzsApi } from '@/api/clazz'
import {
  createStudentApi,
  deleteStudentsApi,
  getStudentApi,
  pageStudentsApi,
  recordViolationApi,
  updateStudentApi
} from '@/api/student'
import {
  COLLEGE_OPTIONS,
  DEGREE_OPTIONS,
  formatDate,
  formatDateTime,
  GENDER_OPTIONS,
  getDegreeLabel,
  getGenderLabel
} from '@/utils/format'
import { toast } from '@/utils/toast'

const loading = ref(true)
const errorMsg = ref('')
const rows = ref([])
const total = ref(0)
const clazzOptions = ref([])
const selectedIds = ref([])

const query = reactive({
  page: 1,
  pageSize: 10,
  name: '',
  degree: '',
  clazzId: ''
})

const hasFilter = computed(() => Boolean(query.name || query.degree || query.clazzId))
const allSelected = computed(() => rows.value.length > 0 && rows.value.every((r) => selectedIds.value.includes(r.id)))

const modalOpen = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const form = reactive({
  name: '',
  no: '',
  gender: 1,
  phone: '',
  idCard: '',
  isCollege: 1,
  address: '',
  degree: 4,
  graduationDate: '',
  clazzId: null
})
const errors = reactive({ name: '', no: '', phone: '', idCard: '' })

const violationTarget = ref(null)
const violationScore = ref(2)
const violationLoading = ref(false)

const deleteIds = ref([])
const deleteConfirmText = ref('')
const deleting = ref(false)

async function fetchStudents() {
  loading.value = true
  errorMsg.value = ''
  try {
    const params = { page: query.page, pageSize: query.pageSize }
    if (query.name) params.name = query.name
    if (query.degree) params.degree = Number(query.degree)
    if (query.clazzId) params.clazzId = Number(query.clazzId)
    const res = await pageStudentsApi(params)
    rows.value = res?.rows || []
    total.value = res?.total || 0
    selectedIds.value = []
  } catch (err) {
    errorMsg.value = err.message || '获取学员列表失败'
  } finally {
    loading.value = false
  }
}

async function loadClazzOptions() {
  try {
    const list = await listClazzsApi()
    clazzOptions.value = Array.isArray(list) ? list : []
  } catch {
    clazzOptions.value = []
  }
}

function handleSearch() {
  query.page = 1
  fetchStudents()
}

function handleReset() {
  query.name = ''
  query.degree = ''
  query.clazzId = ''
  query.page = 1
  fetchStudents()
}

function onPageChange(p) {
  query.page = p
  fetchStudents()
}

function onPageSizeChange(ps) {
  query.pageSize = ps
  query.page = 1
  fetchStudents()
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
  errors.name = ''
  errors.no = ''
  errors.phone = ''
  errors.idCard = ''
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    no: '',
    gender: 1,
    phone: '',
    idCard: '',
    isCollege: 1,
    address: '',
    degree: 4,
    graduationDate: '',
    clazzId: null
  })
  clearErrors()
  modalOpen.value = true
}

async function openEdit(item) {
  editingId.value = item.id
  clearErrors()
  modalOpen.value = true
  try {
    const detail = (await getStudentApi(item.id)) || item
    Object.assign(form, {
      name: detail.name || '',
      no: detail.no || '',
      gender: Number(detail.gender || 1),
      phone: detail.phone || '',
      idCard: detail.idCard || '',
      isCollege: Number(detail.isCollege ?? 1),
      address: detail.address || '',
      degree: Number(detail.degree || 4),
      graduationDate: formatDate(detail.graduationDate) === '-' ? '' : formatDate(detail.graduationDate),
      clazzId: detail.clazzId ?? null
    })
  } catch (err) {
    toast.error(err.message || '加载学员详情失败')
  }
}

async function handleSave() {
  clearErrors()
  if (!form.name) errors.name = '请输入学员姓名'
  if (!form.no) errors.no = '请输入学号'
  if (!/^1\d{10}$/.test(form.phone)) errors.phone = '请输入 11 位有效手机号'
  if (!form.idCard || form.idCard.length < 15) errors.idCard = '请输入有效的身份证号'
  if (errors.name || errors.no || errors.phone || errors.idCard) return

  submitting.value = true
  try {
    const payload = { ...form, graduationDate: form.graduationDate || null }
    if (editingId.value) {
      await updateStudentApi({ id: editingId.value, ...payload })
      toast.success('学员档案已更新')
    } else {
      await createStudentApi(payload)
      toast.success('新学员录入成功')
    }
    modalOpen.value = false
    await fetchStudents()
  } catch (err) {
    toast.error(err.message || '保存学员信息失败')
  } finally {
    submitting.value = false
  }
}

function openViolation(item) {
  violationTarget.value = item
  violationScore.value = 2
}

async function submitViolation() {
  const score = Number(violationScore.value)
  if (!Number.isInteger(score) || score <= 0) {
    toast.warning('请输入大于 0 的整数扣分值')
    return
  }
  violationLoading.value = true
  try {
    await recordViolationApi(violationTarget.value.id, score)
    toast.success(`已为「${violationTarget.value.name}」记违纪 -${score} 分`)
    violationTarget.value = null
    await fetchStudents()
  } catch (err) {
    toast.error(err.message || '违纪记分失败')
  } finally {
    violationLoading.value = false
  }
}

function askSingleDelete(item) {
  deleteIds.value = [item.id]
  deleteConfirmText.value = `确认删除学员「${item.name}」的档案吗？`
}

function askBatchDelete() {
  deleteIds.value = [...selectedIds.value]
  deleteConfirmText.value = `确认批量删除已选中的 ${deleteIds.value.length} 名学员档案吗？`
}

async function confirmDelete() {
  deleting.value = true
  try {
    await deleteStudentsApi(deleteIds.value)
    toast.success(`已删除 ${deleteIds.value.length} 条学员记录`)
    deleteIds.value = []
    await fetchStudents()
  } catch (err) {
    toast.error(err.message || '删除学员失败')
  } finally {
    deleting.value = false
  }
}

onMounted(() => {
  loadClazzOptions()
  fetchStudents()
})
</script>

<style scoped>
.sep-dot {
  margin: 0 5px;
  color: var(--text-muted);
}
</style>
