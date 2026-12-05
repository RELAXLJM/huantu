<template>
  <div class="routes">
    <van-nav-bar title="我的路线" />

    <van-button type="primary" round block style="margin: 12px; width: calc(100% - 24px)" @click="router.push('/route/generate')">
      生成新路线
    </van-button>

    <div v-if="routes.length" class="list">
      <van-swipe-cell v-for="r in routes" :key="r.id">
        <van-cell
          :title="r.title"
          :label="`${r.destination} · ${r.days} 天 · ${companionLabel(r.companionType)}`"
          is-link
          @click="router.push(`/route/${r.id}`)"
        >
          <template #value>
            <van-tag :type="statusTag(r.status)" plain>{{ statusLabel(r.status) }}</van-tag>
          </template>
        </van-cell>
        <template #right>
          <van-button v-if="r.status === 0" square type="primary" text="保存" @click="save(r)" />
          <van-button square type="danger" text="删除" @click="del(r)" />
        </template>
      </van-swipe-cell>
    </div>
    <van-empty v-else description="还没有路线，去生成一条吧" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import api from '../../api/index.js'
import { companionLabel } from '../../utils/format.js'

const router = useRouter()
const routes = ref([])

function statusLabel(s) { return { 0: '草稿', 1: '已保存', 2: '已结束' }[s] || '草稿' }
function statusTag(s) { return { 0: 'primary', 1: 'success', 2: 'warning' }[s] || 'primary' }

function load() {
  api.getRoutes().then((res) => { routes.value = res.data || [] }).catch((e) => showToast(e.message))
}

function save(r) {
  api.updateRoute(r.id, { status: 1 })
    .then(() => { showToast('路线已保存'); load() })
    .catch((e) => showToast(e.message))
}

function del(r) {
  showConfirmDialog({ title: '提示', message: '确定删除这条路线？' })
    .then(() => api.deleteRoute(r.id))
    .then(() => { showToast('已删除'); load() })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.routes { min-height: 100vh; }
.list { padding: 0 12px 40px; }
.list :deep(.van-swipe-cell) { border-radius: 10px; overflow: hidden; margin-bottom: 10px; }
</style>
