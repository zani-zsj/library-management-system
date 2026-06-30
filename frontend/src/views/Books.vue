<template>
  <div class="books-page">
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <el-icon class="stat-icon"><Reading /></el-icon>
        <div class="stat-content">
          <span class="stat-value">{{ stats.total }}</span>
          <span class="stat-label">总图书数</span>
        </div>
      </div>
      <div class="stat-card available">
        <el-icon class="stat-icon"><CircleCheck /></el-icon>
        <div class="stat-content">
          <span class="stat-value">{{ stats.available }}</span>
          <span class="stat-label">在库</span>
        </div>
      </div>
      <div class="stat-card borrowed">
        <el-icon class="stat-icon"><Clock /></el-icon>
        <div class="stat-content">
          <span class="stat-value">{{ stats.borrowed }}</span>
          <span class="stat-label">已借出</span>
        </div>
      </div>
      <div class="stat-card categories">
        <el-icon class="stat-icon"><Grid /></el-icon>
        <div class="stat-content">
          <span class="stat-value">{{ stats.categories }}</span>
          <span class="stat-label">分类数</span>
        </div>
      </div>
    </div>

    <!-- 搜索与操作栏 -->
    <div class="toolbar">
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索书名或作者..."
          class="search-input"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
      </div>
      <el-button
        type="primary"
        class="add-btn"
        @click="handleAdd"
      >
        <el-icon><Plus /></el-icon>
        新增图书
      </el-button>
    </div>

    <!-- 图书列表 -->
    <div class="table-container">
      <el-table
        :data="books"
        v-loading="tableLoading"
        style="width: 100%"
        height="100%"
        empty-text="暂无图书"
      >
        <el-table-column type="index" label="序号" width="55" align="center" :index="indexMethod" />
        <el-table-column label="封面" width="60" align="center">
          <template #default="{ row }">
            <div class="cover-cell">
              <div v-if="row.coverUrl" class="book-cover">
                <img :src="row.coverUrl" alt="封面" />
              </div>
              <div v-else class="cover-placeholder">
                {{ row.name?.charAt(0) || 'B' }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="书名" min-width="140" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="95" show-overflow-tooltip />
        <el-table-column label="分类" width="95" align="center">
          <template #default="{ row }">
            <span class="category-tag">{{ getCategoryName(row.categoryId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <span :class="['status-badge', row.status === 0 ? 'available' : 'borrowed']">
              <span class="status-dot"></span>
              {{ row.status === 0 ? '在库' : '已借出' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" text class="action-btn edit" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button size="small" text class="action-btn delete" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
              </el-button>
              <el-button
                size="small"
                :class="['action-btn', 'borrow-btn', row.status === 0 ? 'borrow' : 'return']"
                :loading="row._loading"
                @click="handleBorrowOrReturn(row)"
              >
                {{ row.status === 0 ? '借阅' : '归还' }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <div v-if="books.length === 0 && !tableLoading" class="empty-state">
        <span class="empty-state-icon">📭</span>
        <span>暂无图书，点击上方"新增图书"添加</span>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <BookFormDialog
      v-model="formDialogVisible"
      :book-data="editingBook"
      @success="handleFormSuccess"
    />

    <!-- 借阅对话框 -->
    <BorrowDialog
      v-model="borrowDialogVisible"
      :book="borrowBook"
      @success="handleBorrowSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useBookStore } from '../stores/bookStore'
import { useCategoryStore } from '../stores/categoryStore'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Reading, CircleCheck, Clock, Grid, Edit, Delete } from '@element-plus/icons-vue'
import BookFormDialog from '../components/BookFormDialog.vue'
import BorrowDialog from '../components/BorrowDialog.vue'

const bookStore = useBookStore()
const categoryStore = useCategoryStore()

const tableLoading = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const books = ref([])

const formDialogVisible = ref(false)
const editingBook = ref(null)
const borrowDialogVisible = ref(false)
const borrowBook = ref(null)

// 统计数据
const stats = reactive({
  total: 0,
  available: 0,
  borrowed: 0,
  categories: 0
})

const categoryMap = computed(() => {
  const map = {}
  categoryStore.categories.forEach(cat => {
    map[cat.id] = cat.name
  })
  return map
})

const getCategoryName = (categoryId) => {
  return categoryMap.value[categoryId] || '未分类'
}

const indexMethod = (index) => {
  return (currentPage.value - 1) * pageSize.value + index + 1
}

// 计算统计数据
const updateStats = () => {
  stats.total = total.value
  stats.available = books.value.filter(b => b.status === 0).length
  stats.borrowed = books.value.filter(b => b.status === 1).length
  stats.categories = categoryStore.categories.length
}

const fetchBooks = async (showLoading = true) => {
  if (showLoading) tableLoading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    if (searchKeyword.value.trim()) {
      params.keyword = searchKeyword.value.trim()
    }
    if (bookStore.selectedCategoryId) {
      params.categoryId = bookStore.selectedCategoryId
    }
    await bookStore.fetchBooks(params)
    books.value = bookStore.books.map(book => ({ ...book, _loading: false }))
    total.value = bookStore.pagination.total
    updateStats()
  } finally {
    if (showLoading) tableLoading.value = false
  }
}

const fetchCategories = async () => {
  if (categoryStore.categories.length === 0) {
    await categoryStore.fetchCategories()
    updateStats()
  }
}

const handleSearch = async () => {
  currentPage.value = 1
  await fetchBooks()
}

const handleAdd = () => {
  editingBook.value = null
  formDialogVisible.value = true
}

const handleEdit = (row) => {
  editingBook.value = { ...row }
  formDialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除图书"${row.name}"吗？`,
    '确认删除',
    {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      closeOnClickModal: false
    }
  ).then(async () => {
    const success = await bookStore.deleteBook(row.id)
    if (success) {
      ElMessage.success('删除成功')
      if (books.value.length === 1 && currentPage.value > 1) {
        currentPage.value--
      }
      fetchBooks()
    }
  }).catch(() => {})
}

const handleBorrowOrReturn = (row) => {
  if (row.status === 0) {
    borrowBook.value = row
    borrowDialogVisible.value = true
  } else {
    ElMessageBox.confirm(
      `确定要归还图书"${row.name}"吗？`,
      '确认归还',
      {
        type: 'info',
        confirmButtonText: '确定归还',
        cancelButtonText: '取消',
        closeOnClickModal: false
      }
    ).then(async () => {
      row._loading = true
      try {
        const success = await bookStore.returnBook(row.id)
        if (success) {
          ElMessage.success('归还成功')
          fetchBooks()
        }
      } finally {
        row._loading = false
      }
    }).catch(() => {})
  }
}

const handleBorrowSuccess = () => {
  fetchBooks()
}

const handleFormSuccess = () => {
  fetchBooks()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchBooks()
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchBooks()
}

// 监听分类选择变化
watch(() => bookStore.selectedCategoryId, () => {
  currentPage.value = 1
  fetchBooks()
})

onMounted(() => {
  fetchCategories()
  fetchBooks()
})
</script>

<style scoped>
.books-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  gap: 20px;
  padding: 0;
}

/* 统计卡片 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-lg);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: rgba(255, 255, 255, 0.2);
}

.stat-card.available .stat-icon { color: #10B981; }
.stat-card.borrowed .stat-icon { color: #FF8C42; }
.stat-card.categories .stat-icon { color: #7C5CFC; }

.stat-icon {
  font-size: 32px;
  color: var(--accent-indigo);
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 4px;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-box {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-xl);
  padding: 4px 16px;
  width: 400px;
  transition: all 0.3s ease;
}

.search-box:hover,
.search-box:focus-within {
  border-color: var(--accent-indigo);
  box-shadow: 0 0 0 2px rgba(79, 124, 255, 0.2);
}

.search-icon {
  color: var(--text-secondary);
  font-size: 18px;
  margin-right: 8px;
}

.search-input {
  flex: 1;
}

.search-input .el-input__wrapper {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  padding: 0;
}

.add-btn {
  background: var(--button-gradient) !important;
  border: none !important;
  border-radius: var(--radius-lg) !important;
  font-weight: 500 !important;
  padding: 10px 24px !important;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow) !important;
}

/* 表格容器 */
.table-container {
  flex: 1;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-lg);
  padding: 20px;
  min-height: 0;
  position: relative;
}

/* 封面单元格 */
.cover-cell {
  display: flex;
  justify-content: center;
  align-items: center;
}

.book-cover {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  background: var(--button-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-primary);
  font-size: 16px;
  font-weight: 600;
}

/* 分类标签 */
.category-tag {
  background: rgba(255, 255, 255, 0.1);
  padding: 3px 8px;
  border-radius: var(--radius-sm);
  font-size: 11px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
  display: inline-block;
}

/* 状态徽章 */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
}

.status-badge.available {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.status-badge.borrowed {
  background: rgba(255, 140, 66, 0.15);
  color: #FF8C42;
}

.status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

.status-badge.available .status-dot {
  background: #10B981;
  box-shadow: 0 0 6px #10B981;
}

.status-badge.borrowed .status-dot {
  background: #FF8C42;
  box-shadow: 0 0 6px #FF8C42;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 4px;
}

.action-btn {
  padding: 6px 8px !important;
  border-radius: var(--radius-sm) !important;
}

.action-btn.edit {
  color: var(--accent-indigo) !important;
}

.action-btn.edit:hover {
  background: rgba(79, 124, 255, 0.1) !important;
}

.action-btn.delete {
  color: #EF4444 !important;
}

.action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.1) !important;
}

.borrow-btn {
  padding: 6px 12px !important;
  border-radius: var(--radius-sm) !important;
  font-size: 12px !important;
}

.borrow-btn.borrow {
  background: var(--button-gradient) !important;
  border: none !important;
  color: var(--text-primary) !important;
}

.borrow-btn.return {
  background: var(--button-orange-gradient) !important;
  border: none !important;
  color: var(--text-primary) !important;
}

.borrow-btn:hover {
  transform: translateY(-1px);
}

/* 空状态 */
.empty-state {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  color: var(--text-secondary);
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding-top: 8px;
  flex-shrink: 0;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}
</style>