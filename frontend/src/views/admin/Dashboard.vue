<template>
  <div>
    <div class="welcome"><el-icon style="margin-right:8px"><Promotion /></el-icon>欢迎回来，寰途后台数据概览</div>

    <el-row :gutter="20">
      <el-col :xs="12" :sm="12" :md="6">
        <div class="stat-card clickable" @click="go('/admin/users')" title="点击查看全部用户">
          <div class="icon" style="background: linear-gradient(135deg, #068fa5, #38a5b6)"><el-icon size="24" color="#fff"><User /></el-icon></div>
          <div class="info"><div class="value">{{ stats.userCount }}</div><div class="label">注册用户</div></div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <div class="stat-card clickable" @click="go('/admin/routes')" title="点击查看全部路线">
          <div class="icon" style="background: linear-gradient(135deg, #3b82f6, #60a5fa)"><el-icon size="24" color="#fff"><MapLocation /></el-icon></div>
          <div class="info"><div class="value">{{ stats.routeCount }}</div><div class="label">生成路线</div></div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <div class="stat-card clickable" @click="go('/admin/posts')" title="点击查看全部帖子">
          <div class="icon" style="background: linear-gradient(135deg, #e6a23c, #f3d19e)"><el-icon size="24" color="#fff"><ChatDotSquare /></el-icon></div>
          <div class="info"><div class="value">{{ stats.postCount }}</div><div class="label">社区帖子</div></div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <div class="stat-card clickable" @click="go('/admin/scenics')" title="点击查看全部景点">
          <div class="icon" style="background: linear-gradient(135deg, #f56c6c, #fab6b6)"><el-icon size="24" color="#fff"><Location /></el-icon></div>
          <div class="info"><div class="value">{{ stats.scenicCount }}</div><div class="label">景点数据</div></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <div class="two-col chart-row">
      <el-card shadow="never" class="box">
        <template #header><div class="box-title"><el-icon color="#068fa5"><Histogram /></el-icon> 景点城市分布</div></template>
        <div v-if="cityList.length" class="h-bars">
          <div class="h-row" v-for="c in cityList" :key="c.name">
            <span class="h-label">{{ c.name }}</span>
            <div class="h-track">
              <div class="h-fill" :style="{ width: (c.value / maxCity * 100) + '%', background: cityColor(c.name) }"></div>
            </div>
            <span class="h-val">{{ c.value }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无数据" :image-size="60" />
      </el-card>

      <el-card shadow="never" class="box">
        <template #header><div class="box-title"><el-icon color="#3b82f6"><PieChart /></el-icon> 景点类型占比</div></template>
        <div v-if="typeList.length" class="donut-wrap">
          <div class="donut">
            <svg viewBox="0 0 140 140" width="160" height="160">
              <circle cx="70" cy="70" r="54" fill="none" stroke="#eef0ec" stroke-width="20" />
              <circle
                v-for="(seg, i) in donutSegments"
                :key="i"
                cx="70" cy="70" r="54" fill="none"
                :stroke="seg.color" stroke-width="20"
                :stroke-dasharray="seg.dasharray"
                :stroke-dashoffset="seg.dashoffset"
                transform="rotate(-90 70 70)"
              />
              <text x="70" y="66" text-anchor="middle" class="donut-total">{{ typeTotal }}</text>
              <text x="70" y="84" text-anchor="middle" class="donut-sub">景点总数</text>
            </svg>
          </div>
          <div class="legend">
            <div class="legend-item" v-for="(t, i) in typeList" :key="i">
              <span class="dot" :style="{ background: typeColor(t.name) }"></span>
              <span class="lg-name">{{ typeLabel(t.name) }}</span>
              <span class="lg-val">{{ t.value }} ({{ pct(t.value) }}%)</span>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无数据" :image-size="60" />
      </el-card>
    </div>

    <el-card shadow="never" class="box growth-card">
      <template #header><div class="box-title"><el-icon color="#e6a23c"><TrendCharts /></el-icon> 内容增长趋势（近 6 个月）</div></template>
      <div v-if="growth.months && growth.months.length" class="growth">
        <div class="growth-chart">
          <div class="g-col" v-for="(m, i) in growth.months" :key="i">
            <div class="g-bars">
              <div class="g-bar g-user" :style="{ height: barH(growth.user[i]) }" :title="'用户 ' + growth.user[i]"></div>
              <div class="g-bar g-route" :style="{ height: barH(growth.route[i]) }" :title="'路线 ' + growth.route[i]"></div>
              <div class="g-bar g-post" :style="{ height: barH(growth.post[i]) }" :title="'帖子 ' + growth.post[i]"></div>
            </div>
            <span class="g-month">{{ m }}</span>
          </div>
        </div>
        <div class="g-legend">
          <span class="legend-item"><span class="dot" style="background:#3b82f6"></span>用户</span>
          <span class="legend-item"><span class="dot" style="background:#068fa5"></span>路线</span>
          <span class="legend-item"><span class="dot" style="background:#e6a23c"></span>帖子</span>
        </div>
      </div>
      <el-empty v-else description="暂无数据" :image-size="60" />
    </el-card>

    <div class="two-col">
      <el-card shadow="never" class="box">
        <template #header><div class="box-title"><el-icon color="#068fa5"><Download /></el-icon> 从腾讯地图同步景点</div></template>
        <div style="display: flex; gap: 12px; align-items: center">
          <el-input v-model="syncCity" placeholder="输入城市名，如：北京" size="large" style="flex: 1" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" :loading="syncing" @click="syncData">开始同步</el-button>
        </div>
        <div v-if="syncMsg" class="ok-msg"><el-icon><CircleCheck /></el-icon> {{ syncMsg }}</div>
      </el-card>

      <el-card shadow="never" class="box">
        <template #header><div class="box-title"><el-icon color="#3b82f6"><InfoFilled /></el-icon> 系统信息</div></template>
        <el-descriptions :column="1" size="small" border>
          <el-descriptions-item label="后端框架">Spring Boot</el-descriptions-item>
          <el-descriptions-item label="数据库">MySQL 8.0</el-descriptions-item>
          <el-descriptions-item label="缓存">Redis</el-descriptions-item>
          <el-descriptions-item label="地图服务">腾讯地图 API</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const router = useRouter()
function go(path) { router.push(path) }

const stats = reactive({
  userCount: 0, routeCount: 0, postCount: 0, scenicCount: 0,
  scenicByCity: [], scenicByType: [],
  growth: { months: [], user: [], route: [], post: [] }
})
const syncCity = ref('')
const syncMsg = ref('')
const syncing = ref(false)

const TYPE_COLORS = {
  scenic: '#3b82f6',
  food: '#e6a23c',
  shopping: '#f56c6c',
  hotel: '#67c23a'
}
const TYPE_LABELS = {
  scenic: '景点',
  food: '美食',
  shopping: '购物',
  hotel: '酒店'
}
const CITY_COLORS = ['#068fa5', '#3b82f6', '#38a5b6', '#60a5fa', '#0e7490', '#67c23a', '#e6a23c']

const cityList = computed(() => stats.scenicByCity || [])
const typeList = computed(() => stats.scenicByType || [])
const growth = computed(() => stats.growth || { months: [], user: [], route: [], post: [] })
const maxCity = computed(() => Math.max(1, ...cityList.value.map(c => c.value)))
const typeTotal = computed(() => typeList.value.reduce((s, t) => s + (t.value || 0), 0))
const maxGrowth = computed(() => {
  const g = growth.value
  const all = [...(g.user || []), ...(g.route || []), ...(g.post || [])]
  return Math.max(1, ...all)
})

const donutSegments = computed(() => {
  const total = typeTotal.value || 1
  const C = 2 * Math.PI * 54
  let acc = 0
  return typeList.value.map(t => {
    const frac = (t.value || 0) / total
    const seg = {
      color: typeColor(t.name),
      dasharray: (frac * C) + ' ' + C,
      dashoffset: -acc * C
    }
    acc += frac
    return seg
  })
})

function typeColor(name) { return TYPE_COLORS[name] || '#909399' }
function typeLabel(name) { return TYPE_LABELS[name] || name || '其他' }
function cityColor(name) {
  const idx = cityList.value.findIndex(c => c.name === name)
  return CITY_COLORS[idx % CITY_COLORS.length]
}
function pct(v) { return typeTotal.value ? Math.round((v / typeTotal.value) * 100) : 0 }
function barH(v) { return Math.max(4, Math.round((v / maxGrowth.value) * 100)) + '%' }

function load() {
  api.getDashboard().then(res => {
    Object.assign(stats, res.data || {})
  }).catch(e => ElMessage.error(e.message))
}

function syncData() {
  if (!syncCity.value) return ElMessage.warning('请输入城市名')
  syncing.value = true
  syncMsg.value = ''
  api.syncScenic(syncCity.value)
    .then(res => {
      syncMsg.value = res.message
      load()
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { syncing.value = false })
}

onMounted(load)
</script>

<style scoped>
.welcome { background: linear-gradient(135deg, #068fa5, #057485); color: #fff; border-radius: 14px; padding: 24px 28px; font-size: 20px; font-weight: 700; margin-bottom: 20px; }
.stat-card { background: #f7f8f6; border-radius: 14px; padding: 20px; display: flex; align-items: center; gap: 16px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); }
.stat-card.clickable { cursor: pointer; transition: transform .2s ease, box-shadow .2s ease; }
.stat-card.clickable:hover { transform: translateY(-3px); box-shadow: 0 6px 18px rgba(0,0,0,0.10); }
.icon { width: 52px; height: 52px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.value { font-size: 28px; font-weight: 800; color: #212012; line-height: 1.2; }
.label { font-size: 13px; color: #a3a29f; margin-top: 2px; }
.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 24px; }
.chart-row { align-items: start; }
.box { border-radius: 14px; }
.box-title { display: flex; align-items: center; gap: 8px; font-weight: 600; }
.ok-msg { margin-top: 12px; padding: 10px 14px; background: #f0f9eb; border-radius: 8px; color: #67c23a; font-size: 13px; }

/* 横向条形图 */
.h-bars { display: flex; flex-direction: column; gap: 12px; padding: 4px 0; }
.h-row { display: flex; align-items: center; gap: 10px; }
.h-label { width: 48px; text-align: right; font-size: 13px; color: #55544f; flex-shrink: 0; }
.h-track { flex: 1; height: 16px; background: #eef0ec; border-radius: 8px; overflow: hidden; }
.h-fill { height: 100%; border-radius: 8px; transition: width .5s ease; min-width: 4px; }
.h-val { width: 32px; font-size: 13px; font-weight: 600; color: #212012; }

/* 环形图 */
.donut-wrap { display: flex; align-items: center; gap: 24px; flex-wrap: wrap; }
.donut { flex-shrink: 0; }
.donut-total { font-size: 22px; font-weight: 800; fill: #212012; }
.donut-sub { font-size: 11px; fill: #a3a29f; }
.legend { display: flex; flex-direction: column; gap: 10px; min-width: 140px; }
.legend-item { display: flex; align-items: center; gap: 8px; font-size: 13px; color: #55544f; }
.dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.lg-name { flex: 1; }
.lg-val { font-weight: 600; color: #212012; }

/* 增长趋势分组柱状图 */
.growth-card { margin-top: 24px; }
.growth { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; flex-wrap: wrap; }
.growth-chart { flex: 1; display: flex; justify-content: space-around; align-items: flex-end; gap: 12px; min-width: 320px; }
.g-col { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.g-bars { display: flex; align-items: flex-end; gap: 6px; height: 160px; }
.g-bar { width: 18px; border-radius: 4px 4px 0 0; transition: height .5s ease; }
.g-user { background: #3b82f6; }
.g-route { background: #068fa5; }
.g-post { background: #e6a23c; }
.g-month { font-size: 12px; color: #a3a29f; }
.g-legend { display: flex; gap: 16px; padding-bottom: 4px; }

@media (max-width: 900px) {
  .two-col { grid-template-columns: 1fr; }
  .growth { flex-direction: column; }
}
</style>
