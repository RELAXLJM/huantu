<template>
  <div class="home">
    <!-- ==================== 进场 Loading 揭幕 ==================== -->
    <div v-if="loading" class="loader" aria-hidden="true">
      <div class="loader-bg"></div>
      <div class="loader-brand">
        <el-icon class="loader-logo"><Position /></el-icon>
        <span class="loader-cn">寰途</span>
        <span class="loader-en">HUANTU TRAVEL</span>
      </div>
    </div>

    <!-- ==================== 开发者介绍区（第一屏 · 左下布局） ==================== -->
    <section class="developer">
      <div class="dev-bg">
        <div
          v-for="(img, i) in bgList"
          :key="img"
          class="dev-bg-img"
          :style="{ backgroundImage: `url(${img})`, opacity: i === bgIndex ? 1 : 0 }"
        ></div>
      </div>
      <div class="dev-overlay"></div>

      <div class="dev-content">
        <p class="dev-slogan anim-line" style="--d: 1.15s">HELLO, TRAVELER · 欢迎来到寰途</p>

        <div class="dev-hero anim-line" style="--d: 1.3s">
          <div class="avatar">
            <img v-if="profile.avatarUrl" :src="profile.avatarUrl" alt="头像" />
            <span v-else class="avatar-fallback">{{ (profile.name || '寰')[0] }}</span>
          </div>
          <div class="dev-hero-text">
            <h1 class="dev-name ht-brush">{{ profile.name || '寰途开发者' }}</h1>
            <p class="dev-handle">@{{ profile.title || '全栈开发者 · 旅行爱好者' }}</p>
          </div>
        </div>

        <p class="dev-intro anim-line" style="--d: 1.45s">{{ profile.intro || '你好，我是寰途的开发者。我热爱旅行，也热爱用代码把旅途中的美好装进这款应用。' }}</p>

        <div class="dev-features anim-line" style="--d: 1.6s">
          <p class="dev-kicker">WHAT WE CAN DO · 我们能做什么</p>
          <div class="dev-feature-row">
            <div class="dev-feature">
              <el-icon class="dev-feature-icon"><MapLocation /></el-icon>
              <div><b>爱探索每一处风景</b><span>景点探索 · 发现周边好去处</span></div>
            </div>
            <div class="dev-feature">
              <el-icon class="dev-feature-icon"><MagicStick /></el-icon>
              <div><b>爱规划每一段旅程</b><span>AI 路线 · 智能生成专属行程</span></div>
            </div>
            <div class="dev-feature">
              <el-icon class="dev-feature-icon"><Camera /></el-icon>
              <div><b>爱记录每一个足迹</b><span>旅行社区 · 分享你的旅行故事</span></div>
            </div>
          </div>
        </div>

        <div class="dev-actions anim-line" style="--d: 1.75s">
          <button class="dev-btn" @click="scrollToHero">
            进入首页 <el-icon><ArrowRight /></el-icon>
          </button>
          <a class="dev-mailto" :href="profile.email ? `mailto:${profile.email}` : undefined">
            <el-icon><Message /></el-icon>
            <span>{{ profile.email || 'developer@huantu.com' }}</span>
          </a>
        </div>
      </div>
    </section>

    <!-- ==================== Hero 全屏欢迎区（第二屏） ==================== -->
    <section ref="heroRef" class="hero">
      <!-- 装饰线条动画 -->
      <div class="hero-lines" aria-hidden="true">
        <span v-for="n in 5" :key="n" class="hline" :style="{ top: (12 + n * 15) + '%', animationDelay: (n * -1.8) + 's' }"></span>
      </div>

      <div class="hero-inner">
        <p class="hero-hello" v-reveal>HELLO, TRAVELER :)</p>
        <h1 class="ht-brush" v-reveal="{ delay: 80 }">你好，这里是寰途</h1>
        <p class="hero-sub" v-reveal="{ delay: 160 }">让我们开始一段旅程 —— AI 规划路线 · 探索城市景点 · 分享旅行故事</p>
        <div class="search-bar" v-reveal="{ delay: 240 }">
          <el-input v-model="keyword" size="large" placeholder="搜索景点、美食、目的地…" clearable @keyup.enter="doSearch">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" style="min-width: 110px" @click="doSearch">搜索</el-button>
        </div>
      </div>

      <button class="scroll-tip" v-reveal="{ delay: 320 }" @click="scrollToFeatures" aria-label="向下滚动">
        <span class="scroll-circle"><el-icon><ArrowDown /></el-icon></span>
        <span class="scroll-text">SCROLL</span>
      </button>
    </section>

    <div class="page">
      <!-- ==================== 快捷入口 ==================== -->
      <section ref="featuresRef" class="features">
        <div class="quick">
          <router-link to="/explore" class="quick-item" v-reveal>
            <el-icon class="emoji"><MapLocation /></el-icon>
            <div>景点探索<b>发现周边好去处</b></div>
          </router-link>
          <router-link to="/community" class="quick-item" v-reveal>
            <el-icon class="emoji"><User /></el-icon>
            <div>旅游社区<b>分享旅行故事</b></div>
          </router-link>
          <router-link to="/route/generate" class="quick-item" v-reveal>
            <el-icon class="emoji"><MagicStick /></el-icon>
            <div>AI 路线<b>智能规划行程</b></div>
          </router-link>
          <router-link to="/footprint" class="quick-item" v-reveal>
            <el-icon class="emoji"><Location /></el-icon>
            <div>我的足迹<b>记录到过的地方</b></div>
          </router-link>
        </div>
      </section>

      <!-- ==================== 编号式必玩榜单 ==================== -->
      <section class="ranking" @mousemove="onRankMove" @mouseleave="hoverIdx = -1">
        <p class="kicker" v-reveal>TOP RANKING</p>
        <h2 class="features-title" v-reveal>{{ rankCity }} 必玩榜单</h2>

        <ol v-if="rankings.length" class="rank-list">
          <li
            v-for="(s, i) in rankings"
            :key="s.id"
            class="rank-item"
            v-reveal="{ delay: i * 70 }"
            :class="{ active: hoverIdx === i }"
            @mouseenter="hoverIdx = i"
            @click="$router.push(`/scenic/${s.id}`)"
          >
            <span class="rank-no">{{ String(i + 1).padStart(2, '0') }}</span>
            <span class="rank-name">
              {{ s.name }}
              <em class="rank-tag">{{ poiTypeLabel(s.poiType) }}</em>
            </span>
            <span class="rank-meta">
              <span v-if="s.rating" class="rank-rating"><el-icon><StarFilled /></el-icon>{{ s.rating }}</span>
              <span>{{ s.city }}</span>
            </span>
            <el-icon class="rank-arrow"><ArrowRight /></el-icon>
          </li>
        </ol>
        <el-skeleton v-else :rows="4" animated class="rank-skeleton" />
      </section>

      <!-- ==================== 周边热门 ==================== -->
      <section class="nearby">
        <p class="kicker" v-reveal>AROUND YOU</p>
        <h2 class="features-title" v-reveal>周边热门</h2>
        <div v-if="nearby.length" class="ht-grid">
          <div
            v-for="(s, i) in nearby"
            :key="s.id"
            class="wave-wrap"
            :style="{ animationDelay: (i * -0.9) + 's' }"
          >
            <ScenicCard :scenic="s" />
          </div>
        </div>
        <el-empty v-else description="暂无数据，尝试在后端同步景点" />
      </section>

      <!-- ==================== 底部行动区 ==================== -->
      <section class="cta" v-reveal>
        <div class="cta-text">
          <h3>开始规划你的旅程</h3>
          <p>告诉 AI 你的目的地与偏好，一键生成专属路线</p>
        </div>
        <button class="cta-btn" @click="$router.push('/route/generate')">
          GO <el-icon><ArrowRight /></el-icon>
        </button>
      </section>
    </div>

    <!-- ==================== 跟随鼠标的榜单图片 ==================== -->
    <transition name="pop">
      <div v-if="hoverIdx >= 0 && hoverImg" class="float-img" :style="{ left: mx + 'px', top: my + 'px' }">
        <img :src="hoverImg" alt="" />
        <span class="float-cap">{{ rankings[hoverIdx]?.name }}</span>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../api/index.js'
