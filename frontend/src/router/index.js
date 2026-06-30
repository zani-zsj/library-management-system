import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Layout.vue'

/**
 * 路由配置
 */
const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/books',
    children: [
      {
        path: 'books',
        name: 'Books',
        component: () => import('../views/Books.vue'),
        meta: { title: '图书管理' }
      },
      {
        path: 'borrow',
        name: 'Borrow',
        component: () => import('../views/Borrow.vue'),
        meta: { title: '借阅记录' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router