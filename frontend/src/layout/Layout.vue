<template>
  <div class="layout">
    <CategorySidebar @select="handleCategorySelect" />
    <div class="main-wrapper">
      <header class="top-header">
        <div class="header-left">
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/books' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <div class="user-info">
            <div class="user-avatar">
              <el-icon><User /></el-icon>
            </div>
            <div class="user-details">
              <span class="user-name">{{ authStore.user?.nickname }}</span>
              <span class="user-role">{{ authStore.user?.role === 'admin' ? '管理员' : '普通用户' }}</span>
            </div>
          </div>
          <el-button
            type="default"
            text
            class="logout-btn"
            @click="handleLogout"
          >
            <el-icon><SwitchButton /></el-icon>
            退出登录
          </el-button>
        </div>
      </header>
      <div class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '../stores/authStore'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CategorySidebar from '../components/CategorySidebar.vue'
import { User, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const currentPageTitle = computed(() => {
  return route.meta.title || '图书管理'
})

const handleCategorySelect = (categoryId) => {
  console.log('Selected category:', categoryId)
}

const handleLogout = () => {
  authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  width: 100%;
  height: 100%;
  display: flex;
}

.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.top-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.header-left {
  flex: 1;
}

.breadcrumb :deep(.el-breadcrumb__item) {
  color: var(--text-secondary) !important;
}

.breadcrumb :deep(.el-breadcrumb__item:last-child) {
  color: var(--text-primary) !important;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: var(--radius-lg);
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--button-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-primary);
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.user-role {
  font-size: 11px;
  color: var(--text-secondary);
}

.logout-btn {
  color: var(--text-secondary) !important;
  padding: 8px 16px;
  border-radius: var(--radius-md);
}

.logout-btn:hover {
  background: rgba(239, 68, 68, 0.1) !important;
  color: #EF4444 !important;
}

.main-content {
  flex: 1;
  padding: 32px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
</style>