import ScenicCard from '../../components/ScenicCard.vue'
import { splitImages, poiTypeLabel } from '../../utils/format.js'

const router = useRouter()
const keyword = ref('')
const rankCity = ref('广州')
const rankings = ref([])
const nearby = ref([])
const featuresRef = ref(null)
const heroRef = ref(null)
const profile = ref({})

// ==================== 开发者页背景图轮播 ====================
const DEFAULT_BG = [
  'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?auto=format&fit=crop&w=1920&q=80',
  'https://images.unsplash.com/photo-1469474968028-56623f02e42e?auto=format&fit=crop&w=1920&q=80',
  'https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&w=1920&q=80',
  'https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&w=1920&q=80'
]
const bgList = ref([...DEFAULT_BG])
const bgIndex = ref(0)
let bgTimer = null

function startBgCarousel() {
  if (bgTimer) clearInterval(bgTimer)
  if (bgList.value.length <= 1) return
  bgTimer = setInterval(() => {
    bgIndex.value = (bgIndex.value + 1) % bgList.value.length
  }, 5000)
}

// ==================== 进场 Loading 揭幕（每次进入首页都播放） ====================
const loading = ref(true)
let loadingTimer = null
loadingTimer = setTimeout(() => {
  loading.value = false
}, 2000)

