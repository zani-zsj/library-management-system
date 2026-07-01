import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 用户认证管理 Store
 * 管理登录状态、用户信息、token等
 */
export const useAuthStore = defineStore('auth', () => {
  /**
   * 用户信息
   */
  const user = ref(null)

  /**
   * 是否登录
   */
  const isLoggedIn = ref(false)

  /**
   * 登录token
   */
  const token = ref(null)

  /**
   * 登录
   * @param {string} username - 用户名
   * @param {string} password - 密码
   * @returns {Promise<boolean>} 是否登录成功
   */
  const login = async (username, password) => {
    // 模拟登录验证（实际项目中调用后端API）
    // 默认用户：admin / 123456
    if ((username === 'admin' && password === '123456') || 
        (username === 'user' && password === '123456')) {
      user.value = {
        id: 1,
        username: username,
        nickname: username === 'admin' ? '管理员' : '普通用户',
        role: username === 'admin' ? 'admin' : 'user'
      }
      isLoggedIn.value = true
      token.value = 'mock_token_' + Date.now()
      localStorage.setItem('book_manager_token', token.value)
      localStorage.setItem('book_manager_user', JSON.stringify(user.value))
      return true
    }
    return false
  }

  /**
   * 登出
   */
  const logout = () => {
    user.value = null
    isLoggedIn.value = false
    token.value = null
    localStorage.removeItem('book_manager_token')
    localStorage.removeItem('book_manager_user')
  }

  /**
   * 检查登录状态
   * 从localStorage恢复登录状态
   */
  const checkAuth = () => {
    const savedToken = localStorage.getItem('book_manager_token')
    const savedUser = localStorage.getItem('book_manager_user')
    if (savedToken && savedUser) {
      token.value = savedToken
      user.value = JSON.parse(savedUser)
      isLoggedIn.value = true
    }
  }

  return {
    user,
    isLoggedIn,
    token,
    login,
    logout,
    checkAuth
  }
})