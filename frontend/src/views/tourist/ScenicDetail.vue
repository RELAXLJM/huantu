<template>
  <div class="page">
    <el-button text @click="$router.back()"><el-icon><ArrowLeft /></el-icon> 返回</el-button>

    <div v-if="scenic" class="detail">
      <!-- 封面 -->
      <div class="cover">
        <img v-if="imgs.length" :src="imgs[0]" alt="" />
        <div v-else class="cover-ph"><el-icon><Picture /></el-icon></div>
      </div>

      <div class="ht-card" style="margin-top: 20px">
        <div class="head">
          <div>
            <div class="name-row">
              <h2 class="name">{{ scenic.name }}</h2>
              <el-tag :type="typeTag" effect="light" size="small">{{ typeLabel }}</el-tag>
            </div>
            <div class="meta">
              <span v-if="scenic.rating" class="rating"><el-icon><StarFilled /></el-icon> {{ scenic.rating }}</span>
              <span>{{ scenic.city }}</span>
            </div>
          </div>
          <div class="actions">
            <el-button type="primary" @click="handleCheckin"><template #icon><el-icon><Location /></el-icon></template> 打卡</el-button>
            <el-button @click="handleFavorite"><template #icon><el-icon><Star /></el-icon></template> 收藏</el-button>
          </div>
        </div>

        <el-divider />

        <div class="info-grid">
          <div class="info-item" v-if="scenic.address"><div class="label"><el-icon><Location /></el-icon> 地址</div><div>{{ scenic.address }}</div></div>
          <div class="info-item" v-if="scenic.openTime"><div class="label"><el-icon><Clock /></el-icon> 营业时间</div><div>{{ scenic.openTime }}</div></div>
          <div class="info-item" v-if="scenic.priceInfo"><div class="label"><el-icon><Money /></el-icon> 门票/人均</div><div>{{ scenic.priceInfo }}</div></div>
          <div class="info-item" v-if="scenic.tag"><div class="label"><el-icon><PriceTag /></el-icon> 标签</div><div>{{ scenic.tag }}</div></div>
        </div>

        <div v-if="scenic.longitude && scenic.latitude" class="info-item" style="margin-top: 12px">
          <div class="label"><el-icon><Compass /></el-icon> 坐标</div>
          <div>{{ scenic.longitude }}, {{ scenic.latitude }}</div>
        </div>

        <!-- 图片墙 -->
        <template v-if="imgs.length > 1">
          <el-divider />
          <div class="gallery">
            <img v-for="(im, i) in imgs" :key="i" :src="im" alt="" />
          </div>
        </template>
      </div>

      <!-- 天气 -->
      <div class="ht-card" style="margin-top: 20px">
        <div class="weather-head"><span class="section-title" style="margin:0"><el-icon><Sunny /></el-icon> 当地天气</span></div>
        <div v-if="weather" class="weather">
          <div class="w-city">{{ weather.city }}</div>
          <div class="w-temp">{{ weather.dayTemp }}°</div>
          <div class="w-desc">{{ weather.dayWeather }} · {{ weather.dayWind }} {{ weather.dayPower }}</div>
        </div>
        <div v-else class="muted">天气数据暂不可用</div>
      </div>
    </div>

    <el-skeleton v-else :rows="6" animated />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api, { isLoggedIn } from '../../api/index.js'
import { splitImages, poiTypeLabel, poiTypeTag } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()

const scenic = ref(null)
const weather = ref(null)

const imgs = computed(() => scenic.value ? splitImages(scenic.value.images) : [])
const typeLabel = computed(() => poiTypeLabel(scenic.value?.poiType))
const typeTag = computed(() => poiTypeTag(scenic.value?.poiType))

function requireLogin() {
  if (!isLoggedIn()) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

function handleCheckin() {
  if (!requireLogin()) return
  api.checkin(scenic.value.id)
    .then(() => ElMessage.success('打卡成功'))
    .catch(e => ElMessage.error(e.message))
}

function handleFavorite() {
  if (!requireLogin()) return
  api.addFavorite(scenic.value.id, 3)
    .then(() => ElMessage.success('已收藏'))
    .catch(e => ElMessage.error(e.message))
}

onMounted(() => {
  const id = route.params.id
  api.getScenic(id)
    .then(res => {
      scenic.value = res.data
      if (res.data?.cityCode) {
        api.weather(res.data.cityCode).then(r => { weather.value = r.data }).catch(() => {})
      }
    })
    .catch(e => ElMessage.error(e.message))
})
</script>

<style scoped>
.detail { max-width: 860px; }
.cover { height: 320px; border-radius: 16px; overflow: hidden; background: #eaf5f6; }
.cover img { width: 100%; height: 100%; object-fit: cover; }
.cover-ph { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; font-size: 80px; background: linear-gradient(135deg, #d8eef1, #a3d8e0); }

.head { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; }
.name-row { display: flex; align-items: center; gap: 10px; }
.name { margin: 0; font-size: 24px; font-weight: 700; }
.meta { display: flex; gap: 12px; margin-top: 8px; color: #61605c; font-size: 14px; }
.rating { color: #e6a23c; font-weight: 600; }
.actions { display: flex; gap: 10px; flex-shrink: 0; }

.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.info-item .label { font-size: 13px; color: #a3a29f; margin-bottom: 4px; }
.info-item { font-size: 14px; color: #212012; line-height: 1.6; }

.gallery { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.gallery img { width: 100%; height: 120px; object-fit: cover; border-radius: 10px; }

.weather-head { margin-bottom: 12px; }
.weather { display: flex; align-items: baseline; gap: 16px; }
.w-city { font-size: 16px; font-weight: 600; }
.w-temp { font-size: 36px; font-weight: 800; color: #068fa5; }
.w-desc { color: #61605c; font-size: 14px; }

@media (max-width: 640px) {
  .info-grid { grid-template-columns: 1fr; }
  .gallery { grid-template-columns: repeat(2, 1fr); }
}
</style>