// ==================== 搜索 ====================
function doSearch() {
  router.push({ path: '/explore', query: keyword.value ? { keyword: keyword.value } : {} })
}

function scrollToFeatures() {
  featuresRef.value?.scrollIntoView({ behavior: 'smooth' })
}

function scrollToHero() {
  heroRef.value?.scrollIntoView({ behavior: 'smooth' })
}

// ==================== 滚动浮现（IntersectionObserver） ====================
let revealObserver = null
if (typeof IntersectionObserver !== 'undefined') {
  revealObserver = new IntersectionObserver(entries => {
    entries.forEach(e => {
      if (e.isIntersecting) {
        const delay = Number(e.target.dataset.revealDelay || 0)
        setTimeout(() => e.target.classList.add('revealed'), delay)
        revealObserver.unobserve(e.target)
      }
    })
  }, { threshold: 0.12 })
}

const vReveal = {
  mounted(el, binding) {
    el.classList.add('reveal')
    const delay = (binding.value && binding.value.delay) || 0
    if (delay) el.dataset.revealDelay = String(delay)
    if (revealObserver) revealObserver.observe(el)
    else el.classList.add('revealed')
  },
  unmounted(el) {
    revealObserver?.unobserve(el)
  }
}

// ==================== 榜单：图片跟随鼠标 ====================
const hoverIdx = ref(-1)
const mx = ref(0)
const my = ref(0)

// 景点无图时的兜底风景图（Unsplash 公开图片）
const FALLBACK_IMGS = [
  'https://images.unsplash.com/photo-1538485399081-7191377e8241?auto=format&fit=crop&w=640&q=80',
  'https://images.unsplash.com/photo-1508804185872-d7badad00f7d?auto=format&fit=crop&w=640&q=80',
  'https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?auto=format&fit=crop&w=640&q=80',
  'https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?auto=format&fit=crop&w=640&q=80',
  'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?auto=format&fit=crop&w=640&q=80',
  'https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=640&q=80'
]

const hoverImg = computed(() => {
  const s = rankings.value[hoverIdx.value]
  if (!s) return ''
  const own = splitImages(s.images)[0]
  return own || FALLBACK_IMGS[(s.id || 0) % FALLBACK_IMGS.length]
})

const FLOAT_W = 280
const FLOAT_H = 216

function onRankMove(e) {
  let x = e.clientX + 28
  let y = e.clientY - FLOAT_H / 2
  if (x + FLOAT_W > window.innerWidth - 16) x = e.clientX - FLOAT_W - 28
  y = Math.max(16, Math.min(y, window.innerHeight - FLOAT_H - 16))
  mx.value = x
  my.value = y
}

// ==================== 数据加载 ====================
onMounted(() => {
  api.rankings(rankCity.value, null, 6).then(res => { rankings.value = res.data || [] }).catch(() => {})
  api.nearbyScenics(rankCity.value, 8).then(res => { nearby.value = res.data || [] }).catch(() => {})
  api.getDeveloperInfo().then(res => {
    if (res.data) {
      profile.value = res.data
      const uploaded = splitImages(res.data.backgroundImages)
      // 上传图 + 默认图一起轮播（上传的在前，默认的在后）
      bgList.value = [...uploaded, ...DEFAULT_BG]
      bgIndex.value = 0
    }
    startBgCarousel()
  }).catch(() => { startBgCarousel() })
})

onBeforeUnmount(() => {
  if (loadingTimer) clearTimeout(loadingTimer)
  if (bgTimer) clearInterval(bgTimer)
  revealObserver?.disconnect()
})
</script>

