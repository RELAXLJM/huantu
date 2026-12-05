<template>
  <div class="page">
    <div class="community-head">
      <h2 class="section-title" style="margin:0"><el-icon><User /></el-icon> 旅游社区</h2>
      <div class="head-btns">
        <el-button @click="openDrafts">
          <el-icon><Document /></el-icon> 草稿箱
          <el-badge v-if="draftCount > 0" :value="draftCount" :max="99" class="draft-badge" />
        </el-button>
        <el-button type="primary" round @click="$router.push('/post/new')"><el-icon><EditPen /></el-icon> 发布游记</el-button>
      </div>
    </div>

    <div v-if="posts.length" class="feed">
      <PostCard v-for="p in posts" :key="p.id" :post="p" />
    </div>
    <el-empty v-else-if="!loading" description="还没有帖子，来发布第一篇吧" />

    <div v-if="posts.length" style="text-align: center; margin-top: 24px">
      <el-button v-if="!noMore" :loading="loading" @click="loadMore">加载更多</el-button>
      <span v-else class="muted">已经到底啦</span>
    </div>

    <!-- 草稿箱 -->
    <el-dialog v-model="draftVisible" title="我的草稿" width="480px" align-center>
      <div v-if="drafts.length" class="draft-list">
        <div v-for="d in drafts" :key="d.id" class="draft-item">
          <div class="draft-info">
            <div class="draft-title">{{ d.title || '（无标题）' }}</div>
            <div class="draft-meta">{{ d.updatedAt || d.createdAt }}</div>
          </div>
          <div class="draft-ops">
            <el-button size="small" text type="primary" @click="editDraft(d)">继续编辑</el-button>
            <el-button size="small" text type="danger" @click="removeDraft(d)">删除</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无草稿" :image-size="60" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api, { isLoggedIn } from '../../api/index.js'
import PostCard from '../../components/PostCard.vue'

const route = useRoute()
const router = useRouter()
const posts = ref([])
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const noMore = ref(false)

const drafts = ref([])
const draftCount = ref(0)
const draftVisible = ref(false)

function loadMore() {
  loading.value = true
  api.getPosts(page.value, pageSize)
    .then(res => {
      const list = res.data || []
      posts.value = posts.value.concat(list)
      if (list.length < pageSize) noMore.value = true
      else page.value += 1
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

// ==================== 草稿箱 ====================
function openDrafts() {
  if (!isLoggedIn()) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  draftVisible.value = true
  loadDrafts()
}

function loadDrafts() {
  api.getDrafts()
    .then(res => {
      drafts.value = res.data || []
      draftCount.value = drafts.value.length
    })
    .catch(e => ElMessage.error(e.message))
}

function editDraft(d) {
  draftVisible.value = false
  router.push({ path: '/post/new', query: { id: d.id } })
}

function removeDraft(d) {
  ElMessageBox.confirm('确定删除这篇草稿？删除后不可恢复。', '提示', { type: 'warning' })
    .then(() => api.deleteDraft(d.id))
    .then(() => {
      ElMessage.success('草稿已删除')
      loadDrafts()
    })
    .catch(() => {})
}

onMounted(() => {
  loadMore()
  // 登录状态下预取草稿数量，用于角标显示
  if (isLoggedIn()) loadDrafts()
})
</script>

<style scoped>
.community-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.head-btns { display: flex; align-items: center; gap: 10px; }
.draft-badge { margin-left: 4px; }
.feed { display: flex; flex-direction: column; gap: 14px; max-width: 760px; margin: 0 auto; }

.draft-list { display: flex; flex-direction: column; gap: 10px; }
.draft-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 14px; border-radius: 10px;
  background: #f7f8f6; border: 1px solid #eae9e5;
}
.draft-info { flex: 1; min-width: 0; }
.draft-title { font-size: 14px; font-weight: 600; color: #212012; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.draft-meta { font-size: 12px; color: #a3a29f; margin-top: 3px; }
.draft-ops { flex: none; display: flex; gap: 4px; }
</style>
