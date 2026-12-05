<template>
  <div class="page">
    <el-button text @click="$router.back()"><el-icon><ArrowLeft /></el-icon> 返回</el-button>

    <div v-if="detail" class="detail">
      <div class="head-card">
        <h2 class="title"><el-icon><MapLocation /></el-icon> {{ detail.title }}</h2>
        <div class="meta">
          {{ detail.destination }} · {{ detail.days }} 天 ·
          同行：{{ companionLabel(detail.companionType) }}
          <span v-if="detail.budgetMin || detail.budgetMax"> · 预算 {{ detail.budgetMin || 0 }}-{{ detail.budgetMax || 0 }} 元/天</span>
        </div>
        <div v-if="detail.preference" class="pref">偏好：{{ detail.preference }}</div>
      </div>

      <div v-for="day in detail.dayPlans" :key="day.dayNumber" class="ht-card day-card">
        <h3 class="day-title"><el-icon><Calendar /></el-icon> 第 {{ day.dayNumber }} 天</h3>
        <div v-for="(s, i) in day.scenics" :key="s.scenicId || i" class="scenic-item">
          <div class="num">{{ i + 1 }}</div>
          <div class="s-info">
            <div class="s-name">{{ s.name || '未命名景点' }}</div>
            <div class="s-addr" v-if="s.address">{{ s.address }}</div>
            <div class="s-tips" v-if="s.stayDuration"><el-icon><Clock /></el-icon> 建议停留 {{ s.stayDuration }} 分钟</div>
          </div>
          <el-tag v-if="s.poiType" size="small" effect="plain">{{ s.poiType }}</el-tag>
        </div>
        <el-empty v-if="!day.scenics || !day.scenics.length" description="本日暂无安排" :image-size="50" />
      </div>
    </div>
    <el-skeleton v-else :rows="6" animated />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import { companionLabel } from '../../utils/format.js'

// 注意：route 是 vue-router 的路由对象（取 params 用），接口数据放在 detail 中
const route = useRoute()
const detail = ref(null)

onMounted(() => {
  api.getRoute(route.params.id)
    .then(res => { detail.value = res.data })
    .catch(e => ElMessage.error(e.message))
})
</script>

<style scoped>
.detail { max-width: 720px; margin: 0 auto; }
.head-card { background: linear-gradient(135deg, #068fa5, #057485); color: #fff; border-radius: 16px; padding: 24px; margin-bottom: 20px; }
.title { margin: 0; font-size: 22px; font-weight: 700; }
.meta { margin-top: 8px; font-size: 14px; opacity: 0.95; }
.pref { margin-top: 6px; font-size: 13px; opacity: 0.85; }
.day-card { margin-bottom: 16px; }
.day-title { margin: 0 0 12px; font-size: 17px; font-weight: 700; }
.scenic-item { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
.scenic-item:last-child { border-bottom: none; }
.num { width: 28px; height: 28px; border-radius: 50%; background: #d8eef1; color: #068fa5; display: flex; align-items: center; justify-content: center; font-weight: 700; flex-shrink: 0; }
.s-info { flex: 1; }
.s-name { font-weight: 600; }
.s-addr { font-size: 12px; color: #a3a29f; margin-top: 2px; }
.s-tips { font-size: 12px; color: #068fa5; margin-top: 2px; }
</style>
