<template>
  <div class="page">
    <h2 class="section-title"><el-icon><MapLocation /></el-icon> 景点探索</h2>

    <!-- 搜索栏 -->
    <div class="ht-card" style="margin-bottom: 20px">
      <div class="search-row">
        <el-input v-model="keyword" placeholder="输入景点名称 / 城市，如：广州塔、北京" size="large" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="poiType" placeholder="类型" size="large" style="width: 140px" clearable>
          <el-option label="景点" value="scenic" />
          <el-option label="美食" value="food" />
          <el-option label="住宿" value="hotel" />
          <el-option label="购物" value="shopping" />
        </el-select>
        <el-button type="primary" size="large" :loading="loading" @click="search">搜索</el-button>
      </div>
    </div>

    <!-- 搜索结果 -->
    <div v-if="scenics.length" class="ht-grid">
      <ScenicCard v-for="s in scenics" :key="s.id || s.name" :scenic="s" />
    </div>
    <el-empty v-else-if="searched && !loading" description="没有找到相关景点，换个关键词试试，或看看下方推荐" />

    <!-- 推荐景点（未搜索 / 搜索无结果时展示） -->
    <div v-if="recommendations.length" class="recommend">
      <h3 class="recommend-title">
        <el-icon><MagicStick /></el-icon>
        {{ scenics.length ? '猜你喜欢' : '热门推荐' }}
      </h3>
      <div class="ht-grid">
        <ScenicCard v-for="s in recommendations" :key="'r-' + (s.id || s.name)" :scenic="s" />
      </div>
    </div>
    <el-skeleton v-if="loading" :rows="4" animated />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import ScenicCard from '../../components/ScenicCard.vue'

// 模块级缓存：路由切换离开再返回时保留上次搜索结果
const cache = { keyword: '', poiType: '', scenics: [] }

const route = useRoute()
const keyword = ref(cache.keyword)
const poiType = ref(cache.poiType)
const scenics = ref(cache.scenics)
const searched = ref(false)
const loading = ref(false)
const recommendations = ref([])

function loadRecommendations() {
  api.rankings('广州', null, 8)
    .then(res => { recommendations.value = res.data || [] })
    .catch(() => {})
}

function search() {
  if (!keyword.value.trim()) return ElMessage.warning('请输入搜索关键词')
  loading.value = true
  searched.value = true
  api.searchScenics(keyword.value.trim(), null, poiType.value || null)
    .then(res => {
      scenics.value = res.data || []
      cache.keyword = keyword.value.trim()
      cache.poiType = poiType.value
      cache.scenics = scenics.value
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

onMounted(() => {
  loadRecommendations()
  // 从首页搜索栏跳转过来：带关键词且与缓存不同则重新搜索
  const q = route.query.keyword
  if (q && q !== cache.keyword) {
    keyword.value = q
    search()
  }
})
</script>

<style scoped>
.search-row { display: flex; gap: 12px; }
.recommend { margin-top: 28px; }
.recommend-title {
  display: flex; align-items: center; gap: 8px;
  font-size: 17px; font-weight: 700; color: #fff;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
  margin: 0 0 14px;
}
@media (max-width: 640px) {
  .search-row { flex-direction: column; }
}
</style>
