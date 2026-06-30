<template>
  <el-dialog
    v-model="visible"
    title="📖 借阅图书"
    width="420px"
    destroy-on-close
    :close-on-click-modal="false"
    class="glass-dialog"
  >
    <div class="borrow-info">
      <div class="book-info">
        <div v-if="book?.coverUrl" class="book-cover">
          <img :src="book.coverUrl" alt="封面" />
        </div>
        <div v-else class="cover-placeholder">
          {{ book?.name?.charAt(0) || 'B' }}
        </div>
        <div class="book-detail">
          <span class="book-name">{{ book?.name }}</span>
          <span class="book-author">{{ book?.author }}</span>
        </div>
      </div>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      label-position="left"
      class="borrow-form"
    >
      <el-form-item label="手机号" prop="userPhone">
        <el-input
          v-model="form.userPhone"
          placeholder="请输入11位手机号"
          clearable
          maxlength="11"
          @input="handlePhoneInput"
        >
          <template #prefix>
            <el-icon><Phone /></el-icon>
          </template>
        </el-input>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting" class="submit-btn borrow-submit">
          确认借阅
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { useBookStore } from '../stores/bookStore'
import { ElMessage } from 'element-plus'
import { Phone } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  book: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const bookStore = useBookStore()

const formRef = ref(null)
const submitting = ref(false)

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const form = reactive({
  userPhone: ''
})

const rules = {
  userPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const handlePhoneInput = (value) => {
  // 只允许输入数字
  form.userPhone = value.replace(/\D/g, '')
}

const handleSubmit = async () => {
  if (!formRef.value || !props.book) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const success = await bookStore.borrowBook(props.book.id, form.userPhone)
    if (success) {
      ElMessage.success('借阅成功')
      emit('success')
      visible.value = false
    }
  } finally {
    submitting.value = false
  }
}

const handleCancel = () => {
  visible.value = false
}

watch(() => props.modelValue, (val) => {
  if (val) {
    form.userPhone = ''
  }
})
</script>

<style scoped>
.borrow-info {
  margin-bottom: 20px;
}

.book-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: var(--radius-lg);
}

.book-cover {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-sm);
  background: var(--button-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-primary);
  font-size: 24px;
  font-weight: 600;
}

.book-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.book-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--accent-indigo);
}

.book-author {
  font-size: 14px;
  color: var(--text-secondary);
}

.borrow-form :deep(.el-form-item__label) {
  color: var(--text-secondary) !important;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  background: rgba(255, 255, 255, 0.06) !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
  color: var(--text-secondary) !important;
  border-radius: var(--radius-lg) !important;
}

.cancel-btn:hover {
  border-color: rgba(255, 255, 255, 0.2) !important;
  color: var(--text-primary) !important;
}

.borrow-submit {
  background: var(--button-orange-gradient) !important;
  border: none !important;
  border-radius: var(--radius-lg) !important;
  font-weight: 500 !important;
  min-width: 120px;
}

.borrow-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 20px rgba(255, 140, 66, 0.3) !important;
}
</style>