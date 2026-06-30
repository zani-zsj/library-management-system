<template>
  <div class="category-sidebar">
    <div class="sidebar-header">
      <span class="logo-icon">📚</span>
      <h3 class="sidebar-title">图书分类</h3>
    </div>

    <div class="category-list" v-loading="loading">
      <div
        class="category-item all"
        :class="{ active: selectedCategoryId === null }"
        @click="handleSelectCategory(null)"
      >
        <div class="category-dot" style="background: var(--button-gradient)"></div>
        <span class="category-name">全部图书</span>
        <span class="category-badge">{{ totalBooks }}</span>
      </div>

      <div
        v-for="(category, index) in categories"
        :key="category.id"
        :class="['category-item', { active: selectedCategoryId === category.id }]"
        @click="handleSelectCategory(category.id)"
      >
        <div class="category-dot" :style="{ background: categoryColors[index % categoryColors.length] }"></div>
        <span class="category-name">{{ category.name }}</span>
        <el-button
          type="danger"
          size="small"
          text
          class="delete-btn"
          @click.stop="handleDelete(category)"
        >
          <el-icon><Delete /></el-icon>
        </el-button>
      </div>

      <div v-if="categories.length === 0 && !loading" class="empty-tip">
        暂无分类
      </div>
    </div>

    <div class="add-category">
      <el-input
        v-model="newCategoryName"
        placeholder="输入分类名称"
        size="default"
        clearable
        class="add-input"
        @keyup.enter="handleAddCategory"
      />
      <el-button
        type="primary"
        class="add-btn"
        @click="handleAddCategory"
        :disabled="!newCategoryName.trim() || adding"
        :loading="adding"
      >
        <el-icon><Plus /></el-icon>
        添加分类
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useCategoryStore } from '../stores/categoryStore'
import { useBookStore } from '../stores/bookStore'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'

const emit = defineEmits(['select'])

const categoryStore = useCategoryStore()
const bookStore = useBookStore()

const categories = ref([])
const loading = ref(false)
const adding = ref(false)
const newCategoryName = ref('')
const selectedCategoryId = ref(null)

const categoryColors = [
  '#4F7CFF',
  '#FF8C42',
  '#10B981',
  '#7C5CFC',
  '#F59E0B',
  '#EF4444',
  '#EC4899',
  '#06B6D4'
]

const totalBooks = computed(() => bookStore.pagination.total || 0)

const loadCategories = async () => {
  loading.value = true
  try {
    await categoryStore.fetchCategories()
    categories.value = categoryStore.categories
  } finally {
    loading.value = false
  }
}

const handleSelectCategory = (categoryId) => {
  if (selectedCategoryId.value === categoryId) {
    return
  }
  selectedCategoryId.value = categoryId
  bookStore.setSelectedCategory(categoryId)
  emit('select', categoryId)
}

const handleAddCategory = async () => {
  const name = newCategoryName.value.trim()
  if (!name) {
    ElMessage.warning('请输入分类名称')
    return
  }

  adding.value = true
  try {
    const success = await categoryStore.addCategory(name)
    if (success) {
      ElMessage.success('分类添加成功')
      newCategoryName.value = ''
    }
  } finally {
    adding.value = false
  }
}

const handleDelete = (category) => {
  ElMessageBox.confirm(
    `确定要删除分类"${category.name}"吗？删除后该分类下的图书也会被一并删除。`,
    '确认删除',
    {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      customClass: 'dark-message-box'
    }
  ).then(async () => {
    const success = await categoryStore.deleteCategory(category.id)
    if (success) {
      ElMessage.success('删除成功')
      if (selectedCategoryId.value === category.id) {
        selectedCategoryId.value = null
        bookStore.setSelectedCategory(null)
      }
    }
  }).catch(() => {})
}

onMounted(() => {
  loadCategories()
})

watch(() => categoryStore.categories, (val) => {
  categories.value = val
}, { deep: true })
</script>

<style scoped>
.category-sidebar {
  width: 280px;
  height: 100%;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 0 var(--radius-xl) var(--radius-xl) 0;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  font-size: 24px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.category-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  margin-bottom: 8px;
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.3s ease;
  color: var(--text-secondary);
  font-size: 14px;
  position: relative;
}

.category-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: var(--radius-lg);
  background: transparent;
  transition: background 0.3s ease;
}

.category-item:hover::before {
  background: rgba(255, 255, 255, 0.05);
}

.category-item:hover {
  color: var(--text-primary);
}

.category-item.active::before {
  background: rgba(79, 124, 255, 0.15);
}

.category-item.active {
  color: var(--text-primary);
  font-weight: 500;
}

.category-item.active::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 60%;
  background: var(--accent-indigo);
  border-radius: 2px;
}

.category-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 0 0 8px currentColor;
}

.category-name {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  position: relative;
  z-index: 1;
}

.category-badge {
  background: rgba(255, 255, 255, 0.1);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  color: var(--text-secondary);
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.delete-btn {
  flex-shrink: 0;
  opacity: 0;
  transition: opacity 0.3s ease;
  position: relative;
  z-index: 1;
}

.category-item:hover .delete-btn {
  opacity: 1;
}

.category-item.active .delete-btn {
  color: rgba(255, 255, 255, 0.8) !important;
}

.empty-tip {
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
  padding: 30px 0;
}

.add-category {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.add-input {
  --el-input-bg-color: rgba(255, 255, 255, 0.06);
}

.add-btn {
  width: 100%;
  background: var(--button-gradient) !important;
  border: none !important;
  border-radius: var(--radius-lg) !important;
  font-weight: 500 !important;
}

.add-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow) !important;
}

.add-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>