<style scoped>
/* ============ 进场 Loading 揭幕 ============ */
.loader {
  position: fixed;
  inset: 0;
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  animation: loaderOut 0.6s ease 1.6s both;
}
.loader-bg {
  position: absolute;
  inset: 0;
  background-image: url('https://images.unsplash.com/photo-1469474968028-56623f02e42e?auto=format&fit=crop&w=1920&q=80');
  background-size: cover;
  background-position: center;
  filter: blur(6px) brightness(0.5);
  transform: scale(1.05);
}
.loader-brand {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #fff;
}
.loader-logo {
  font-size: 36px;
  color: #7fd8e4;
  animation: logoIn 0.6s ease 0.2s both;
}
.loader-cn {
  position: relative;
  overflow: hidden;
  font-size: 52px;
  font-weight: 800;
  animation: heroBrand 1.4s cubic-bezier(0.16, 1, 0.3, 1) 0.3s both;
}
.loader-cn::after {
  content: '';
  position: absolute;
  top: 0;
  left: -70%;
  width: 45%;
  height: 100%;
  background: linear-gradient(105deg, transparent, rgba(255, 255, 255, 0.65), transparent);
  animation: shine 1.1s ease 0.9s both;
}
.loader-en {
  font-size: 12px;
  letter-spacing: 6px;
  opacity: 0.8;
  animation: logoIn 0.6s ease 0.5s both;
}
@keyframes heroBrand {
  0% { opacity: 0; transform: scale(1.9); letter-spacing: 46px; filter: blur(26px); }
  55% { opacity: 1; transform: scale(0.96); filter: blur(0); }
  100% { opacity: 1; transform: scale(1); letter-spacing: 8px; filter: blur(0); }
}
@keyframes shine {
  from { left: -70%; }
  to { left: 130%; }
}
@keyframes logoIn {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes loaderOut {
  to { opacity: 0; visibility: hidden; }
}

/* ============ 开发者介绍区（第一屏 · 左下布局） ============ */
.developer {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}
.dev-bg {
  position: absolute;
  inset: 0;
  background: #0a1a1e;
}
.dev-bg-img {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transition: opacity 1.4s ease;
}
.dev-overlay {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(to top, rgba(3, 14, 18, 0.85) 0%, rgba(3, 14, 18, 0.42) 44%, rgba(3, 14, 18, 0.14) 100%),
    linear-gradient(to right, rgba(3, 14, 18, 0.58) 0%, rgba(3, 14, 18, 0.06) 60%);
}
.dev-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 960px;
  padding: 0 64px 78px;
  color: #fff;
}

.dev-slogan {
  font-size: 14px;
  letter-spacing: 3px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 28px;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
}

.dev-hero {
  display: flex;
  align-items: center;
  gap: 28px;
  margin-bottom: 22px;
}
.avatar {
  width: 108px;
  height: 108px;
  flex: none;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.75);
  box-shadow: 0 12px 34px rgba(0, 0, 0, 0.5);
  background: #068fa5;
}
.avatar img { width: 100%; height: 100%; object-fit: cover; display: block; }
.avatar-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--ht-font-brush);
  font-size: 48px;
  color: #fff;
}
.dev-name {
  font-family: var(--ht-font-brush);
  font-size: clamp(52px, 8vw, 88px);
  font-weight: 700;
  line-height: 1.08;
  margin: 0;
  letter-spacing: 0.04em;
  text-shadow: 0 3px 22px rgba(0, 0, 0, 0.6);
}
.dev-handle {
  font-size: clamp(17px, 2.2vw, 22px);
  color: rgba(255, 255, 255, 0.92);
  margin: 8px 0 0;
  text-shadow: 0 1px 10px rgba(0, 0, 0, 0.55);
}

.dev-intro {
  font-size: 15px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 26px;
  max-width: 660px;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
}

.dev-kicker {
  font-size: 12px;
  letter-spacing: 4px;
  color: #7fd8e4;
  margin: 0 0 16px;
}
.dev-feature-row {
  display: flex;
  flex-wrap: wrap;
  gap: 18px 40px;
  margin-bottom: 30px;
}
.dev-feature {
  display: flex;
  align-items: center;
  gap: 12px;
}
.dev-feature-icon {
  flex: none;
  width: 42px;
  height: 42px;
  font-size: 20px;
  color: #7fd8e4;
  background: rgba(127, 216, 228, 0.16);
  backdrop-filter: blur(4px);
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.dev-feature b {
  display: block;
  font-family: var(--ht-font-brush);
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.04em;
}
.dev-feature span {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.65);
  margin-top: 2px;
}

