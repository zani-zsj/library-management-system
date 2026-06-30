<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '✏️ 编辑图书' : '📖 新增图书'"
    width="520px"
    destroy-on-close
    :close-on-click-modal="false"
    class="glass-dialog"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      label-position="left"
      class="book-form"
    >
      <el-form-item label="书名" prop="name">
        <el-input
          v-model="form.name"
          placeholder="请输入书名"
          clearable
          maxlength="100"
          show-word-limit
        >
          <template #prefix>
            <el-icon><Reading /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="作者" prop="author">
        <el-input
          v-model="form.author"
          placeholder="请输入作者"
          clearable
          maxlength="50"
          show-word-limit
        >
          <template #prefix>
            <el-icon><User /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="分类" prop="categoryId">
        <el-select
          v-model="form.categoryId"
          placeholder="请选择分类"
          style="width: 100%"
          clearable
        >
          <el-option
            v-for="category in categories"
            :key="category.id"
            :label="category.name"
            :value="category.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="封面" prop="coverUrl">
        <el-input
          v-model="form.coverUrl"
          placeholder="封面图片链接（可选）"
          clearable
        >
          <template #prefix>
            <el-icon><Picture /></el-icon>
          </template>
        </el-input>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" class="cancel-btn">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting" class="submit-btn">
          确定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { useBookStore } from '../stores/bookStore'
import { useCategoryStore } from '../stores/categoryStore'
import { ElMessage } from 'element-plus'
import { Reading, User, Picture } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  bookData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const bookStore = useBookStore()
const categoryStore = useCategoryStore()

const formRef = ref(null)
const submitting = ref(false)

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isEdit = computed(() => !!props.bookData)

const form = reactive({
  name: '',
  author: '',
  categoryId: null,
  coverUrl: ''
})

const categories = computed(() => categoryStore.categories)

const rules = {
  name: [
    { required: true, message: '请输入书名', trigger: 'blur' },
    { min: 1, max: 100, message: '书名长度在 1 到 100 个字符', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者', trigger: 'blur' },
    { min: 1, max: 50, message: '作者长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const resetForm = () => {
  form.name = ''
  form.author = ''
  form.categoryId = null
  form.coverUrl = ''
  formRef.value?.resetFields()
}

const loadCategories = async () => {
  if (categories.value.length === 0) {
    await categoryStore.fetchCategories()
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const bookData = {
      name: form.name.trim(),
      author: form.author.trim(),
      categoryId: form.categoryId,
      coverUrl: form.coverUrl?.trim() || null
    }

    let success
    if (isEdit.value) {
      success = await bookStore.updateBook(props.bookData.id, bookData)
      if (success) {
        ElMessage.success('更新成功')
      }
    } else {
      success = await bookStore.addBook(bookData)
      if (success) {
        ElMessage.success('新增成功')
      }
    }

    if (success) {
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
    loadCategories()
    if (props.bookData) {
      form.name = props.bookData.name || ''
      form.author = props.bookData.author || ''
      form.categoryId = props.bookData.categoryId || null
      form.coverUrl = props.bookData.coverUrl || ''
    } else {
      resetForm()
    }
  } else {
    resetForm()
  }
}, { immediate: true })
</script>

<style scoped>
.book-form {
  padding-right: 10px;
}

.book-form :deep(.el-form-item__label) {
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

.submit-btn {
  background: var(--button-gradient) !important;
  border: none !important;
  border-radius: var(--radius-lg) !important;
  font-weight: 500 !important;
  min-width: 100px;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow) !important;
}
</style>