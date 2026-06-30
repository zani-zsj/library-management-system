import { defineStore } from 'pinia'
import { ref } from 'vue'
import { categoryApi } from '../api'

/**
 * 分类数据管理 Store
 * 管理分类列表的增删查操作
 */
export const useCategoryStore = defineStore('category', () => {
  /**
   * 分类列表
   */
  const categories = ref([])

  /**
   * 加载状态
   */
  const loading = ref(false)

  /**
   * 新增分类的输入
   */
  const newCategoryName = ref('')

  /**
   * 获取所有分类列表
   */
  const fetchCategories = async () => {
    loading.value = true
    try {
      const data = await categoryApi.getAll()
      categories.value = data
    } catch (error) {
      console.error('获取分类列表失败:', error)
    } finally {
      loading.value = false
    }
  }

  /**
   * 新增分类
   * @param {string} name - 分类名称
   * @returns {Promise<boolean>} 是否成功
   */
  const addCategory = async (name) => {
    if (!name || !name.trim()) {
      return false
    }
    try {
      await categoryApi.create({ name: name.trim() })
      await fetchCategories()
      return true
    } catch (error) {
      console.error('新增分类失败:', error)
      return false
    }
  }

  /**
   * 删除分类
   * @param {number|string} id - 分类ID
   * @returns {Promise<boolean>} 是否成功
   */
  const deleteCategory = async (id) => {
    try {
      await categoryApi.delete(id)
      await fetchCategories()
      return true
    } catch (error) {
      console.error('删除分类失败:', error)
      return false
    }
  }

  return {
    categories,
    loading,
    newCategoryName,
    fetchCategories,
    addCategory,
    deleteCategory
  }
})