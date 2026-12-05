<template>
  <div>
    <div class="toolbar">
      <div class="left">
        <h3 style="margin:0"><el-icon style="margin-right:6px"><Picture /></el-icon>景点管理</h3>
        <el-tag size="small" effect="plain">{{ scenics.length }} 条数据</el-tag>
      </div>
      <div class="right">
        <el-input v-model="keyword" placeholder="搜索景点名称或城市" style="width: 220px" clearable @keyup.enter="load">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="load">搜索</el-button>
        <el-button @click="openAdd">新增景点</el-button>
        <el-button @click="syncVisible = true"><el-icon><Download /></el-icon> 腾讯地图同步</el-button>
      </div>
    </div>

    <el-card shadow="never" style="border-radius: 14px">
      <el-table :data="pagedScenics" stripe v-loading="loading" style="width: 100%" :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="65" align="center" />
        <el-table-column prop="name" label="景点名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="poiType" label="类型" width="85" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.poiType === 'scenic'" type="success" size="small">景点</el-tag>
            <el-tag v-else-if="row.poiType === 'food'" type="warning" size="small">美食</el-tag>
            <el-tag v-else-if="row.poiType === 'hotel'" type="info" size="small">住宿</el-tag>
            <el-tag v-else-if="row.poiType === 'shopping'" type="danger" size="small">购物</el-tag>
            <el-tag v-else size="small">{{ row.poiType || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="city" label="城市" width="80" align="center" />
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="rating" label="评分" width="80" align="center">
          <template #default="{ row }">
            <span v-if="row.rating" style="color:#e6a23c; font-weight:600"><el-icon><StarFilled /></el-icon> {{ row.rating }}</span>
            <span v-else style="color:#c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="富化" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="isEnriched(row)" type="success" size="small" effect="plain">已富化</el-tag>
            <el-tag v-else type="warning" size="small" effect="plain">未富化</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="openDetail(row)">查看</el-button>
            <el-popconfirm title="确定删除此景点？" @confirm="del(row.id)">
              <template #reference><el-button type="danger" size="small" link>删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!scenics.length && !loading" description="暂无景点数据" />
      <div class="pager" v-if="scenics.length > pageSize">
        <el-pagination
          layout="total, prev, pager, next, sizes"
          :total="scenics.length"
          :current-page="page"
          :page-size="pageSize"
          :page-sizes="[20, 50, 100]"
          @current-change="onPage"
          @size-change="onSize"
        />
      </div>
    </el-card>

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
        <el-descriptions-item label="创建时间">{{ fmtDate(current.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="标签" :span="2">{{ current.tag || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开放时间" :span="2">{{ current.openTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="票价信息" :span="2">{{ current.priceInfo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话" :span="2">{{ current.tel || '-' }}</el-descriptions-item>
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

    <!-- 新增景点 -->
    <el-dialog v-model="addVisible" title="新增景点" width="480px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="城市"><el-input v-model="form.city" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.poiType" style="width: 100%">
            <el-option label="景点" value="scenic" /><el-option label="美食" value="food" />
            <el-option label="住宿" value="hotel" /><el-option label="购物" value="shopping" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="经度" required><el-input-number v-model="form.longitude" :precision="6" style="width:100%" /></el-form-item>
        <el-form-item label="纬度" required><el-input-number v-model="form.latitude" :precision="6" style="width:100%" /></el-form-item>
        <el-form-item label="评分"><el-input-number v-model="form.rating" :min="0" :max="5" :precision="1" style="width:100%" /></el-form-item>
        <el-form-item label="标签"><el-input v-model="form.tag" placeholder="逗号分隔" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 同步弹窗 -->
    <el-dialog v-model="syncVisible" title="从腾讯地图同步景点" width="420px" destroy-on-close>
      <el-input v-model="syncCity" placeholder="如：北京、上海、成都" size="large" clearable />
      <template #footer>
        <el-button @click="syncVisible = false">取消</el-button>
        <el-button type="primary" :loading="syncing" @click="sync">开始同步</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const scenics = ref([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(20)
const addVisible = ref(false)
const syncVisible = ref(false)
const syncCity = ref('')
const syncing = ref(false)
const saving = ref(false)
const detailVisible = ref(false)
const current = ref(null)

const TYPE_LABELS = { scenic: '景点', food: '美食', hotel: '住宿', shopping: '购物' }
const typeLabel = (t) => TYPE_LABELS[t] || t || '-'

function isEnriched(row) {
  const hasImg = !!row.images
  const hasRating = !!row.rating && row.rating > 0
  const hasTag = !!row.tag
  return hasImg && hasRating && hasTag
}

const imgList = computed(() => {
  if (!current.value?.images) return []
  try {
    const arr = JSON.parse(current.value.images)
    return Array.isArray(arr) ? arr.filter(Boolean) : []
  } catch (e) {
    // 兼容逗号分隔或非 JSON 字符串
    return String(current.value.images).split(/[,\n]/).map(s => s.trim()).filter(Boolean)
  }
})

const pagedScenics = computed(() => {
  const start = (page.value - 1) * pageSize.value
  return scenics.value.slice(start, start + pageSize.value)
})

function onPage(p) { page.value = p }
function onSize(s) { pageSize.value = s; page.value = 1 }

function fmtDate(v) {
  if (!v) return '-'
  if (typeof v === 'string') return v.replace('T', ' ').slice(0, 19)
  if (Array.isArray(v) && v.length >= 5) return `${v[0]}-${String(v[1]).padStart(2, '0')}-${String(v[2]).padStart(2, '0')} ${String(v[3]).padStart(2, '0')}:${String(v[4]).padStart(2, '0')}`
  return String(v)
}

const form = reactive({
  name: '', city: '', poiType: 'scenic', address: '',
  longitude: undefined, latitude: undefined, rating: 4.0, tag: ''
})

function load() {
  loading.value = true
  page.value = 1
  api.adminScenicList(keyword.value || null)
    .then(res => { scenics.value = res.data || [] })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

function openDetail(row) { current.value = row; detailVisible.value = true }

function openAdd() {
  Object.assign(form, { name: '', city: '', poiType: 'scenic', address: '', longitude: undefined, latitude: undefined, rating: 4.0, tag: '' })
  addVisible.value = true
}

function save() {
  if (!form.name) return ElMessage.warning('请输入景点名称')
  if (form.longitude == null || form.latitude == null) return ElMessage.warning('请输入经纬度')
  saving.value = true
  api.addScenic({ ...form })
    .then(() => { ElMessage.success('已添加'); addVisible.value = false; load() })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { saving.value = false })
}

function del(id) {
  api.deleteScenic(id).then(() => { ElMessage.success('已删除'); load() }).catch(e => ElMessage.error(e.message))
}

function sync() {
  if (!syncCity.value) return ElMessage.warning('请输入城市名')
  syncing.value = true
  api.syncScenic(syncCity.value)
    .then(res => { ElMessage.success(res.message); syncVisible.value = false; load() })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { syncing.value = false })
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; gap: 12px; flex-wrap: wrap; }
.left { display: flex; align-items: center; gap: 12px; }
.right { display: flex; gap: 10px; align-items: center; }
.img-grid { display: flex; flex-wrap: wrap; gap: 8px; }
.img-thumb { width: 72px; height: 72px; border-radius: 8px; }
.pager { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
