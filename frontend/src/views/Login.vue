<template>
  <div class="login-page">
    <div class="login-bg">
      <div class="bg-glow glow-1"></div>
      <div class="bg-glow glow-2"></div>
      <div class="bg-glow glow-3"></div>
      <div class="grid-pattern"></div>
    </div>

    <div class="login-container">
      <div class="login-card">
        <div class="login-header">
          <div class="logo-section">
            <span class="logo-icon">📚</span>
            <div class="logo-text">
              <h1 class="app-title">图书借阅管理系统</h1>
              <p class="app-subtitle">Book Management System</p>
            </div>
          </div>
        </div>

        <div class="login-body">
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="0"
            class="login-form"
          >
            <el-form-item prop="username">
              <div class="input-wrapper">
                <el-icon class="input-icon"><User /></el-icon>
                <el-input
                  v-model="form.username"
                  placeholder="用户名"
                  size="large"
                  prefix-icon=""
                />
              </div>
            </el-form-item>

            <el-form-item prop="password">
              <div class="input-wrapper">
                <el-icon class="input-icon"><Lock /></el-icon>
                <el-input
                  v-model="form.password"
                  type="password"
                  placeholder="密码"
                  size="large"
                  prefix-icon=""
                  @keyup.enter="handleLogin"
                  show-password
                />
              </div>
            </el-form-item>

            <el-form-item class="login-btn-item">
              <el-button
                type="primary"
                size="large"
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
              >
                <el-icon v-if="!loading"><CircleCheck /></el-icon>
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="login-tips">
            <span class="tip-icon">💡</span>
            <span>默认账号：admin / 123456</span>
          </div>

          <div class="divider">
            <span class="divider-line"></span>
            <span class="divider-text">或使用快捷登录</span>
            <span class="divider-line"></span>
          </div>

          <div class="quick-login">
            <el-button
              type="default"
              size="small"
              class="quick-btn"
              @click="quickLogin('admin')"
            >
              管理员登录
            </el-button>
            <el-button
              type="default"
              size="small"
              class="quick-btn"
              @click="quickLogin('user')"
            >
              用户登录
            </el-button>
          </div>
        </div>

        <div class="login-footer">
          <p>&copy; 2026 Book Manager. All rights reserved.</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useAuthStore } from '../stores/authStore'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, CircleCheck } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const success = await authStore.login(form.username, form.password)
    if (success) {
      ElMessage.success(`欢迎回来，${authStore.user.nickname}!`)
      router.push('/books')
    } else {
      ElMessage.error('用户名或密码错误')
    }
  } finally {
    loading.value = false
  }
}

const quickLogin = (username) => {
  form.username = username
  form.password = '123456'
  handleLogin()
}
</script>

<style scoped>
.login-page {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(ellipse at top, #1A2744 0%, #0F1724 50%, #0a0f1a 100%);
  z-index: 0;
}

.bg-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  opacity: 0.3;
}

.glow-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #4F7CFF, #7C5CFC);
  top: -100px;
  left: -100px;
  animation: float 8s ease-in-out infinite;
}

.glow-2 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #FF8C42, #FF6B35);
  bottom: -50px;
  right: -50px;
  animation: float 10s ease-in-out infinite reverse;
}

.glow-3 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #7C5CFC, #4F7CFF);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse-glow 6s ease-in-out infinite;
}

.grid-pattern {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.02) 1px, transparent 1px);
  background-size: 40px 40px;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(30px, 30px); }
}

@keyframes pulse-glow {
  0%, 100% { opacity: 0.2; transform: translate(-50%, -50%) scale(1); }
  50% { opacity: 0.4; transform: translate(-50%, -50%) scale(1.1); }
}

.login-container {
  position: relative;
  z-index: 1;
  width: 420px;
  max-width: 90%;
}

.login-card {
  background: rgba(30, 42, 74, 0.85);
  backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-xl);
  padding: 40px;
  box-shadow: 
    0 25px 50px -12px rgba(0, 0, 0, 0.5),
    0 0 40px rgba(79, 124, 255, 0.1);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.logo-icon {
  font-size: 56px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.logo-text {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.app-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: 2px;
}

.app-subtitle {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 4px 0 0 0;
  letter-spacing: 4px;
  text-transform: uppercase;
}

.login-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.input-wrapper {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-lg);
  padding: 0 16px;
  transition: all 0.3s ease;
}

.input-wrapper:focus-within {
  border-color: var(--accent-indigo);
  box-shadow: 0 0 0 3px rgba(79, 124, 255, 0.2);
}

.input-icon {
  color: var(--text-secondary);
  font-size: 18px;
  margin-right: 12px;
  flex-shrink: 0;
}

.login-form :deep(.el-input__wrapper) {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  padding: 0;
}

.login-form :deep(.el-input__inner) {
  color: var(--text-primary) !important;
  font-size: 15px;
  padding: 14px 0;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: var(--text-secondary) !important;
}

.login-btn-item {
  margin-bottom: 0;
}

.login-btn {
  width: 100%;
  height: 48px;
  background: var(--button-gradient) !important;
  border: none !important;
  border-radius: var(--radius-lg) !important;
  font-size: 16px !important;
  font-weight: 600 !important;
  letter-spacing: 2px;
  transition: all 0.3s ease !important;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-glow) !important;
}

.login-tips {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 13px;
}

.tip-icon {
  font-size: 16px;
}

.divider {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 8px 0;
}

.divider-line {
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.divider-text {
  font-size: 12px;
  color: var(--text-secondary);
}

.quick-login {
  display: flex;
  gap: 12px;
}

.quick-btn {
  flex: 1;
  background: rgba(255, 255, 255, 0.06) !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
  color: var(--text-secondary) !important;
  border-radius: var(--radius-md) !important;
  font-size: 13px !important;
  transition: all 0.3s ease !important;
}

.quick-btn:hover {
  border-color: var(--accent-indigo) !important;
  color: var(--accent-indigo) !important;
  background: rgba(79, 124, 255, 0.1) !important;
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.login-footer p {
  color: var(--text-muted);
  font-size: 12px;
  margin: 0;
}
</style>