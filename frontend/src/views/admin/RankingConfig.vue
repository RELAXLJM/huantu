<template>
  <div>
    <div class="toolbar">
      <h3 style="margin:0"><el-icon style="margin-right:6px"><Trophy /></el-icon>榜单配置</h3>
      <div style="display:flex; gap:10px; align-items:center">
        <el-input v-model="city" placeholder="城市名" style="width: 180px" clearable @keyup.enter="load">
          <template #prefix><el-icon><Location /></el-icon></template>
        </el-input>
        <el-button type="primary" :loading="loading" @click="load">查看榜单</el-button>
      </div>
    </div>

    <el-card v-if="rankings.length" shadow="never" style="border-radius: 14px; margin-bottom: 20px">
      <template #header>
        <div style="display:flex; align-items:center; gap:8px">
          <el-icon color="#e6a23c" size="20"><Trophy /></el-icon>
          <span style="font-weight:600">{{ city || '全部' }} 热门榜单 TOP{{ rankings.length }}</span>
        </div>
      </template>
      <el-table :data="rankings" stripe style="width: 100%" :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: 600 }">
        <el-table-column label="排名" width="80" align="center">
          <template #default="{ $index }">
            <el-icon v-if="$index === 0" size="22" color="#e6a23c"><Medal /></el-icon>
            <el-icon v-else-if="$index === 1" size="22" color="#c0c4cc"><Medal /></el-icon>
            <el-icon v-else-if="$index === 2" size="22" color="#b88230"><Medal /></el-icon>
            <span v-else style="color:#909399; font-weight:600">{{ $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="景点名称" min-width="180" />
        <el-table-column prop="poiType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.poiType === 'scenic'" type="success" size="small">景点</el-tag>
            <el-tag v-else-if="row.poiType === 'food'" type="warning" size="small">美食</el-tag>
            <el-tag v-else-if="row.poiType === 'hotel'" type="info" size="small">住宿</el-tag>
            <el-tag v-else-if="row.poiType === 'shopping'" type="danger" size="small">购物</el-tag>
            <el-tag v-else size="small">{{ row.poiType || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="评分" width="140" align="center">
          <template #default="{ row }">
            <el-rate :model-value="row.rating || 0" disabled show-score text-color="#e6a23c" />
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-empty v-else description="输入城市名查看该城市的 TOP 榜单" />

    <!-- 景点详情 -->
    <el-dialog v-model="detailVisible" title="景点详情" width="640px" destroy-on-close>
      <el-descriptions :column="2" border v-if="current">
        <el-descriptions-item label="ID" :span="1">{{ current.id }}</el-descriptions-item>
        <el-descriptions-item label="类型" :span="1">{{ typeLabel(current.poiType) }}</el-descriptions-item>
        <el-descriptions-item label="名称" :span="2">{{ current.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="城市">{{ current.city || '-' }}</el-descriptions-item>
        <el-descriptions-item label="城市编码">{{ current.cityCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ current.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="经度">{{ current.longitude ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="纬度">{{ current.latitude ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="评分">{{ current.rating ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="标签" :span="1">{{ current.tag || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开放时间" :span="2">{{ current.openTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="票价信息" :span="2">{{ current.priceInfo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="图片" :span="2">
          <div v-if="imgList.length" class="img-grid">
            <el-image
              v-for="(u, i) in imgList" :key="i"
              :src="u" :preview-src-list="imgList"
              fit="cover" class="img-thumb" :initial-index="i"
            />
          </div>
          <span v-else style="color:#c0c4cc">无</span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const city = ref('广州')
const rankings = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const current = ref(null)

const TYPE_LABELS = { scenic: '景点', food: '美食', hotel: '住宿', shopping: '购物' }
const typeLabel = (t) => TYPE_LABELS[t] || t || '-'

const imgList = computed(() => {
  if (!current.value?.images) return []
  try {
    const arr = JSON.parse(current.value.images)
    return Array.isArray(arr) ? arr.filter(Boolean) : []
  } catch (e) {
    return String(current.value.images).split(/[,\n]/).map(s => s.trim()).filter(Boolean)
  }
})

function load() {
  if (!city.value) return ElMessage.warning('请输入城市名')
  loading.value = true
  api.rankings(city.value, null, 20)
    .then(res => { rankings.value = res.data || [] })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

function openDetail(row) { current.value = row; detailVisible.value = true }

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.img-grid { display: flex; flex-wrap: wrap; gap: 8px; }
.img-thumb { width: 72px; height: 72px; border-radius: 8px; }
</style>
