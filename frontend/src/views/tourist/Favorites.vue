<template>
  <div class="page">
    <h2 class="section-title"><el-icon><Star /></el-icon> 我的收藏</h2>

    <template v-if="routeFavs.length">
      <h3 class="sub-title"><el-icon><MapLocation /></el-icon> 路线</h3>
      <div class="fav-list">
        <div v-for="f in routeFavs" :key="f.id" class="fav-card" @click="$router.push(`/route/${f.targetId}`)">
          <div class="info">
            <div class="name">{{ f.route?.title || '路线' }}</div>
            <div class="meta">{{ f.route?.destination }} · {{ f.route?.days }} 天</div>
          </div>
          <el-button type="danger" text @click.stop="remove(f)">取消收藏</el-button>
        </div>
      </div>
    </template>

    <template v-if="scenicFavs.length">
      <h3 class="sub-title" :style="routeFavs.length ? 'margin-top:24px' : ''"><el-icon><Picture /></el-icon> 景点</h3>
      <div class="fav-list">
        <div v-for="f in scenicFavs" :key="f.id" class="fav-card" @click="$router.push(`/scenic/${f.targetId}`)">
          <div class="info">
            <div class="name">{{ f.scenic?.name }}</div>
            <div class="meta">{{ f.scenic?.address }}</div>
          </div>
          <el-button type="danger" text @click.stop="remove(f)">取消收藏</el-button>
        </div>
      </div>
    </template>

    <el-empty v-if="!routeFavs.length && !scenicFavs.length && !loading" description="还没有收藏" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const list = ref([])
const loading = ref(true)

const routeFavs = computed(() => list.value.filter(f => f.targetType === 1))
const scenicFavs = computed(() => list.value.filter(f => f.targetType === 3))

function load() {
  loading.value = true
  api.getFavorites()
    .then(res => { list.value = res.data || [] })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

function remove(f) {
  api.removeFavorite(f.targetId, f.targetType)
    .then(() => { ElMessage.success('已取消收藏'); load() })
    .catch(e => ElMessage.error(e.message))
}

onMounted(load)
</script>

<style scoped>
.sub-title { font-size: 15px; font-weight: 700; color: #61605c; margin: 0 0 10px; }
.fav-list { display: flex; flex-direction: column; gap: 10px; max-width: 720px; }
.fav-card {
  background: #f7f8f6; border-radius: 12px; padding: 14px 18px;
  display: flex; align-items: center; justify-content: space-between;
  cursor: pointer; box-shadow: 0 2px 10px rgba(0,0,0,0.04);
  transition: transform 0.15s;
}
.fav-card:hover { transform: translateX(3px); }
.name { font-weight: 600; }
.meta { font-size: 13px; color: #a3a29f; margin-top: 2px; }
</style>
