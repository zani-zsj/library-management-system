import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * Axios 实例
 * 配置基础URL、超时时间
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

/**
 * 请求拦截器
 * 在请求发送前进行统一处理
 */
service.interceptors.request.use(
  config => {
    return config
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理返回数据和错误
 */
service.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  error => {
    console.error('Response error:', error)
    let message = '网络异常，请稍后重试'
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        message = '登录已过期，请重新登录'
      } else if (error.response.data && error.response.data.message) {
        message = error.response.data.message
      } else {
        message = `请求失败 (${status})`
      }
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

/**
 * 分类相关 API
 */
export const categoryApi = {
  /**
   * 获取所有分类列表
   * @returns {Promise<Array>} 分类列表
   */
  getAll: () => service.get('/categories'),

  /**
   * 新增分类
   * @param {Object} data - 分类信息
   * @returns {Promise<Object>} 新增的分类
   */
  create: (data) => service.post('/categories', data),

  /**
   * 删除分类
   * @param {number|string} id - 分类ID
   * @returns {Promise<void>}
   */
  delete: (id) => service.delete(`/categories/${id}`)
}

/**
 * 图书相关 API
 */
export const bookApi = {
  /**
   * 分页查询图书列表
   * @param {Object} params - 查询参数（pageNum, pageSize, keyword, categoryId）
   * @returns {Promise<Object>} 分页数据
   */
  getPage: (params) => service.get('/books', { params }),

  /**
   * 根据ID查询图书详情
   * @param {number|string} id - 图书ID
   * @returns {Promise<Object>} 图书信息
   */
  getById: (id) => service.get(`/books/${id}`),

  /**
   * 新增图书
   * @param {Object} data - 图书信息
   * @returns {Promise<Object>} 新增的图书
   */
  create: (data) => service.post('/books', data),

  /**
   * 更新图书
   * @param {number|string} id - 图书ID
   * @param {Object} data - 更新的图书信息
   * @returns {Promise<Object>} 更新后的图书
   */
  update: (id, data) => service.put(`/books/${id}`, data),

  /**
   * 删除图书
   * @param {number|string} id - 图书ID
   * @returns {Promise<void>}
   */
  delete: (id) => service.delete(`/books/${id}`)
}

/**
 * 借阅相关 API
 */
export const borrowApi = {
  /**
   * 借阅图书
   * @param {Object} data - 借阅信息（bookId, userPhone）
   * @returns {Promise<void>}
   */
  borrow: (data) => service.post('/borrow', data),

  /**
   * 归还图书
   * @param {number|string} bookId - 图书ID
   * @returns {Promise<void>}
   */
  returnBook: (bookId) => service.post(`/return/${bookId}`),

  /**
   * 查询某本书的借阅记录
   * @param {number|string} bookId - 图书ID
   * @returns {Promise<Array>} 借阅记录列表
   */
  getRecordsByBookId: (bookId) => service.get(`/borrow/records/${bookId}`),

  /**
   * 查询所有借阅记录
   * @param {Object} params - 查询参数（userPhone 可选）
   * @returns {Promise<Array>} 借阅记录列表
   */
  getAllRecords: (params) => service.get('/borrow/records', { params })
}