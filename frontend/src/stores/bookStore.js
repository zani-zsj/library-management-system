import { defineStore } from 'pinia'
import { ref, reactive } from 'vue'
import { bookApi, borrowApi } from '../api'

/**
 * 图书数据管理 Store
 * 管理图书列表的增删改查、借阅、归还等操作
 */
export const useBookStore = defineStore('book', () => {
  /**
   * 图书列表
   */
  const books = ref([])

  /**
   * 加载状态
   */
  const loading = ref(false)

  /**
   * 分页信息
   */
  const pagination = reactive({
    pageNum: 1,
    pageSize: 10,
    total: 0
  })

  /**
   * 搜索关键词
   */
  const searchKeyword = ref('')

  /**
   * 当前选中的分类ID
   */
  const selectedCategoryId = ref(null)

  /**
   * 分页查询图书列表
   * @param {Object} params - 查询参数
   */
  const fetchBooks = async (params = {}) => {
    loading.value = true
    try {
      const queryParams = {
        pageNum: params.pageNum || pagination.pageNum,
        pageSize: params.pageSize || pagination.pageSize,
        keyword: params.keyword !== undefined ? params.keyword : searchKeyword.value,
        categoryId: params.categoryId !== undefined ? params.categoryId : selectedCategoryId.value
      }

      // 清除 undefined 参数
      Object.keys(queryParams).forEach(key => {
        if (queryParams[key] === undefined || queryParams[key] === null || queryParams[key] === '') {
          delete queryParams[key]
        }
      })

      const data = await bookApi.getPage(queryParams)
      books.value = data.records
      pagination.pageNum = data.current
      pagination.pageSize = data.size
      pagination.total = data.total
    } catch (error) {
      console.error('获取图书列表失败:', error)
    } finally {
      loading.value = false
    }
  }

  /**
   * 新增图书
   * @param {Object} book - 图书信息
   * @returns {Promise<boolean>} 是否成功
   */
  const addBook = async (book) => {
    try {
      await bookApi.create(book)
      await fetchBooks()
      return true
    } catch (error) {
      console.error('新增图书失败:', error)
      return false
    }
  }

  /**
   * 更新图书
   * @param {number|string} id - 图书ID
   * @param {Object} book - 更新的图书信息
   * @returns {Promise<boolean>} 是否成功
   */
  const updateBook = async (id, book) => {
    try {
      await bookApi.update(id, book)
      await fetchBooks()
      return true
    } catch (error) {
      console.error('更新图书失败:', error)
      return false
    }
  }

  /**
   * 删除图书
   * @param {number|string} id - 图书ID
   * @returns {Promise<boolean>} 是否成功
   */
  const deleteBook = async (id) => {
    try {
      await bookApi.delete(id)
      await fetchBooks()
      return true
    } catch (error) {
      console.error('删除图书失败:', error)
      return false
    }
  }

  /**
   * 借阅图书
   * @param {number|string} bookId - 图书ID
   * @param {string} userPhone - 用户手机号
   * @returns {Promise<boolean>} 是否成功
   */
  const borrowBook = async (bookId, userPhone) => {
    try {
      await borrowApi.borrow({ bookId, userPhone })
      await fetchBooks()
      return true
    } catch (error) {
      console.error('借阅图书失败:', error)
      return false
    }
  }

  /**
   * 归还图书
   * @param {number|string} bookId - 图书ID
   * @returns {Promise<boolean>} 是否成功
   */
  const returnBook = async (bookId) => {
    try {
      await borrowApi.returnBook(bookId)
      await fetchBooks()
      return true
    } catch (error) {
      console.error('归还图书失败:', error)
      return false
    }
  }

  /**
   * 设置搜索关键词并重新查询
   * @param {string} keyword - 搜索关键词
   */
  const setSearchKeyword = (keyword) => {
    searchKeyword.value = keyword
    pagination.pageNum = 1
    fetchBooks()
  }

  /**
   * 设置选中的分类并重新查询
   * @param {number|string|null} categoryId - 分类ID
   */
  const setSelectedCategory = (categoryId) => {
    selectedCategoryId.value = categoryId
    pagination.pageNum = 1
    fetchBooks()
  }

  /**
   * 切换页码
   * @param {number} page - 页码
   */
  const changePage = (page) => {
    pagination.pageNum = page
    fetchBooks()
  }

  return {
    books,
    loading,
    pagination,
    searchKeyword,
    selectedCategoryId,
    fetchBooks,
    addBook,
    updateBook,
    deleteBook,
    borrowBook,
    returnBook,
    setSearchKeyword,
    setSelectedCategory,
    changePage
  }
})