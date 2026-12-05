<template>
  <div>
    <div class="toolbar">
      <div class="left">
        <h3 style="margin:0"><el-icon style="margin-right:6px"><EditPen /></el-icon>帖子管理</h3>
        <el-tag size="small" effect="plain" type="warning">待审核 {{ pendingTotal }} 条</el-tag>
      </div>
      <el-button @click="load"><el-icon><Refresh /></el-icon> 刷新</el-button>
    </div>

    <el-card shadow="never" style="border-radius: 14px">
      <!-- 审核分区标签 -->
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane name="pending">
          <template #label>
            <el-badge :value="pendingTotal > 0 ? pendingTotal : ''" :offset="[6, -2]">待审核区</el-badge>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已审核区" name="reviewed" />
      </el-tabs>

      <el-table :data="posts" stripe v-loading="loading" style="width: 100%" :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="65" align="center" />
        <el-table-column prop="authorNickname" label="作者" width="110">
          <template #default="{ row }">
            <div style="display:flex; align-items:center; gap:6px">
              <el-avatar :size="26" :src="row.authorAvatar || undefined" style="background:#068fa5; font-size:12px; flex-shrink:0">{{ (row.authorNickname || '?')[0] }}</el-avatar>
              <span>{{ row.authorNickname }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="city" label="城市" width="80" align="center">
          <template #default="{ row }"><el-tag size="small" type="info" effect="plain">{{ row.city || '-' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)" effect="light">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="互动" width="150" align="center">
          <template #default="{ row }">
            <span style="margin-right:10px"><el-icon><Pointer /></el-icon> {{ row.likeCount || 0 }}</span>
            <span style="margin-right:10px"><el-icon><Star /></el-icon> {{ row.collectCount || 0 }}</span>
            <span><el-icon><Opportunity /></el-icon> {{ row.usefulCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" width="150" align="center">
          <template #default="{ row }">{{ row.createdAt || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-tooltip content="查看帖子详情" placement="top">
              <el-button type="primary" size="small" link @click="openDetail(row)">查看</el-button>
            </el-tooltip>
            <el-popconfirm title="确定删除此帖子？删除后不可恢复" @confirm="del(row.id)">
              <template #reference>
                <el-tooltip content="删除帖子" placement="top">
                  <el-button type="danger" size="small" link>删除</el-button>
                </el-tooltip>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!posts.length && !loading" :description="activeTab === 'pending' ? '暂无待审核的帖子' : '暂无已审核的帖子'" />
    </el-card>

    <div class="pager">
      <el-button :disabled="page <= 1" @click="prev">上一页</el-button>
      <span class="muted">第 {{ page }} 页</span>
      <el-button :disabled="posts.length < pageSize" @click="next">下一页</el-button>
    </div>

    <!-- 帖子详情 -->
    <el-dialog v-model="detailVisible" title="帖子详情" width="640px" destroy-on-close>
      <el-descriptions :column="2" border v-if="current">
        <el-descriptions-item label="ID" :span="1">{{ current.id }}</el-descriptions-item>
        <el-descriptions-item label="作者" :span="1">{{ current.authorNickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ current.title || '(无标题)' }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="1">
          <el-tag size="small" :type="statusTagType(current.status)" effect="light">{{ statusText(current.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="城市" :span="1">{{ current.city || '-' }}</el-descriptions-item>
        <el-descriptions-item label="城市编码">{{ current.cityCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="位置标签">{{ current.locationTag || '-' }}</el-descriptions-item>
        <el-descriptions-item label="本地人认证">{{ current.isLocalAuth ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ current.createdAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="点赞 / 收藏 / 有用" :span="2">
          {{ current.likeCount || 0 }} / {{ current.collectCount || 0 }} / {{ current.usefulCount || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div class="post-content">{{ current.content || '-' }}</div>
        </el-descriptions-item>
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
        <!-- 仅待审核区的「查看」展示审核操作 -->
        <template v-if="activeTab === 'pending' && current && current.status === 1">
          <el-popconfirm title="确定通过审核并发布到社区？" @confirm="approve(current.id); detailVisible = false">
            <template #reference><el-button type="success">审核通过</el-button></template>
          </el-popconfirm>
          <el-popconfirm title="确定驳回？驳回后帖子不会展示在社区" @confirm="reject(current.id); detailVisible = false">
            <template #reference><el-button type="warning">驳回</el-button></template>
          </el-popconfirm>
        </template>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const activeTab = ref('pending')   // pending=待审核区 / reviewed=已审核区
const posts = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 10
const pendingTotal = ref(0)
const detailVisible = ref(false)
const current = ref(null)

const imgList = ref([])
function parseImages(images) {
  if (!images) return []
  try {
    const arr = JSON.parse(images)
    return Array.isArray(arr) ? arr.filter(Boolean) : []
  } catch (e) {
    return String(images).split(/[,\n]/).map(s => s.trim()).filter(Boolean)
  }
}

function statusText(s) {
  return s === 1 ? '待审核' : s === 2 ? '已驳回' : '已通过'
}
function statusTagType(s) {
  return s === 1 ? 'warning' : s === 2 ? 'danger' : 'success'
}

function load() {
  loading.value = true
  // 并行加载当前分区列表 + 待审核计数（角标）
  const requests = [
    api.adminPostList(activeTab.value, page.value, pageSize),
    api.adminPostList('pending', 1, 1)
  ]
  Promise.all(requests)
    .then(([listRes, pendingRes]) => {
      posts.value = listRes.data?.list || []
      pendingTotal.value = pendingRes.data?.total || 0
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

function onTabChange() { page.value = 1; load() }

function openDetail(row) {
  current.value = row
  imgList.value = parseImages(row.images)
  detailVisible.value = true
}

function prev() { if (page.value > 1) { page.value -= 1; load() } }
function next() { page.value += 1; load() }

function approve(id) {
  api.approvePost(id)
    .then(() => { ElMessage.success('审核通过，帖子已发布到社区'); load() })
    .catch(e => ElMessage.error(e.message))
}

function reject(id) {
  api.rejectPost(id)
    .then(() => { ElMessage.success('已驳回，帖子不会展示在社区'); load() })
    .catch(e => ElMessage.error(e.message))
}

function del(id) {
  api.deletePost(id).then(() => { ElMessage.success('已删除'); load() }).catch(e => ElMessage.error(e.message))
}

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.left { display: flex; align-items: center; gap: 12px; }
.pager { display: flex; align-items: center; justify-content: center; gap: 16px; margin-top: 16px; }
.post-content { white-space: pre-wrap; line-height: 1.7; color: #303133; }
.img-grid { display: flex; flex-wrap: wrap; gap: 8px; }
.img-thumb { width: 72px; height: 72px; border-radius: 8px; }
</style>
