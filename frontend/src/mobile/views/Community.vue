<template>
  <div class="community">
    <van-nav-bar title="旅游社区">
      <template #right>
        <van-icon name="notes-o" size="20" style="margin-right: 16px" @click="openDrafts" />
        <van-icon name="edit" size="20" @click="router.push('/post/new')" />
      </template>
    </van-nav-bar>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="onLoad">
        <div v-for="p in posts" :key="p.id" class="post-card" @click="router.push(`/post/${p.id}`)">
          <div class="pc-head">
            <span class="pc-avatar">{{ (p.authorNickname || '?')[0] }}</span>
            <div class="pc-author">
              <div class="pc-name">{{ p.authorNickname }}</div>
              <div class="pc-time">{{ p.createdAt }}</div>
            </div>
            <van-tag v-if="p.city" plain type="primary">{{ p.city }}</van-tag>
          </div>
          <div v-if="p.title" class="pc-title">{{ p.title }}</div>
          <div class="pc-content">{{ p.content }}</div>
          <div v-if="imgs(p).length" class="pc-imgs">
            <img v-for="(im, i) in imgs(p).slice(0, 3)" :key="i" :src="im" class="pc-img" alt="" />
          </div>
          <div class="pc-foot">
            <span><van-icon name="good-job-o" /> {{ p.likeCount || 0 }}</span>
            <span><van-icon name="star-o" /> {{ p.collectCount || 0 }}</span>
            <span><van-icon name="like-o" /> {{ p.usefulCount || 0 }}</span>
          </div>
        </div>

        <van-empty v-if="finished && !posts.length" description="还没有帖子，来发布第一篇吧" />
      </van-list>
    </van-pull-refresh>

    <!-- 草稿箱 -->
    <van-popup v-model:show="draftVisible" position="bottom" round :style="{ maxHeight: '60%' }">
      <div class="draft-box">
        <div class="draft-head">草稿箱（{{ drafts.length }}）</div>
        <div v-if="drafts.length" class="draft-list">
          <div v-for="d in drafts" :key="d.id" class="draft-item">
            <div class="draft-info" @click="editDraft(d)">
              <div class="draft-title">{{ d.title || '（无标题）' }}</div>
              <div class="draft-meta">{{ d.updatedAt || d.createdAt }}</div>
            </div>
            <van-button size="small" type="danger" plain @click="removeDraft(d)">删除</van-button>
          </div>
        </div>
        <van-empty v-else description="暂无草稿" />
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import api, { isLoggedIn } from '../../api/index.js'
import { splitImages, resolveImageUrl } from '../../utils/format.js'

const router = useRouter()
const posts = ref([])
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)

const drafts = ref([])
const draftVisible = ref(false)

const imgs = (p) => splitImages(p.images).map(resolveImageUrl)

function loadPosts() {
  api.getPosts(page.value, pageSize)
    .then((res) => {
      const list = res.data || []
      if (refreshing.value) posts.value = []
      posts.value = posts.value.concat(list)
      if (list.length < pageSize) finished.value = true
      else page.value += 1
    })
    .catch((e) => showToast(e.message))
    .finally(() => {
      loading.value = false
      refreshing.value = false
    })
}

function onLoad() {
  if (refreshing.value) return
  loadPosts()
}

function onRefresh() {
  page.value = 1
  finished.value = false
  posts.value = []
  loadPosts()
}

// 草稿箱
function openDrafts() {
  if (!isLoggedIn()) {
    showToast('请先登录')
    router.push({ path: '/login', query: { redirect: '/community' } })
    return
  }
  draftVisible.value = true
  loadDrafts()
}

function loadDrafts() {
  api.getDrafts()
    .then((res) => { drafts.value = res.data || [] })
    .catch((e) => showToast(e.message))
}

function editDraft(d) {
  draftVisible.value = false
  router.push({ path: '/post/new', query: { id: d.id } })
}

function removeDraft(d) {
  showConfirmDialog({ title: '提示', message: '确定删除这篇草稿？' })
    .then(() => api.deleteDraft(d.id))
    .then(() => { showToast('已删除'); loadDrafts() })
    .catch(() => {})
}

onMounted(() => {
  loadPosts()
  if (isLoggedIn()) loadDrafts()
})
</script>

<style scoped>
.community { min-height: 100vh; }
.post-card {
  background: #fff; border-radius: 12px; padding: 14px; margin: 8px 12px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.04);
}
.pc-head { display: flex; align-items: center; gap: 10px; }
.pc-avatar {
  width: 36px; height: 36px; border-radius: 50%; background: #068fa5; color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 600; flex-shrink: 0;
}
.pc-author { flex: 1; min-width: 0; }
.pc-name { font-size: 14px; font-weight: 600; }
.pc-time { font-size: 12px; color: #999; }
.pc-title { font-size: 16px; font-weight: 700; margin-top: 10px; }
.pc-content {
  font-size: 14px; color: #555; line-height: 1.6; margin-top: 6px;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.pc-imgs { display: flex; gap: 6px; margin-top: 10px; }
.pc-img { width: 96px; height: 72px; object-fit: cover; border-radius: 6px; }
.pc-foot { display: flex; gap: 16px; margin-top: 10px; font-size: 13px; color: #888; }
.pc-foot span { display: inline-flex; align-items: center; gap: 3px; }

.draft-box { padding: 16px; }
.draft-head { font-size: 16px; font-weight: 700; text-align: center; margin-bottom: 12px; }
.draft-list { display: flex; flex-direction: column; gap: 10px; }
.draft-item {
  display: flex; align-items: center; justify-content: space-between; gap: 10px;
  padding: 12px; background: #f7f8f6; border-radius: 10px;
}
.draft-info { flex: 1; min-width: 0; }
.draft-title { font-size: 14px; font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.draft-meta { font-size: 12px; color: #999; margin-top: 3px; }
</style>
