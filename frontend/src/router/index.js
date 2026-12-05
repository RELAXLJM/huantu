import { createRouter, createWebHashHistory } from 'vue-router'
import { isLoggedIn, isAdmin } from '../api/index.js'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { title: '登录 / 注册' }
  },

  // ==================== 游客端（首页即开发者介绍 + 首页内容，单页滚动） ====================
  {
    path: '/',
    component: () => import('../layouts/TouristLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/tourist/Home.vue'), meta: { title: '寰途旅行' } },
      { path: '/explore', name: 'Explore', component: () => import('../views/tourist/Explore.vue'), meta: { title: '景点探索' } },
      { path: '/scenic/:id', name: 'ScenicDetail', component: () => import('../views/tourist/ScenicDetail.vue'), meta: { title: '景点详情' } },
      { path: '/community', name: 'Community', component: () => import('../views/tourist/Community.vue'), meta: { title: '旅游社区' } },
      { path: '/post/new', name: 'PostPublish', component: () => import('../views/tourist/PostPublish.vue'), meta: { title: '发布游记', requiresAuth: true } },
      { path: '/post/:id', name: 'PostDetail', component: () => import('../views/tourist/PostDetail.vue'), meta: { title: '帖子详情' } },
      { path: '/routes', name: 'RouteList', component: () => import('../views/tourist/RouteList.vue'), meta: { title: '我的路线', requiresAuth: true } },
      { path: '/route/generate', name: 'RouteGenerate', component: () => import('../views/tourist/RouteGenerate.vue'), meta: { title: 'AI 路线规划', requiresAuth: true } },
      { path: '/route/:id', name: 'RouteDetail', component: () => import('../views/tourist/RouteDetail.vue'), meta: { title: '路线详情', requiresAuth: true } },
      { path: '/favorites', name: 'Favorites', component: () => import('../views/tourist/Favorites.vue'), meta: { title: '我的收藏', requiresAuth: true } },
      { path: '/footprint', name: 'Footprint', component: () => import('../views/tourist/Footprint.vue'), meta: { title: '我的足迹', requiresAuth: true } },
      { path: '/profile', name: 'Profile', component: () => import('../views/tourist/Profile.vue'), meta: { title: '个人中心', requiresAuth: true } }
    ]
  },

  // ==================== 管理员端 ====================
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '数据看板', requiresAdmin: true } },
      { path: 'users', name: 'AdminUsers', component: () => import('../views/admin/UserList.vue'), meta: { title: '用户管理', requiresAdmin: true } },
      { path: 'routes', name: 'AdminRoutes', component: () => import('../views/admin/RouteList.vue'), meta: { title: '路线管理', requiresAdmin: true } },
      { path: 'scenics', name: 'AdminScenics', component: () => import('../views/admin/ScenicList.vue'), meta: { title: '景点管理', requiresAdmin: true } },
      { path: 'posts', name: 'AdminPosts', component: () => import('../views/admin/PostAudit.vue'), meta: { title: '帖子管理', requiresAdmin: true } },
      { path: 'rankings', name: 'AdminRankings', component: () => import('../views/admin/RankingConfig.vue'), meta: { title: '榜单配置', requiresAdmin: true } }
    ]
  },

  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 统一设置浏览器标签标题：页面名 · HuanTu
router.afterEach((to) => {
  document.title = to.meta?.title ? `${to.meta.title} · HuanTu` : 'HuanTu'
})

router.beforeEach((to) => {
  // 游客端需登录页面
  if (to.meta.requiresAuth && !isLoggedIn()) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  // 管理员端：仅已登录且角色为管理员可访问
  if (to.matched.some(r => r.meta.requiresAdmin)) {
    if (!isLoggedIn() || !isAdmin()) {
      return { path: '/login', query: isLoggedIn() ? {} : { redirect: to.fullPath } }
    }
  }
  return true
})

export default router
