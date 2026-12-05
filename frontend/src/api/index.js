import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api'

const api = axios.create({
  baseURL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器：自动携带 sessionId
api.interceptors.request.use(config => {
  const sessionId = localStorage.getItem('sessionId')
  if (sessionId) {
    config.headers['X-Session-Id'] = sessionId
  }
  return config
})

// 响应拦截器：统一处理 Result 包装与错误
api.interceptors.response.use(
  res => {
    const body = res.data
    if (body && typeof body.code !== 'undefined') {
      if (body.code === 200) return body
      if (body.code === 401) {
        clearAuth()
        if (!location.hash.includes('/login')) location.hash = '#/login'
      }
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  err => {
    const status = err.response?.status
    const msg = err.response?.data?.message || (status === 401 ? '未登录或登录已过期' : '网络错误')
    if (status === 401) {
      clearAuth()
      if (!location.hash.includes('/login')) location.hash = '#/login'
    }
    return Promise.reject(new Error(msg))
  }
)

// ==================== 鉴权助手 ====================

export function setAuth(sessionId, user) {
  localStorage.setItem('sessionId', sessionId)
  localStorage.setItem('role', String(user?.role ?? 0))
  localStorage.setItem('user', JSON.stringify(user || {}))
}

export function clearAuth() {
  localStorage.removeItem('sessionId')
  localStorage.removeItem('role')
  localStorage.removeItem('user')
}

export function getAuth() {
  let user = null
  try {
    user = JSON.parse(localStorage.getItem('user') || 'null')
  } catch (e) { /* ignore */ }
  return {
    sessionId: localStorage.getItem('sessionId'),
    role: localStorage.getItem('role'),
    user
  }
}

export function isLoggedIn() {
  return !!localStorage.getItem('sessionId')
}

export function isAdmin() {
  return localStorage.getItem('role') === '1'
}

// ==================== 接口封装 ====================

export default {
  // 用户
  login(phone, password) { return api.post('/user/login', { phone, password }) },
  adminLogin(phone, password) { return api.post('/admin/login', { phone, password }) },
  register(data) { return api.post('/user/register', data) },
  logout() { return api.post('/user/logout') },
  getProfile() { return api.get('/user/profile') },
  updateProfile(data) { return api.put('/user/profile', null, { params: data }) },

  // 探索
  searchScenics(keyword, cityCode, poiType) { return api.get('/explore/search', { params: { keyword, cityCode, poiType } }) },
  getScenic(id) { return api.get(`/explore/scenic/${id}`) },
  nearbyScenics(city, limit) { return api.get('/explore/nearby', { params: { city, limit } }) },
  rankings(city, tag, limit) { return api.get('/explore/rankings', { params: { city, tag, limit } }) },
  weather(cityCode) { return api.get('/explore/weather', { params: { cityCode } }) },
  nearbyGps(lng, lat, limit) { return api.get('/explore/nearby-gps', { params: { lng, lat, limit } }) },

  // 社区帖子
  getPosts(page, pageSize, cityCode) { return api.get('/post/list', { params: { page, pageSize, cityCode } }) },
  getPost(id) { return api.get(`/post/${id}`) },
  publishPost(data) { return api.post('/post/publish', data) },
  interactPost(id, type) { return api.post(`/post/${id}/interact`, null, { params: { type } }) },
  getDrafts() { return api.get('/post/drafts') },
  deleteDraft(id) { return api.delete(`/post/draft/${id}`) },
  deletePost(id) { return api.delete(`/post/${id}`) },

  // 评论
  addComment(data) { return api.post('/comment', data) },
  getComments(postId, page, pageSize) { return api.get('/comment/list', { params: { postId, page, pageSize } }) },
  likeComment(id) { return api.post(`/comment/${id}/like`) },
  deleteComment(id) { return api.delete(`/comment/${id}`) },

  // 路线
  generateRoute(data) { return api.post('/route/generate', data) },
  getRoutes(status) { return api.get('/route/list', { params: { status } }) },
  getRoute(id) { return api.get(`/route/${id}`) },
  updateRoute(id, params) { return api.put(`/route/${id}`, null, { params }) },
  deleteRoute(id) { return api.delete(`/route/${id}`) },

  // 收藏
  getFavorites(targetType) { return api.get('/favorite/list', { params: { targetType } }) },
  addFavorite(targetId, targetType) { return api.post('/favorite/add', null, { params: { targetId, targetType } }) },
  removeFavorite(targetId, targetType) { return api.delete('/favorite/remove', { params: { targetId, targetType } }) },

  // 足迹
  getFootprints() { return api.get('/footprint/list') },
  getFootprintMap() { return api.get('/footprint/map') },
  checkin(scenicId) { return api.post('/footprint/checkin', null, { params: { scenicId } }) },

  // 管理员
  getDashboard() { return api.get('/admin/dashboard') },
  adminUserList(page, pageSize, keyword) { return api.get('/admin/user/list', { params: { page, pageSize, keyword } }) },
  adminRouteList(page, pageSize, keyword) { return api.get('/admin/route/list', { params: { page, pageSize, keyword } }) },
  adminScenicList(keyword) { return api.get('/admin/scenic/list', { params: { keyword } }) },
  addScenic(data) { return api.post('/admin/scenic', data) },
  deleteScenic(id) { return api.delete(`/admin/scenic/${id}`) },
  deletePost(id) { return api.delete(`/admin/post/${id}`) },
  // 帖子审核：status=pending 待审核 / reviewed 已审核 / all 全部
  adminPostList(status, page, pageSize) { return api.get('/admin/post/list', { params: { status, page, pageSize } }) },
  approvePost(id) { return api.post(`/admin/post/${id}/approve`) },
  rejectPost(id) { return api.post(`/admin/post/${id}/reject`) },
  syncScenic(city) { return api.get('/common/sync-scenic', { params: { city } }) },

  // 开发者信息
  getDeveloperInfo() { return api.get('/developer/info') },
  updateDeveloperInfo(data) { return api.put('/developer/info', null, { params: data }) },
  uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)
    // 显式 multipart，避免 axios 默认 application/json 把 FormData 序列化成 JSON
    return api.post('/admin/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  // 普通用户上传图片（发帖用），返回 URL 字符串
  uploadImage(file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/common/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
