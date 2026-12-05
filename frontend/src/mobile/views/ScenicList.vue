<template>
  <div>
    <van-nav-bar title="景点探索" />

    <van-search v-model="keyword" placeholder="搜索景点、美食、目的地" @search="onSearch" @clear="onClear" />

    <div class="list">
      <van-cell
        v-for="s in list"
        :key="s.id"
        is-link
        @click="router.push(`/scenic/${s.id}`)"
      >
        <template #icon>
          <img v-if="cover(s)" :src="cover(s)" class="cell-thumb" alt="" />
          <div v-else class="cell-thumb cell-thumb--ph"></div>
        </template>
        <template #title>
          <span class="cell-title">{{ s.name }}</span>
        </template>
        <template #label>
          <span class="cell-label">
            <van-tag v-if="s.rating" plain type="warning" size="medium">{{ s.rating }} 分</van-tag>
            <span class="cell-city">{{ s.city }}</span>
          </span>
        </template>
      </van-cell>

      <van-empty v-if="!loading && !list.length" description="暂无结果，换个关键词试试" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../../api/index.js'
import { splitImages, resolveImageUrl } from '../../utils/format.js'

const router = useRouter()
const keyword = ref('')
const list = ref([])
const loading = ref(false)

const cover = (s) => resolveImageUrl(splitImages(s.images)[0]) || ''

async function load() {
  loading.value = true
  try {
    // 探索接口暂不分页，一次拉取；如需无限滚动，可改用社区 /post/list（带 page/pageSize）
    const res = keyword.value
      ? await api.searchScenics(keyword.value, null, null)
      : await api.nearbyScenics('广州', 30)
    list.value = res.data || []
  } catch (e) {
    showToast(e.message)
  } finally {
    loading.value = false
  }
}

function onSearch() { load() }
function onClear() { keyword.value = ''; load() }

onMounted(load)
</script>

<style scoped>
.list { padding-bottom: calc(64px + env(safe-area-inset-bottom)); }
.cell-thumb {
  width: 56px;
  height: 56px;
  margin-right: 12px;
  border-radius: 8px;
  object-fit: cover;
  display: block;
}
.cell-thumb--ph {
  background: linear-gradient(135deg, #d8eef1, #a3d8e0);
}
.cell-title { font-size: 16px; font-weight: 600; }
.cell-label { display: flex; align-items: center; gap: 8px; }
.cell-city { color: var(--ht-muted); font-size: 12px; }
</style>
