<template>
  <ModalDialog
    :open="open"
    title="修改登录密码"
    subtitle="修改成功后将重新验证登录凭证"
    size="sm"
    :loading="submitting"
    @close="handleClose"
  >
    <form class="pwd-form" @submit.prevent="handleSubmit">
      <div class="form-field">
        <label class="form-label" for="old-pwd">当前密码 <span class="req">*</span></label>
        <input
          id="old-pwd"
          v-model="form.oldPwd"
          type="password"
          class="input"
          :class="{ error: errors.oldPwd }"
          placeholder="请输入当前密码"
          autocomplete="current-password"
        />
        <span v-if="errors.oldPwd" class="form-error">{{ errors.oldPwd }}</span>
      </div>

      <div class="form-field">
        <label class="form-label" for="new-pwd">新密码 <span class="req">*</span></label>
        <input
          id="new-pwd"
          v-model="form.newPwd"
          type="password"
          class="input"
          :class="{ error: errors.newPwd }"
          placeholder="至少 6 位字符"
          autocomplete="new-password"
        />
        <span v-if="errors.newPwd" class="form-error">{{ errors.newPwd }}</span>
      </div>

      <div class="form-field">
        <label class="form-label" for="confirm-pwd">确认新密码 <span class="req">*</span></label>
        <input
          id="confirm-pwd"
          v-model="form.confirmPwd"
          type="password"
          class="input"
          :class="{ error: errors.confirmPwd }"
          placeholder="再次输入新密码"
          autocomplete="new-password"
        />
        <span v-if="errors.confirmPwd" class="form-error">{{ errors.confirmPwd }}</span>
      </div>
    </form>

    <template #footer>
      <button type="button" class="btn btn-secondary" :disabled="submitting" @click="handleClose">
        取消
      </button>
      <button type="button" class="btn btn-primary" :disabled="submitting" @click="handleSubmit">
        <Loader2 v-if="submitting" :size="15" class="spin" />
        确认修改
      </button>
    </template>
  </ModalDialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { Loader2 } from 'lucide-vue-next'
import ModalDialog from './ModalDialog.vue'
import { updatePwdApi } from '@/api/auth'
import { toast } from '@/utils/toast'

const props = defineProps({
  open: { type: Boolean, default: false }
})
const emit = defineEmits(['close', 'success'])

const submitting = ref(false)
const form = reactive({ oldPwd: '', newPwd: '', confirmPwd: '' })
const errors = reactive({ oldPwd: '', newPwd: '', confirmPwd: '' })

watch(
  () => props.open,
  (val) => {
    if (val) {
      form.oldPwd = ''
      form.newPwd = ''
      form.confirmPwd = ''
      errors.oldPwd = ''
      errors.newPwd = ''
      errors.confirmPwd = ''
    }
  }
)

function handleClose() {
  if (!submitting.value) emit('close')
}

async function handleSubmit() {
  errors.oldPwd = form.oldPwd ? '' : '请输入当前密码'
  errors.newPwd = form.newPwd.length >= 6 ? '' : '新密码长度不能少于 6 位'
  errors.confirmPwd = form.confirmPwd === form.newPwd ? '' : '两次输入的新密码不一致'
  if (errors.oldPwd || errors.newPwd || errors.confirmPwd) return

  submitting.value = true
  try {
    await updatePwdApi({ oldPwd: form.oldPwd, newPwd: form.newPwd })
    toast.success('密码修改成功，请使用新密码重新登录')
    emit('success')
  } catch (err) {
    toast.error(err.message || '修改密码失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.pwd-form {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
</style>
