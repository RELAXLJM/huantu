<template>
  <div class="page">
    <div class="head">
      <h2 class="section-title" style="margin:0"><el-icon><MapLocation /></el-icon> 我的路线</h2>
      <el-button type="primary" round @click="$router.push('/route/generate')"><template #icon><el-icon><MagicStick /></el-icon></template> AI 生成新路线</el-button>
    </div>

    <div v-if="routes.length" class="route-list">
      <div v-for="r in routes" :key="r.id" class="route-card" @click="$router.push(`/route/${r.id}`)">
        <div class="info">
          <div class="title">{{ r.title }}</div>
          <div class="meta">{{ r.destination }} · {{ r.days }} 天 · {{ companionLabel(r.companionType) }}</div>
          <div class="time">{{ r.createdAt }}</div>
        </div>
        <div class="ops">
          <el-tooltip content="AI 生成后未手动保存的路线标记为「草稿」，点「保存」后正式留存" placement="top">
            <el-tag :type="statusTag(r.status)" size="small" effect="light">{{ statusLabel(r.status) }}</el-tag>
          </el-tooltip>
          <el-button v-if="r.status === 0" type="primary" text @click.stop="save(r)">保存</el-button>
          <el-button type="danger" text @click.stop="del(r)">删除</el-button>
        </div>
      </div>
    </div>
    <el-empty v-else description="还没有路线，去生成一条吧" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../../api/index.js'
import { companionLabel } from '../../utils/format.js'

const routes = ref([])

function statusLabel(s) { return { 0: '草稿', 1: '已保存', 2: '已结束' }[s] || '草稿' }
function statusTag(s) { return { 0: 'info', 1: 'success', 2: 'warning' }[s] || 'info' }

function load() {
  api.getRoutes().then(res => { routes.value = res.data || [] }).catch(e => ElMessage.error(e.message))
}

function save(r) {
  api.updateRoute(r.id, { status: 1 })
    .then(() => { ElMessage.success('路线已保存'); load() })
    .catch(e => ElMessage.error(e.message))
}

function del(r) {
  ElMessageBox.confirm('确定删除这条路线？', '提示', { type: 'warning' })
    .then(() => api.deleteRoute(r.id))
    .then(() => { ElMessage.success('已删除'); load() })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.route-list { display: flex; flex-direction: column; gap: 12px; max-width: 720px; margin: 0 auto; }
.route-card {
  background: #f7f8f6; border-radius: 14px; padding: 18px 20px;
  display: flex; align-items: center; justify-content: space-between;
  cursor: pointer; box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  transition: transform 0.18s;
}
.route-card:hover { transform: translateY(-2px); }
.title { font-size: 16px; font-weight: 700; }
.meta { font-size: 13px; color: #61605c; margin-top: 4px; }
.time { font-size: 12px; color: #a3a29f; margin-top: 2px; }
.ops { display: flex; align-items: center; gap: 10px; }
</style>
