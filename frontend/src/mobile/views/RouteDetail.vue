<template>
  <div class="route-detail">
    <van-nav-bar title="路线详情" left-arrow @click-left="router.back()" />

    <div v-if="detail" class="body">
      <div class="head-card">
        <div class="title">{{ detail.title }}</div>
        <div class="meta">
          {{ detail.destination }} · {{ detail.days }} 天 · 同行：{{ companionLabel(detail.companionType) }}
        </div>
        <div v-if="detail.budgetMin || detail.budgetMax" class="meta">
          预算 {{ detail.budgetMin || 0 }}-{{ detail.budgetMax || 0 }} 元/天
        </div>
        <div v-if="detail.preference" class="meta">偏好：{{ detail.preference }}</div>
      </div>

      <van-cell-group v-for="day in detail.dayPlans" :key="day.dayNumber" inset :title="`第 ${day.dayNumber} 天`">
        <van-cell
          v-for="(s, i) in day.scenics"
          :key="s.scenicId || i"
          :title="s.name || '未命名景点'"
          :label="s.address || (s.stayDuration ? `建议停留 ${s.stayDuration} 分钟` : '')"
        >
          <template #icon>
            <span class="num">{{ i + 1 }}</span>
          </template>
          <template #value>
            <van-tag v-if="s.poiType" plain>{{ s.poiType }}</van-tag>
          </template>
        </van-cell>
        <van-cell v-if="!day.scenics || !day.scenics.length" title="本日暂无安排" />
      </van-cell-group>
    </div>
    <van-skeleton v-else title :row="6" style="margin-top: 16px" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { showToast } from 'vant'
import api from '../../api/index.js'
import { companionLabel } from '../../utils/format.js'

const route = useRoute()
const detail = ref(null)

onMounted(() => {
  api.getRoute(route.params.id)
    .then((res) => { detail.value = res.data })
    .catch((e) => showToast(e.message))
})
</script>

<style scoped>
.route-detail { min-height: 100vh; padding-bottom: 40px; }
.body { padding: 8px 0; }
.head-card {
  background: linear-gradient(135deg, #068fa5, #057485); color: #fff;
  border-radius: 14px; padding: 18px; margin: 4px 12px 14px;
}
.title { font-size: 20px; font-weight: 700; }
.meta { margin-top: 6px; font-size: 13px; opacity: 0.95; }
.num {
  width: 24px; height: 24px; border-radius: 50%; background: #d8eef1; color: #068fa5;
  display: flex; align-items: center; justify-content: center; font-weight: 700; font-size: 13px;
  margin-right: 10px; flex-shrink: 0;
}
</style>
