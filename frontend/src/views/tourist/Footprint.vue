<template>
  <div class="page">
    <h2 class="section-title"><el-icon><Location /></el-icon> 我的足迹</h2>

    <!-- 城市统计 -->
    <div v-if="cityStats.length" class="stats">
      <div v-for="c in cityStats" :key="c.city" class="stat-card">
        <div class="city">{{ c.city || '未知' }}</div>
        <div class="count">{{ c.count }} 次打卡</div>
        <div class="last">最近：{{ c.lastVisit }}</div>
      </div>
    </div>

    <h3 class="sub-title" style="margin-top: 28px"><el-icon><MapLocation /></el-icon> 打卡记录</h3>
    <div v-if="footprints.length" class="timeline-panel">
      <el-timeline style="padding-left: 8px">
        <el-timeline-item
          v-for="f in footprints"
          :key="f.id"
          :timestamp="f.createdAt"
          placement="top"
          type="success"
        >
          <div class="fp-name">{{ f.scenicName || '景点' }}</div>
          <div class="fp-city muted">{{ f.city }}</div>
        </el-timeline-item>
      </el-timeline>
    </div>
    <el-empty v-else-if="!loading" description="还没有打卡记录，去景点页面打卡吧" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const footprints = ref([])
const cityStats = ref([])
const loading = ref(true)

onMounted(() => {
  loading.value = true
  Promise.all([
    api.getFootprints().then(res => { footprints.value = res.data || [] }),
    api.getFootprintMap().then(res => { cityStats.value = res.data || [] })
  ])
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
})
</script>

<style scoped>
.stats { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 14px; }
.stat-card { background: rgba(247, 248, 246, 0.95); border-radius: 14px; padding: 18px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
.city { font-size: 16px; font-weight: 700; }
.count { color: #068fa5; font-weight: 600; margin-top: 6px; }
.last { font-size: 12px; color: #61605c; margin-top: 4px; }
.sub-title {
  display: flex; align-items: center; gap: 6px;
  font-size: 16px; font-weight: 700; color: #fff;
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.55);
  margin-bottom: 16px;
}
/* 时间轴面板：半透明浅色底，避免被背景图干扰 */
.timeline-panel {
  max-width: 640px;
  background: rgba(247, 248, 246, 0.93);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  border-radius: 14px;
  padding: 20px 20px 6px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.14);
}
.fp-name { font-weight: 600; color: #212012; }
.fp-city { font-size: 13px; margin-top: 2px; color: #61605c; }
/* 时间戳文字加深 */
.timeline-panel :deep(.el-timeline-item__timestamp) { color: #61605c; }
</style>
