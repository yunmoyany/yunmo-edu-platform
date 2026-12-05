<template>
  <div>
    <header class="page-header">
      <div class="page-header-meta">
        <h1>部门管理</h1>
        <p>维护教研、学工、招生与行政等组织架构单元，保障人员归属清晰。</p>
      </div>
      <div class="page-header-actions">
        <button type="button" class="btn btn-primary" @click="openCreate">
          <Plus :size="16" />
          新增部门
        </button>
      </div>
    </header>

    <section class="fusion-card">
      <div class="fusion-filter">
        <div class="filter-fields">
          <div class="filter-item" style="min-width: 240px; max-width: 320px;">
            <label for="dept-q">部门名称</label>
            <input
              id="dept-q"
              v-model.trim="keyword"
              type="text"
              class="input"
              placeholder="输入关键字即时过滤"
            />
          </div>
        </div>
        <div class="filter-actions">
          <button v-if="keyword" type="button" class="btn btn-secondary" @click="keyword = ''">
            重置
          </button>
          <button type="button" class="btn btn-secondary" :disabled="loading" @click="fetchDepts">
            <RefreshCw :size="14" :class="{ spin: loading }" />
            刷新
          </button>
        </div>
      </div>

      <div class="fusion-toolbar">
        <div class="toolbar-left">
          <span class="toolbar-meta">
            共 <strong>{{ filteredList.length }}</strong> 个部门
            <template v-if="keyword">（总计 {{ list.length }} 个）</template>
          </span>
        </div>
      </div>

      <SkeletonTable v-if="loading" :rows="5" :cols="4" />
      <StateError v-else-if="errorMsg" :message="errorMsg" @retry="fetchDepts" />
      <StateEmpty
        v-else-if="filteredList.length === 0"
        title="暂无匹配的部门记录"
        :description="keyword ? '没有找到包含该关键字的部门，请尝试清除筛选条件。' : '当前尚未创建部门，请点击右上角新增部门。'"
        :action-text="keyword ? '清除筛选' : ''"
        @action="keyword = ''"
      />
      <div v-else class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th style="width: 84px">序号</th>
              <th>部门名称</th>
              <th>创建时间</th>
              <th>最后更新时间</th>
              <th class="col-right" style="width: 160px">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in filteredList" :key="item.id">
              <td class="cell-mono">{{ index + 1 }}</td>
              <td>
                <span class="cell-primary">{{ item.name }}</span>
              </td>
              <td>{{ formatDateTime(item.createTime) }}</td>
              <td>{{ formatDateTime(item.updateTime) }}</td>
              <td class="col-right">
                <div class="row-actions">
                  <button type="button" class="action-link" @click="openEdit(item)">编辑</button>
                  <button type="button" class="action-link danger" @click="askDelete(item)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- 新增/编辑弹窗 -->
    <ModalDialog
      :open="modalOpen"
      :title="editingId ? '编辑部门' : '新增部门'"
      subtitle="部门名称需保持唯一，建议控制在 2-15 个字以内"
      size="sm"
      :loading="submitting"
      @close="modalOpen = false"
    >
      <form @submit.prevent="handleSave">
        <div class="form-field">
          <label class="form-label" for="dept-name-input">
            部门名称 <span class="req">*</span>
          </label>
          <input
            id="dept-name-input"
            v-model.trim="form.name"
            type="text"
            class="input"
            :class="{ error: formError }"
            placeholder="例如：教研中心、学工运营部"
            maxlength="20"
          />
          <span v-if="formError" class="form-error">{{ formError }}</span>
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

    <!-- 删除二次确认 -->
    <ConfirmDialog
      :open="!!deleteTarget"
      title="删除部门"
      :message="`确认删除部门「${deleteTarget?.name || ''}」吗？`"
      detail="删除后不可恢复，原归属该部门的员工将显示为未分配部门。"
      :loading="deleting"
      @close="deleteTarget = null"
      @confirm="confirmDelete"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Loader2, Plus, RefreshCw } from 'lucide-vue-next'
import ModalDialog from '@/components/ModalDialog.vue'
import ConfirmDialog from '@/components/ConfirmDialog.vue'
import SkeletonTable from '@/components/SkeletonTable.vue'
import StateEmpty from '@/components/StateEmpty.vue'
import StateError from '@/components/StateError.vue'
import { createDeptApi, deleteDeptApi, listDeptsApi, updateDeptApi } from '@/api/dept'
import { formatDateTime } from '@/utils/format'
import { toast } from '@/utils/toast'

const list = ref([])
const loading = ref(true)
const errorMsg = ref('')
const keyword = ref('')

const modalOpen = ref(false)
const editingId = ref(null)
const submitting = ref(false)
const form = reactive({ name: '' })
const formError = ref('')

const deleteTarget = ref(null)
const deleting = ref(false)

const filteredList = computed(() => {
  const q = keyword.value.toLowerCase()
  if (!q) return list.value
  return list.value.filter((d) => d.name?.toLowerCase().includes(q))
})

async function fetchDepts() {
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await listDeptsApi()
    list.value = Array.isArray(data) ? data : []
  } catch (err) {
    errorMsg.value = err.message || '获取部门列表失败'
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.name = ''
  formError.value = ''
  modalOpen.value = true
}

function openEdit(item) {
  editingId.value = item.id
  form.name = item.name
  formError.value = ''
  modalOpen.value = true
}

async function handleSave() {
  if (!form.name || form.name.length < 2) {
    formError.value = '请输入 2-20 位有效的部门名称'
    return
  }
  formError.value = ''
  submitting.value = true
  try {
    if (editingId.value) {
      await updateDeptApi({ id: editingId.value, name: form.name })
      toast.success('部门信息已更新')
    } else {
      await createDeptApi({ name: form.name })
      toast.success('部门创建成功')
    }
    modalOpen.value = false
    await fetchDepts()
  } catch (err) {
    toast.error(err.message || '保存部门失败')
  } finally {
    submitting.value = false
  }
}

function askDelete(item) {
  deleteTarget.value = item
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleting.value = true
  try {
    await deleteDeptApi(deleteTarget.value.id)
    toast.success(`已删除部门「${deleteTarget.value.name}」`)
    deleteTarget.value = null
    await fetchDepts()
  } catch (err) {
    toast.error(err.message || '删除部门失败')
  } finally {
    deleting.value = false
  }
}

onMounted(fetchDepts)
</script>