.dev-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}
.dev-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 11px 26px;
  border: 1px solid rgba(255, 255, 255, 0.55);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  color: #fff;
  font-size: 14px;
  letter-spacing: 2px;
  cursor: pointer;
  transition: background 0.18s, transform 0.18s;
}
.dev-btn:hover { background: rgba(255, 255, 255, 0.22); transform: translateY(-2px); }
.dev-mailto {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  text-decoration: none;
  transition: color 0.18s;
}
.dev-mailto:hover { color: #fff; }

/* 响应式：小屏 */
@media (max-width: 760px) {
  .dev-content { padding: 0 24px 56px; }
  .dev-hero { gap: 18px; }
  .avatar { width: 84px; height: 84px; }
  .avatar-fallback { font-size: 38px; }
  .dev-name { font-size: clamp(40px, 11vw, 56px); }
  .dev-feature-row { gap: 14px 22px; }
  .dev-intro { font-size: 14px; }
}

/* ============ Hero 全屏欢迎区（第二屏） ============ */
.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  padding: 80px 20px 60px;
  text-align: center;
  overflow: hidden;
}
.hero-inner { max-width: 680px; margin: 0 auto; position: relative; z-index: 2; }
.hero h1 {
  font-family: var(--ht-font-brush);
  font-size: clamp(40px, 7vw, 64px);
  font-weight: 700;
  margin: 12px 0 16px;
  letter-spacing: 0.06em;
  text-shadow: 0 2px 18px rgba(0, 0, 0, 0.55);
}
.hero-hello {
  font-size: 13px;
  letter-spacing: 5px;
  opacity: 0.9;
  margin: 0;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
}
.hero-sub {
  font-size: 15px;
  opacity: 0.92;
  margin: 0 0 30px;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
}
.search-bar { display: flex; gap: 10px; }
.search-bar :deep(.el-input__wrapper) { border-radius: 12px; }

