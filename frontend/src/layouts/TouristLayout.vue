<template>
  <div class="tourist-layout">
    <!-- 全屏风景背景（多图轮播 + 缓慢缩放动画，与首页一致） -->
    <div class="bg">
      <div
        v-for="(img, i) in bgList"
        :key="img"
        class="bg-img"
        :class="{ active: i === bgIndex }"
        :style="{ backgroundImage: `url(${img})` }"
      ></div>
    </div>

    <!-- 弹出导航栏的按钮（浅色背景，呼出抽屉时消失） -->
    <transition name="menu-fade">
      <button v-if="!navOpen" class="menu-btn" @click="navOpen = true" title="打开导航">
        <el-icon><Menu /></el-icon>
      </button>
    </transition>

    <!-- 遮罩 -->
    <transition name="fade">
      <div v-if="navOpen" class="nav-mask" @click="navOpen = false"></div>
    </transition>

    <!-- 弹出式导航栏（透明背景，透出整站背景图） -->
    <transition name="slide">
      <aside v-if="navOpen" class="drawer">
        <div class="drawer-head">
          <router-link to="/" class="logo" @click="navOpen = false">
            <el-icon class="logo-icon"><Position /></el-icon>
            <span class="logo-text">寰途 <i>HUANTU</i></span>
          </router-link>
          <button class="close-btn" @click="navOpen = false" title="关闭">
            <el-icon><Close /></el-icon>
          </button>
        </div>

        <nav class="nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: isActive(item) }"
            @click="navOpen = false"
          >
            <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
            <span class="nav-label">{{ item.label }}</span>
          </router-link>

          <!-- 仅管理员可见：切换到后台 -->
          <router-link
            v-if="admin"
            to="/admin/dashboard"
            class="nav-item nav-admin"
            @click="navOpen = false"
          >
            <el-icon class="nav-icon"><Setting /></el-icon>
            <span class="nav-label">管理后台</span>
          </router-link>
        </nav>

        <div class="drawer-foot">
          <template v-if="loggedIn">
            <el-dropdown @command="onCommand" trigger="click">
              <div class="user-chip">
                <el-avatar :size="30" style="background: #068fa5">{{ (user?.nickname || '游')[0] }}</el-avatar>
                <span class="nickname">{{ user?.nickname || '游客' }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" round style="width: 100%" @click="router.push('/login')">登录 / 注册</el-button>
          </template>
        </div>
      </aside>
    </transition>

    <!-- 主内容 -->
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api, { getAuth, clearAuth, isLoggedIn, isAdmin } from '../api/index.js'

const route = useRoute()
const router = useRouter()

const navOpen = ref(false)
const loggedIn = ref(isLoggedIn())
const user = ref(getAuth().user)
const admin = ref(isAdmin())

// 随机风景背景图（来自 Unsplash，均为公开图片）
const BG_IMAGES = [
  'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?auto=format&fit=crop&w=1920&q=80', // 雪山
  'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1920&q=80', // 湖泊日落
  'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1920&q=80', // 云雾山
  'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1920&q=80', // 海滩
  'https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=1920&q=80', // 森林
  'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=1920&q=80'  // 湖面
]
const CACHE_KEY = 'huantu-bg-image'
const bgList = ref(BG_IMAGES)
const bgIndex = ref(0)
let bgTimer = null

// 背景图加载：预加载 + 失败自动换下一张 + 成功缓存；加载完成后启动轮播动画
function loadBackground() {
  const cached = localStorage.getItem(CACHE_KEY)
  const pool = cached
    ? [cached, ...BG_IMAGES.filter(u => u !== cached)]
    : [...BG_IMAGES].sort(() => Math.random() - 0.5)
  bgList.value = pool
  let i = 0
  const tryNext = () => {
    if (i >= pool.length) return // 全部失败：走 CSS 渐变兜底
    const url = pool[i++]
    const img = new Image()
    img.onload = () => {
      try { localStorage.setItem(CACHE_KEY, url) } catch (e) { /* ignore */ }
    }
    img.onerror = () => {
      // 加载失败的图从轮播池中移除
      bgList.value = bgList.value.filter(u => u !== url)
    }
    img.src = url
  }
  tryNext()
}

// 轮播：每 6 秒切换一张，配合 Ken Burns 缓慢缩放
function startBgCarousel() {
  if (bgTimer) clearInterval(bgTimer)
  if (bgList.value.length <= 1) return
  bgTimer = setInterval(() => {
    bgIndex.value = (bgIndex.value + 1) % bgList.value.length
  }, 6000)
}

onMounted(() => {
  loadBackground()
  startBgCarousel()
})

onBeforeUnmount(() => {
  if (bgTimer) clearInterval(bgTimer)
})

// 导航项（旅游项目内容，含个人中心）
const navItems = [
  { label: '首页', path: '/', icon: 'HomeFilled', match: ['/'] },
  { label: '景点探索', path: '/explore', icon: 'Compass', match: ['/explore', '/scenic'] },
  { label: '旅游社区', path: '/community', icon: 'ChatDotRound', match: ['/community', '/post'] },
  { label: '我的路线', path: '/routes', icon: 'MapLocation', match: ['/route'] },
  { label: '我的收藏', path: '/favorites', icon: 'Star', match: ['/favorites'] },
  { label: '我的足迹', path: '/footprint', icon: 'LocationInformation', match: ['/footprint'] },
  { label: '个人中心', path: '/profile', icon: 'UserFilled', match: ['/profile'] }
]

function isActive(item) {
  if (item.path === '/') return route.path === '/'
  return item.match.some(m => route.path.startsWith(m))
}

function onCommand(cmd) {
  if (cmd === 'profile') {
    navOpen.value = false
    router.push('/profile')
  } else if (cmd === 'logout') {
    api.logout().catch(() => {})
    clearAuth()
    loggedIn.value = false
    admin.value = false
    user.value = null
    ElMessage.success('已退出登录')
    navOpen.value = false
    router.push('/')
  }
}
</script>

<style scoped>
.tourist-layout {
  position: relative;
  min-height: 100vh;
}

/* 全屏背景图 */
.bg {
  position: fixed;
  inset: 0;
  z-index: 0;
  background: linear-gradient(150deg, #0d3a40 0%, #068fa5 55%, #056270 100%);
  background-size: cover;
  background-position: center;
  overflow: hidden;
}
/* 轮播图层：交叉淡入淡出 + Ken Burns 缓慢缩放 */
.bg-img {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  opacity: 0;
  transition: opacity 1.6s ease;
  will-change: opacity, transform;
}
.bg-img.active {
  opacity: 1;
  animation: bgKenburns 18s ease-in-out infinite alternate;
}
@keyframes bgKenburns {
  from { transform: scale(1); }
  to { transform: scale(1.12); }
}

/* 弹出导航栏的按钮（浅色） */
.menu-btn {
  position: fixed;
  top: 16px;
  left: 16px;
  z-index: 50;
  width: 46px;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.92);
  color: #212012;
  font-size: 20px;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  transition: transform 0.15s, background 0.15s;
}
.menu-btn:hover { background: #f7f8f6; transform: scale(1.05); }

/* 图标呼出抽屉时流式淡出 */
.menu-fade-enter-active { transition: opacity 0.25s ease, transform 0.25s ease; }
.menu-fade-leave-active { transition: opacity 0.3s ease, transform 0.3s ease; }
.menu-fade-enter-from, .menu-fade-leave-to { opacity: 0; transform: scale(0.85); }

/* 遮罩 */
.nav-mask {
  position: fixed;
  inset: 0;
  z-index: 60;
  background: rgba(0, 0, 0, 0.22);
}
.fade-enter-active, .fade-leave-active { transition: opacity 0.25s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

/* 弹出式导航栏（透明背景） */
.drawer {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 70;
  width: 280px;
  display: flex;
  flex-direction: column;
  padding: 20px 16px;
  background: transparent;
}
.slide-enter-active { transition: transform 0.32s cubic-bezier(0.22, 1, 0.36, 1); }
.slide-leave-active { transition: transform 0.28s cubic-bezier(0.55, 0, 0.68, 0.19); }
.slide-enter-from { transform: translateX(-100%); }
.slide-enter-to { transform: translateX(0); }
.slide-leave-from { transform: translateX(0); }
.slide-leave-to { transform: translateX(-100%); }

.drawer-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: 800;
  color: #fff;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
}
.logo-icon { font-size: 22px; color: #38a5b6; }
.logo-text i { font-size: 11px; font-style: normal; letter-spacing: 3px; color: rgba(255, 255, 255, 0.75); font-weight: 600; }

.close-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.9);
  color: #212012;
  font-size: 16px;
  cursor: pointer;
}
.close-btn:hover { background: #f7f8f6; }

.nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 8px;
  overflow-y: auto;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  font-size: 15px;
  color: #fff;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.4);
  transition: background 0.15s;
}
.nav-item:hover { background: rgba(255, 255, 255, 0.16); }
.nav-item.active {
  background: rgba(255, 255, 255, 0.9);
  color: #068fa5;
  font-weight: 600;
  text-shadow: none;
}
.nav-icon { font-size: 18px; }
.nav-admin {
  margin-top: 4px;
  border-top: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 0 0 12px 12px;
  padding-top: 16px;
}

.drawer-foot {
  padding-top: 14px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}
.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px;
  border-radius: 10px;
}
.user-chip:hover { background: rgba(255, 255, 255, 0.12); }
.nickname {
  flex: 1;
  font-size: 14px;
  color: #fff;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.4);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 主内容 */
.main {
  position: relative;
  z-index: 1;
  min-height: 100vh;
}
</style>
