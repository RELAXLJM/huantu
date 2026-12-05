<template>
  <div class="footprint">
    <van-nav-bar title="我的足迹" />

    <div v-if="cityStats.length" class="stats">
      <div v-for="c in cityStats" :key="c.city" class="stat-card">
        <div class="city">{{ c.city || '未知' }}</div>
        <div class="count">{{ c.count }} 次打卡</div>
        <div class="last">最近：{{ c.lastVisit }}</div>
      </div>
    </div>

    <div class="group-title">打卡记录</div>
    <van-cell-group v-if="footprints.length" inset>
      <van-cell v-for="f in footprints" :key="f.id" :title="f.scenicName || '景点'" :label="f.city">
        <template #value>
          <span class="time">{{ f.createdAt }}</span>
        </template>
      </van-cell>
    </van-cell-group>
    <van-empty v-else-if="!loading" description="还没有打卡记录，去景点页面打卡吧" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import api from '../../api/index.js'

const footprints = ref([])
const cityStats = ref([])
const loading = ref(true)

onMounted(() => {
  loading.value = true
  Promise.all([
    api.getFootprints().then((res) => { footprints.value = res.data || [] }),
    api.getFootprintMap().then((res) => { cityStats.value = res.data || [] })
  ])
    .catch((e) => showToast(e.message))
    .finally(() => { loading.value = false })
})
</script>

<style scoped>
.footprint { min-height: 100vh; padding-bottom: 40px; }
.stats { display: grid; grid-template-columns: repeat(2, 1fr); gap: 10px; padding: 12px; }
.stat-card { background: #fff; border-radius: 12px; padding: 14px; box-shadow: 0 1px 6px rgba(0,0,0,0.04); }
.city { font-size: 16px; font-weight: 700; }
.count { color: #068fa5; font-weight: 600; margin-top: 6px; }
.last { font-size: 12px; color: #999; margin-top: 4px; }
.group-title { font-size: 14px; font-weight: 700; color: #666; margin: 14px 16px 8px; }
.time { font-size: 12px; color: #999; }
</style>
