<template>
  <div class="favorites">
    <van-nav-bar title="我的收藏" />

    <template v-if="routeFavs.length">
      <div class="group-title">路线</div>
      <van-cell-group inset>
        <van-swipe-cell v-for="f in routeFavs" :key="f.id">
          <van-cell
            :title="f.route?.title || '路线'"
            :label="`${f.route?.destination || ''} · ${f.route?.days || ''} 天`"
            is-link
            @click="router.push(`/route/${f.targetId}`)"
          />
          <template #right>
            <van-button square type="danger" text="取消" @click="remove(f)" />
          </template>
        </van-swipe-cell>
      </van-cell-group>
    </template>

    <template v-if="scenicFavs.length">
      <div class="group-title">景点</div>
      <van-cell-group inset>
        <van-swipe-cell v-for="f in scenicFavs" :key="f.id">
          <van-cell
            :title="f.scenic?.name"
            :label="f.scenic?.address"
            is-link
            @click="router.push(`/scenic/${f.targetId}`)"
          />
          <template #right>
            <van-button square type="danger" text="取消" @click="remove(f)" />
          </template>
        </van-swipe-cell>
      </van-cell-group>
    </template>

    <van-empty v-if="!routeFavs.length && !scenicFavs.length && !loading" description="还没有收藏" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../../api/index.js'

const router = useRouter()
const list = ref([])
const loading = ref(true)

const routeFavs = computed(() => list.value.filter((f) => f.targetType === 1))
const scenicFavs = computed(() => list.value.filter((f) => f.targetType === 3))

function load() {
  loading.value = true
  api.getFavorites()
    .then((res) => { list.value = res.data || [] })
    .catch((e) => showToast(e.message))
    .finally(() => { loading.value = false })
}

function remove(f) {
  api.removeFavorite(f.targetId, f.targetType)
    .then(() => { showToast('已取消收藏'); load() })
    .catch((e) => showToast(e.message))
}

onMounted(load)
</script>

<style scoped>
.favorites { min-height: 100vh; padding-bottom: 40px; }
.group-title { font-size: 14px; font-weight: 700; color: #666; margin: 14px 16px 8px; }
</style>
