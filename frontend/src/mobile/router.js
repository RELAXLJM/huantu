import { createRouter, createWebHashHistory } from 'vue-router'
import { isLoggedIn } from '../api/index.js'

// 移动端路由：仅面向普通用户，不含管理员后台
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('./views/Login.vue'),
    meta: { title: '登录 / 注册' }
  },
  {
    path: '/',
    component: () => import('./layouts/MobileLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('./views/Home.vue'), meta: { title: '寰途', tab: true } },
      { path: 'explore', name: 'Explore', component: () => import('./views/ScenicList.vue'), meta: { title: '景点探索', tab: true } },
      { path: 'scenic/:id', name: 'ScenicDetail', component: () => import('./views/ScenicDetail.vue'), meta: { title: '景点详情', hideTabbar: true } },
      { path: 'community', name: 'Community', component: () => import('./views/Community.vue'), meta: { title: '旅游社区', tab: true } },
      { path: 'profile', name: 'Profile', component: () => import('./views/Profile.vue'), meta: { title: '个人中心', tab: true, requiresAuth: true } },
      { path: 'post/new', name: 'PostPublish', component: () => import('./views/PostPublish.vue'), meta: { title: '发布游记', requiresAuth: true, hideTabbar: true } },
      { path: 'post/:id', name: 'PostDetail', component: () => import('./views/PostDetail.vue'), meta: { title: '帖子详情', hideTabbar: true } },
      { path: 'routes', name: 'RouteList', component: () => import('./views/RouteList.vue'), meta: { title: '我的路线', requiresAuth: true, hideTabbar: true } },
      { path: 'route/generate', name: 'RouteGenerate', component: () => import('./views/RouteGenerate.vue'), meta: { title: 'AI 路线规划', requiresAuth: true, hideTabbar: true } },
      { path: 'route/:id', name: 'RouteDetail', component: () => import('./views/RouteDetail.vue'), meta: { title: '路线详情', requiresAuth: true, hideTabbar: true } },
      { path: 'favorites', name: 'Favorites', component: () => import('./views/Favorites.vue'), meta: { title: '我的收藏', requiresAuth: true, hideTabbar: true } },
      { path: 'footprint', name: 'Footprint', component: () => import('./views/Footprint.vue'), meta: { title: '我的足迹', requiresAuth: true, hideTabbar: true } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 标题兜底（页面内 NavBar 与原生状态栏可进一步接管）
router.afterEach((to) => {
  document.title = to.meta?.title ? `${to.meta.title} · 寰途` : '寰途'
})

// 登录守卫：复用共享 api 层的 isLoggedIn
router.beforeEach((to) => {
  if (to.meta.requiresAuth && !isLoggedIn()) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