/* 逐行浮现 */
.anim-line {
  opacity: 0;
  animation: lineUp 0.8s cubic-bezier(0.22, 1, 0.36, 1) var(--d, 0s) both;
}
@keyframes lineUp {
  from { opacity: 0; transform: translateY(26px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 装饰线条动画 */
.hero-lines { position: absolute; inset: 0; z-index: 1; pointer-events: none; }
.hline {
  position: absolute;
  left: 0;
  width: 160px;
  height: 1px;
  background: rgba(255, 255, 255, 0.3);
  animation: hmove 11s linear infinite;
}
@keyframes hmove {
  from { transform: translateX(-220px); }
  to { transform: translateX(calc(100vw + 220px)); }
}

/* 滚动提示 */
.scroll-tip {
  position: absolute;
  bottom: 26px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  color: #fff;
  cursor: pointer;
}
.scroll-circle {
  width: 34px;
  height: 34px;
  border: 1.5px solid rgba(255, 255, 255, 0.85);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  animation: bounce 1.8s ease-in-out infinite;
}
.scroll-text { font-size: 11px; letter-spacing: 3px; opacity: 0.85; }
@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(7px); }
}

/* ============ 滚动浮现通用 ============ */
.reveal {
  opacity: 0;
  transform: translateY(30px);
  transition: opacity 0.7s ease, transform 0.7s ease;
}
.reveal.revealed { opacity: 1; transform: none; }

/* ============ 区块通用标题 ============ */
.kicker {
  font-size: 12px;
  letter-spacing: 5px;
  color: #7fd8e4;
  text-shadow: 0 1px 6px rgba(0, 0, 0, 0.45);
  margin: 0 0 6px;
}
.features-title {
  font-family: var(--ht-font-brush);
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  text-shadow: 0 2px 14px rgba(0, 0, 0, 0.5);
  margin: 0 0 22px;
  letter-spacing: 0.08em;
}

/* ============ 快捷入口容器 ============ */
.features { padding-top: 12px; }

/* 快捷入口 */
.quick {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin: 6px 0 46px;
}
.quick-item {
  background: rgba(247, 248, 246, 0.94);
  border-radius: 14px;
  padding: 18px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transition: transform 0.18s, box-shadow 0.18s;
}
.quick-item:hover { transform: translateY(-4px); box-shadow: 0 10px 26px rgba(0, 0, 0, 0.18); }
.emoji { font-size: 28px; color: #068fa5; }
.quick-item div { font-size: 15px; font-weight: 600; color: #212012; }
.quick-item b { display: block; font-size: 12px; font-weight: 400; color: #a3a29f; margin-top: 2px; }

/* ============ 编号式必玩榜单 ============ */
.ranking {
  background: rgba(0, 0, 0, 0.28);
  backdrop-filter: blur(3px);
  -webkit-backdrop-filter: blur(3px);
  border-radius: 18px;
  padding: 28px 26px 20px;
  margin-bottom: 46px;
}
.rank-list { list-style: none; margin: 0; padding: 0; }
.rank-item {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 17px 6px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.16);
  cursor: pointer;
  color: #fff;
  transition: background 0.2s, padding-left 0.2s;
}
.rank-item:last-child { border-bottom: none; }
.rank-item:hover { background: rgba(255, 255, 255, 0.07); padding-left: 12px; }
.rank-no {
  font-size: 24px;
  font-weight: 800;
  font-style: italic;
  color: #7fd8e4;
  width: 44px;
  flex: none;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.45);
  transition: color 0.2s;
}
.rank-item.active .rank-no { color: #fff; }
.rank-name {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.45);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}
.rank-item.active .rank-name { color: #aee8f0; }
.rank-tag {
  font-style: normal;
  font-size: 11px;
  font-weight: 400;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.35);
  border-radius: 999px;
  padding: 2px 8px;
  margin-left: 8px;
  vertical-align: 2px;
}
.rank-meta {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  flex: none;
}
.rank-rating { display: inline-flex; align-items: center; gap: 3px; color: #ffc558; font-weight: 600; }
.rank-arrow {
  flex: none;
  opacity: 0;
  transform: translateX(-8px);
  transition: opacity 0.2s, transform 0.2s;
  color: #7fd8e4;
}
.rank-item.active .rank-arrow { opacity: 1; transform: translateX(0); }
.rank-skeleton { --el-skeleton-color: rgba(255,255,255,0.12); }

/* 跟随鼠标的图片 */
.float-img {
  position: fixed;
  z-index: 90;
  width: 280px;
  height: 216px;
  border-radius: 14px;
  overflow: hidden;
  pointer-events: none;
  box-shadow: 0 18px 44px rgba(0, 0, 0, 0.4);
  transform: rotate(-2.5deg);
}
.float-img img { width: 100%; height: 100%; object-fit: cover; display: block; }
.float-cap {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 22px 12px 8px;
  font-size: 12px;
  color: #fff;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.65));
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.pop-enter-active { transition: opacity 0.22s ease, transform 0.22s ease; }
.pop-enter-from { opacity: 0; transform: rotate(-2.5deg) scale(0.85); }
.pop-leave-active { transition: opacity 0.15s ease; }
.pop-leave-to { opacity: 0; }

/* ============ 周边热门 ============ */
.nearby { margin-bottom: 46px; }
.wave-wrap { animation: wave 5.5s ease-in-out infinite; }
.wave-wrap:hover { animation-play-state: paused; }
@keyframes wave {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-9px); }
}

/* ============ 底部行动区 ============ */
.cta {
  background: linear-gradient(135deg, #056270, #068fa5);
  border-radius: 18px;
  padding: 34px 36px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 14px 40px rgba(6, 143, 165, 0.35);
}
.cta-text { flex: 1; }
.cta-text h3 {
  margin: 0 0 6px;
  font-family: var(--ht-font-brush);
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.08em;
}
.cta-text p { margin: 0; font-size: 13px; color: rgba(255, 255, 255, 0.78); }
.cta-btn {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  color: #056270;
  border: none;
  border-radius: 999px;
  padding: 13px 26px;
  font-size: 16px;
  font-weight: 800;
  cursor: pointer;
  transition: transform 0.18s, box-shadow 0.18s;
}
.cta-btn:hover { transform: scale(1.06); box-shadow: 0 8px 22px rgba(0, 0, 0, 0.22); }

/* ============ 响应式 ============ */
@media (max-width: 700px) {
  .quick { grid-template-columns: repeat(2, 1fr); }
  .features-title { font-size: 22px; }
  .rank-name { font-size: 15px; }
  .rank-no { font-size: 19px; width: 34px; }
  .rank-meta { display: none; }
  .float-img { display: none; }
  .cta { flex-direction: column; text-align: center; }
}

/* 减弱动态效果偏好 */
@media (prefers-reduced-motion: reduce) {
  .anim-line { animation: none; opacity: 1; }
  .hline, .wave-wrap, .scroll-circle { animation: none; }
  .reveal { transition: none; }
}
</style>
