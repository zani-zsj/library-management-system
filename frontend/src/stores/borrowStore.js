import { defineStore } from 'pinia'
import { ref } from 'vue'
import { borrowApi } from '../api'

/**
 * 借阅记录管理 Store
 * 管理借阅记录的查询操作
 */
export const useBorrowStore = defineStore('borrow', () => {
  /**
   * 借阅记录列表
   */
  const records = ref([])

  /**
   * 加载状态
   */
  const loading = ref(false)

  /**
   * 获取所有借阅记录
   */
  const fetchAllRecords = async () => {
    loading.value = true
    try {
      const data = await borrowApi.getAllRecords()
      records.value = data
    } catch (error) {
      console.error('获取借阅记录失败:', error)
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据手机号获取借阅记录
   * @param {string} userPhone - 用户手机号
   */
  const fetchRecordsByPhone = async (userPhone) => {
    loading.value = true
    try {
      const data = await borrowApi.getAllRecords({ userPhone })
      records.value = data
    } catch (error) {
      console.error('获取借阅记录失败:', error)
    } finally {
      loading.value = false
    }
  }

  return {
    records,
    loading,
    fetchAllRecords,
    fetchRecordsByPhone
  }
})