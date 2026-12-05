<template>
  <div>
    <div class="toolbar">
      <div class="left">
        <h3 style="margin:0"><el-icon style="margin-right:6px"><Guide /></el-icon>路线管理</h3>
        <el-tag size="small" effect="plain">共 {{ total }} 条路线</el-tag>
      </div>
      <div class="right">
        <el-input v-model="keyword" placeholder="搜索标题或目的地" style="width: 220px" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="search">搜索</el-button>
        <el-button @click="load"><el-icon><Refresh /></el-icon> 刷新</el-button>
      </div>
    </div>

    <el-card shadow="never" style="border-radius: 14px">
      <el-table :data="routes" stripe v-loading="loading" style="width: 100%" :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="65" align="center" />
        <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
        <el-table-column prop="destination" label="目的地" width="100" align="center" />
        <el-table-column prop="days" label="天数" width="70" align="center" />
        <el-table-column label="总时长" width="90" align="center">
          <template #default="{ row }">{{ row.totalDuration ? (row.totalDuration >= 60 ? Math.floor(row.totalDuration / 60) + '时' + (row.totalDuration % 60 ? (row.totalDuration % 60) + '分' : '') : row.totalDuration + '分') : '-' }}</template>
        </el-table-column>
        <el-table-column prop="userName" label="所属用户" width="110" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="150" align="center" />
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!routes.length && !loading" description="暂无路线数据" />
      <div class="pager" v-if="total > 0">
        <el-pagination
          layout="total, prev, pager, next, sizes"
          :total="total"
          :current-page="page"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="onPage"
          @size-change="onSize"
        />
      </div>
    </el-card>

    <!-- 路线详情（逐日行程） -->
    <el-dialog v-model="detailVisible" :title="detail ? detail.title : '路线详情'" width="680px" destroy-on-close>
      <div v-if="detail" v-loading="detailLoading">
        <el-descriptions :column="3" border size="small" style="margin-bottom: 14px">
          <el-descriptions-item label="目的地">{{ detail.destination || '-' }}</el-descriptions-item>
          <el-descriptions-item label="天数">{{ detail.days || '-' }}</el-descriptions-item>
          <el-descriptions-item label="总时长">{{ detail.totalDuration || 0 }} 分钟</el-descriptions-item>
          <el-descriptions-item label="出行类型">{{ detail.companionType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预算">{{ detail.budgetMin || 0 }} - {{ detail.budgetMax || 0 }}</el-descriptions-item>
          <el-descriptions-item label="偏好">{{ detail.preference || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div v-for="dp in (detail.dayPlans || [])" :key="dp.dayNumber" class="day-block">
          <div class="day-title">第 {{ dp.dayNumber }} 天</div>
          <el-table :data="dp.scenics" size="small" :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: 600 }">
            <el-table-column type="index" label="#" width="50" align="center" />
            <el-table-column prop="name" label="景点/商家" min-width="160" show-overflow-tooltip />
            <el-table-column prop="poiType" label="类型" width="80" align="center">
              <template #default="{ row }">{{ typeLabel(row.poiType) }}</template>
            </el-table-column>
            <el-table-column prop="stayDuration" label="停留" width="80" align="center">
              <template #default="{ row }">{{ row.stayDuration ? row.stayDuration + '分钟' : '-' }}</template>
            </el-table-column>
            <el-table-column prop="transportTip" label="交通" min-width="120" show-overflow-tooltip>
              <template #default="{ row }">{{ row.transportTip || '-' }}</template>
            </el-table-column>
          </el-table>
        </div>
        <el-empty v-if="!(detail.dayPlans && detail.dayPlans.length)" description="暂无行程数据" :image-size="60" />
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const routes = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const detailVisible = ref(false)
const detail = ref(null)
const detailLoading = ref(false)

const TYPE_LABELS = { scenic: '景点', food: '美食', hotel: '住宿', shopping: '购物' }
const typeLabel = (t) => TYPE_LABELS[t] || t || '-'
function statusLabel(s) { return { 0: '草稿', 1: '已保存', 2: '已结束' }[s] || '草稿' }
function statusTag(s) { return { 0: 'info', 1: 'success', 2: 'warning' }[s] || 'info' }

function load() {
  loading.value = true
  api.adminRouteList(page.value, pageSize.value, keyword.value || null)
    .then(res => {
      routes.value = (res.data && res.data.list) || []
      total.value = (res.data && res.data.total) || 0
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

function openDetail(row) {
  detailVisible.value = true
  detail.value = null
  detailLoading.value = true
  api.getRoute(row.id)
    .then(res => { detail.value = res.data })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { detailLoading.value = false })
}

function search() { page.value = 1; load() }
function onPage(p) { page.value = p; load() }
function onSize(s) { pageSize.value = s; page.value = 1; load() }

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; gap: 12px; flex-wrap: wrap; }
.left { display: flex; align-items: center; gap: 12px; }
.right { display: flex; gap: 10px; align-items: center; }
.pager { display: flex; justify-content: flex-end; margin-top: 16px; }
.day-block { margin-bottom: 14px; }
.day-title { font-weight: 600; color: #068fa5; margin-bottom: 8px; }
</style>
