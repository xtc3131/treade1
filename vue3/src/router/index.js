import { createRouter, createWebHistory } from 'vue-router'

// 认证相关页面
const Login = () => import('@/views/auth/Login.vue')
const Register = () => import('@/views/auth/Register.vue')
const ForgetPassword = () => import('@/views/auth/ForgetPassword.vue')

// 后台布局和页面
const BackendLayout = () => import('@/layouts/BackendLayout.vue')
const Dashboard = () => import('@/views/backend/Dashboard.vue')
const AuthList = () => import('@/views/backend/auth/AuthList.vue')
const UserList = () => import('@/views/backend/user/UserList.vue')
const CategoryList = () => import('@/views/backend/category/CategoryList.vue')
const GoodsAudit = () => import('@/views/backend/goods/GoodsAudit.vue')
const GoodsList = () => import('@/views/backend/goods/GoodsList.vue')
const ConfigList = () => import('@/views/backend/config/ConfigList.vue')
const OrderList = () => import('@/views/backend/order/OrderList.vue')
const ReviewList = () => import('@/views/backend/review/ReviewList.vue')
const FeedbackList = () => import('@/views/backend/feedback/FeedbackList.vue')
const BackendNoticeList = () => import('@/views/backend/notice/NoticeList.vue')
const SensitiveWordList = () => import('@/views/backend/sensitive/SensitiveWordList.vue')

// 认证路由（无需登录）
const authRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/forget-password',
    name: 'ForgetPassword',
    component: ForgetPassword,
    meta: { title: '忘记密码', requiresAuth: false }
  }
]

// 后台路由（需要管理员权限）
const backendRoutes = [
  {
    path: '/admin',
    component: BackendLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '控制台', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'auth',
        name: 'AuthList',
        component: AuthList,
        meta: { title: '认证审核', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'user',
        name: 'UserList',
        component: UserList,
        meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'category',
        name: 'CategoryList',
        component: CategoryList,
        meta: { title: '分类管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'goods/audit',
        name: 'GoodsAudit',
        component: GoodsAudit,
        meta: { title: '物品审核', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'goods',
        name: 'GoodsList',
        component: GoodsList,
        meta: { title: '物品管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'config',
        name: 'ConfigList',
        component: ConfigList,
        meta: { title: '系统配置', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'order',
        name: 'OrderList',
        component: OrderList,
        meta: { title: '订单管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'review',
        name: 'ReviewList',
        component: ReviewList,
        meta: { title: '评价管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'feedback',
        name: 'FeedbackList',
        component: FeedbackList,
        meta: { title: '反馈管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'notice',
        name: 'BackendNoticeList',
        component: BackendNoticeList,
        meta: { title: '公告管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'sensitive-word',
        name: 'SensitiveWordList',
        component: SensitiveWordList,
        meta: { title: '敏感词管理', requiresAuth: true, requiresAdmin: true }
      }
    ]
  }
]

const routes = [
  ...authRoutes,
  ...backendRoutes,
  // 根路径重定向到后台
  {
    path: '/',
    redirect: '/admin'
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 校园二手交易` : '校园二手交易平台'

  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  
  // 需要登录但未登录
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  // 需要管理员权限
  if (to.meta.requiresAdmin && userInfo.userType !== 'ADMIN') {
    next('/login')
    return
  }
  
  // 已登录访问登录/注册页面，跳转后台
  if (token && (to.path === '/login' || to.path === '/register')) {
    next('/admin')
    return
  }
  
  next()
})

export default router
