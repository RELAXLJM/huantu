<template>
  <div class="home">
    <!-- 品牌 + 搜索区 -->
    <div class="hero">
      <div class="brand">寰途</div>
      <div class="slogan">探索城市 · 规划旅程 · 分享故事</div>
      <van-search
        v-model="keyword"
        shape="round"
        placeholder="搜索景点、美食、目的地"
        @search="doSearch"
      />
    </div>

    <!-- 快捷入口 -->
    <van-grid :column-num="4" :border="false" class="quick">
      <van-grid-item icon="search" text="探索" to="/explore" />
      <van-grid-item icon="friends-o" text="社区" to="/community" />
      <van-grid-item icon="location-o" text="路线" to="/routes" />
      <van-grid-item icon="star-o" text="收藏" to="/favorites" />
    </van-grid>

    <!-- 必玩榜单 -->
    <div class="section">
      <div class="section-title">{{ rankCity }} 必玩榜</div>
      <div v-if="rankings.length" class="rank-list">
        <div v-for="(s, i) in rankings" :key="s.id" class="rank-item" @click="router.push(`/scenic/${s.id}`)">
          <span class="rank-no" :class="{ top: i < 3 }">{{ i + 1 }}</span>
          <img v-if="cover(s)" :src="cover(s)" class="rank-img" alt="" />
          <div v-else class="rank-img rank-img--ph"></div>
          <div class="rank-info">
            <div class="rank-name">{{ s.name }}</div>
            <div class="rank-meta">{{ s.city }}<span v-if="s.rating"> · {{ s.rating }} 分</span></div>
          </div>
          <van-icon name="arrow" class="rank-arrow" />
        </div>
      </div>
      <van-skeleton v-else title :row="3" />
    </div>

    <!-- 周边热门 -->
    <div class="section">
      <div class="section-title">周边热门</div>
      <div v-if="nearby.length" class="nearby-grid">
        <div v-for="s in nearby" :key="s.id" class="nearby-card" @click="router.push(`/scenic/${s.id}`)">
          <img v-if="cover(s)" :src="cover(s)" class="nearby-img" alt="" />
          <div v-else class="nearby-img nearby-img--ph"></div>
          <div class="nearby-name">{{ s.name }}</div>
          <div class="nearby-meta">{{ s.city }}</div>
        </div>
      </div>
      <van-empty v-else description="暂无数据" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../api/index.js'
import { splitImages, resolveImageUrl } from '../../utils/format.js'

const router = useRouter()
const keyword = ref('')
const rankCity = ref('广州')
const rankings = ref([])
const nearby = ref([])

const cover = (s) => resolveImageUrl(splitImages(s.images)[0]) || ''

function doSearch() {
  router.push({ path: '/explore', query: keyword.value ? { keyword: keyword.value } : {} })
}

onMounted(() => {
  api.rankings(rankCity.value, null, 6).then((res) => { rankings.value = res.data || [] }).catch(() => {})
  api.nearbyScenics(rankCity.value, 8).then((res) => { nearby.value = res.data || [] }).catch(() => {})
})
</script>

<style scoped>
.home { min-height: 100vh; padding-bottom: calc(64px + env(safe-area-inset-bottom)); }

.hero {
  background: linear-gradient(135deg, #068fa5, #056270);
  padding: 22px 16px 8px;
}
.brand { color: #fff; font-size: 26px; font-weight: 800; letter-spacing: 2px; }
.slogan { color: rgba(255, 255, 255, 0.85); font-size: 13px; margin-top: 4px; }
.hero :deep(.van-search) { padding: 10px 0 2px; }
.hero :deep(.van-search__content) { background: #fff; }

.quick { margin-top: 8px; }

.section { margin: 4px 12px 0; }
.section-title { font-size: 17px; font-weight: 700; margin: 14px 4px 10px; }

.rank-list { background: #fff; border-radius: 12px; overflow: hidden; }
.rank-item {
  display: flex; align-items: center; gap: 12px; padding: 12px 14px;
  border-bottom: 1px solid #f2f2f2;
}
.rank-item:last-child { border-bottom: none; }
.rank-no {
  width: 22px; text-align: center; font-size: 16px; font-weight: 800;
  font-style: italic; color: #bbb; flex-shrink: 0;
}
.rank-no.top { color: #ff8f1f; }
.rank-img { width: 52px; height: 52px; border-radius: 8px; object-fit: cover; flex-shrink: 0; }
.rank-img--ph { background: linear-gradient(135deg, #d8eef1, #a3d8e0); }
.rank-info { flex: 1; min-width: 0; }
.rank-name { font-size: 15px; font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rank-meta { font-size: 12px; color: #999; margin-top: 2px; }
.rank-arrow { color: #c8c8c8; }

.nearby-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; }
.nearby-card { background: #fff; border-radius: 12px; overflow: hidden; }
.nearby-img { width: 100%; height: 110px; object-fit: cover; display: block; }
.nearby-img--ph { background: linear-gradient(135deg, #d8eef1, #a3d8e0); }
.nearby-name { font-size: 14px; font-weight: 600; padding: 8px 10px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.nearby-meta { font-size: 12px; color: #999; padding: 2px 10px 10px; }
</style>
