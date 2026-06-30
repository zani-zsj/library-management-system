<template>
  <div class="borrow-page">
    <div class="page-header">
      <h1 class="page-title">
        <span class="title-icon">📋</span>
        借阅记录
      </h1>
      <div class="search-box">
        <el-icon class="search-icon"><Search /></el-icon>
        <el-input
          v-model="searchPhone"
          placeholder="按手机号筛选..."
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
      </div>
    </div>

    <div class="table-container">
      <el-table
        :data="records"
        v-loading="loading"
        style="width: 100%"
        height="100%"
        empty-text="暂无借阅记录"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="图书" min-width="180">
          <template #default="{ row }">
            <div class="book-cell">
              <span class="book-name">{{ row.bookName || '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="借阅人手机号" width="140" align="center">
          <template #default="{ row }">
            <span class="phone-tag">{{ row.userPhone }}</span>
          </template>
        </el-table-column>
        <el-table-column label="借阅时间" width="180" align="center">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.borrowTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="归还时间" width="180" align="center">
          <template #default="{ row }">
            <span v-if="row.returnTime" class="time-text returned">
              {{ formatTime(row.returnTime) }}
            </span>
            <span v-else class="status-badge borrowing">
              <span class="status-dot"></span>
              借阅中
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <span :class="['status-badge', row.returnTime ? 'returned' : 'borrowing']">
              <span class="status-dot"></span>
              {{ row.returnTime ? '已归还' : '借阅中' }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <div v-if="records.length === 0 && !loading" class="empty-state">
        <span class="empty-state-icon">📭</span>
        <span>暂无借阅记录</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useBorrowStore } from '../stores/borrowStore'
import { Search } from '@element-plus/icons-vue'

const borrowStore = useBorrowStore()

const records = ref([])
const loading = ref(false)
const searchPhone = ref('')

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchRecords = async () => {
  loading.value = true
  try {
    if (searchPhone.value.trim()) {
      await borrowStore.fetchRecordsByPhone(searchPhone.value.trim())
    } else {
      await borrowStore.fetchAllRecords()
    }
    records.value = borrowStore.records
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchRecords()
}

onMounted(() => {
  fetchRecords()
})
</script>

<style scoped>
.borrow-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0;
}

.title-icon {
  font-size: 28px;
}

.search-box {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-xl);
  padding: 4px 16px;
  width: 300px;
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

.book-cell {
  display: flex;
  align-items: center;
}

.book-name {
  color: var(--text-primary);
  font-weight: 500;
}

.phone-tag {
  background: rgba(255, 255, 255, 0.1);
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 13px;
  color: var(--text-secondary);
}

.time-text {
  color: var(--text-secondary);
  font-size: 13px;
}

.time-text.returned {
  color: #10B981;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
}

.status-badge.borrowing {
  background: rgba(255, 140, 66, 0.15);
  color: #FF8C42;
}

.status-badge.returned {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.status-badge .status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

.status-badge.borrowing .status-dot {
  background: #FF8C42;
  box-shadow: 0 0 6px #FF8C42;
}

.status-badge.returned .status-dot {
  background: #10B981;
  box-shadow: 0 0 6px #10B981;
}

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

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}
</style>