<template>
  <div class="detail">
    <van-nav-bar title="景点详情" left-arrow @click-left="router.back()" />

    <div v-if="scenic">
      <!-- 图片轮播 -->
      <van-swipe v-if="imgs.length" class="cover" :autoplay="3000" indicator-color="#fff">
        <van-swipe-item v-for="im in imgs" :key="im">
          <img :src="im" class="cover-img" alt="" />
        </van-swipe-item>
      </van-swipe>

      <!-- 名称与评分 -->
      <van-cell-group inset style="margin-top: 12px">
        <van-cell>
          <template #title>
            <span class="name-row">
              <span class="name">{{ scenic.name }}</span>
              <van-tag type="primary" plain>{{ typeLabel }}</van-tag>
            </span>
          </template>
          <template #label>
            <span class="meta">
              <span v-if="scenic.rating" class="rating">★ {{ scenic.rating }}</span>
              <span class="city">{{ scenic.city }}</span>
            </span>
          </template>
        </van-cell>
      </van-cell-group>

      <!-- 详细信息 -->
      <van-cell-group inset title="详细信息">
        <van-cell v-if="scenic.address" icon="location-o" title="地址" :label="scenic.address" />
        <van-cell v-if="scenic.openTime" icon="clock-o" title="营业时间" :label="scenic.openTime" />
        <van-cell v-if="scenic.priceInfo" icon="gold-coin-o" title="门票 / 人均" :label="scenic.priceInfo" />
        <van-cell v-if="scenic.tag" icon="label-o" title="标签" :label="scenic.tag" />
      </van-cell-group>

      <!-- 天气 -->
      <van-cell-group v-if="weather" inset title="当地天气">
        <van-cell>
          <template #title>{{ weather.city }}</template>
          <template #value><span class="w-temp">{{ weather.dayTemp }}°</span></template>
          <template #label>{{ weather.dayWeather }} · {{ weather.dayWind }} {{ weather.dayPower }}</template>
        </van-cell>
      </van-cell-group>
    </div>
    <van-skeleton v-else title :row="6" style="margin: 16px 12px" />

    <!-- 底部操作栏（含安全区） -->
    <div v-if="scenic" class="action-bar">
      <van-button type="primary" block @click="handleCheckin">打卡</van-button>
      <van-button plain block @click="handleFavorite">收藏</van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import api, { isLoggedIn } from '../../api/index.js'
import { splitImages, poiTypeLabel, resolveImageUrl } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()

const scenic = ref(null)
const weather = ref(null)

const imgs = computed(() => (scenic.value ? splitImages(scenic.value.images).map(resolveImageUrl) : []))
const typeLabel = computed(() => poiTypeLabel(scenic.value?.poiType))

function requireLogin() {
  if (!isLoggedIn()) {
    showToast('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

function handleCheckin() {
  if (!requireLogin()) return
  api.checkin(scenic.value.id)
    .then(() => showSuccessToast('打卡成功'))
    .catch((e) => showToast(e.message))
}

function handleFavorite() {
  if (!requireLogin()) return
  api.addFavorite(scenic.value.id, 3)
    .then(() => showSuccessToast('已收藏'))
    .catch((e) => showToast(e.message))
}

onMounted(() => {
  const id = route.params.id
  api.getScenic(id)
    .then((res) => {
      scenic.value = res.data
      if (res.data?.cityCode) {
        api.weather(res.data.cityCode).then((r) => { weather.value = r.data }).catch(() => {})
      }
    })
    .catch((e) => showToast(e.message))
})
</script>

<style scoped>
.detail { padding-bottom: calc(84px + env(safe-area-inset-bottom)); }
.cover { height: 240px; background: #eaf5f6; }
.name-row { display: inline-flex; align-items: center; gap: 8px; }
.name { font-size: 18px; font-weight: 700; }
.meta { display: inline-flex; align-items: center; gap: 10px; font-size: 13px; color: var(--ht-muted); }
.rating { color: #e6a23c; font-weight: 600; }
.w-temp { font-size: 24px; font-weight: 700; color: var(--ht-primary); }

.action-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  gap: 12px;
  padding: 10px 16px calc(10px + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1px solid #eee;
}
</style>
