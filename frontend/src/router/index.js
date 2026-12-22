import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  // ============ 管理员后台 ============
  {
    path: '/admin',
    component: () => import('../components/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', name: 'AdminHome', component: () => import('../views/admin/AdminHome.vue') },
      { path: 'users', name: 'AdminUsers', component: () => import('../views/admin/UserManage.vue') },
      { path: 'categories', name: 'AdminCategories', component: () => import('../views/admin/CategoryManage.vue') },
      { path: 'books', name: 'AdminBooks', component: () => import('../views/admin/BookManage.vue') },
      { path: 'orders', name: 'AdminOrders', component: () => import('../views/admin/OrderManage.vue') },
      { path: 'messages', name: 'AdminMessages', component: () => import('../views/admin/MessageManage.vue') }
    ]
  },
  // ============ 用户中心（学生） ============
  {
    path: '/',
    component: () => import('../components/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'UserHome', component: () => import('../views/Home.vue') },
      { path: 'dashboard', name: 'UserDashboard', component: () => import('../views/UserHome.vue') },
      { path: 'book/:id', name: 'BookDetail', component: () => import('../views/BookDetail.vue') },
      // 卖家功能
      { path: 'seller/books', name: 'SellerBooks', component: () => import('../views/SellerBooks.vue') },
      { path: 'seller/publish', name: 'PublishBook', component: () => import('../views/PublishBook.vue') },
      // 订单（统一）
      { path: 'orders', name: 'Orders', component: () => import('../views/Orders.vue') },
      // 消息中心（统一）
      { path: 'messages', name: 'Messages', component: () => import('../views/Messages.vue') },
      // 个人中心
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')

  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    // 已登录用户访问登录/注册页，根据角色重定向
    if (user?.role === 'admin') {
      next('/admin')
    } else {
      next('/')
    }
  } else if (to.meta.requiresAdmin && user?.role !== 'admin') {
    next('/')
  } else if (user?.role === 'admin' && !to.path.startsWith('/admin') && to.path !== '/login' && to.path !== '/register') {
    // 管理员访问用户页面时，重定向到管理后台
    next('/admin')
  } else {
    next()
  }
})

export default router
