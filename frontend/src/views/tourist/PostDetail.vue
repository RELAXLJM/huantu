<template>
  <div class="page">
    <el-button text @click="$router.back()"><el-icon><ArrowLeft /></el-icon> 返回社区</el-button>

    <div v-if="post" class="detail">
      <div class="ht-card">
        <div class="head">
          <el-avatar :size="44" style="background: #068fa5">{{ (post.authorNickname || '?')[0] }}</el-avatar>
          <div class="author-info">
            <div class="aname">{{ post.authorNickname }}</div>
            <div class="time">{{ post.createdAt }}</div>
          </div>
          <el-tag v-if="post.city" size="small" type="info" effect="plain">{{ post.city }}</el-tag>
        </div>

        <h1 v-if="post.title" class="title">{{ post.title }}</h1>
        <div v-if="post.locationTag" class="loc"><el-icon><Location /></el-icon> {{ post.locationTag }}</div>

        <div class="content">{{ post.content }}</div>

        <div v-if="imgs.length" class="gallery">
          <el-image
            v-for="(im, i) in imgs"
            :key="i"
            :src="im"
            :preview-src-list="imgs"
            :initial-index="i"
            fit="cover"
            preview-teleported
            class="gallery-img"
          />
        </div>

        <el-divider />

        <div class="actions">
          <el-button :type="post.liked ? 'primary' : ''" round @click="interact(1)">
            <template #icon><el-icon><Pointer /></el-icon></template>
            点赞 {{ post.likeCount || 0 }}
          </el-button>
          <el-button :type="post.collected ? 'warning' : ''" round @click="interact(2)">
            <template #icon><el-icon><Star /></el-icon></template>
            收藏 {{ post.collectCount || 0 }}
          </el-button>
          <el-button round @click="interact(3)">
            <template #icon><el-icon><Opportunity /></el-icon></template>
            有用 {{ post.usefulCount || 0 }}
          </el-button>
          <el-button v-if="isAuthor" type="danger" round plain @click="removePost">
            <template #icon><el-icon><Delete /></el-icon></template>
            删除
          </el-button>
        </div>
      </div>

      <!-- ==================== 评论区 ==================== -->
      <div class="ht-card comment-box">
        <h3 class="comment-title">评论 {{ commentTotal > 0 ? commentTotal : '' }}</h3>

        <!-- 发表评论 -->
        <div class="comment-input">
          <el-input
            v-model="commentText"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            :placeholder="isLoggedIn ? '友善评论，理性发言…' : '登录后参与评论'"
          />
          <div class="input-bar">
            <el-button type="primary" :loading="sending" @click="submitComment">发表评论</el-button>
          </div>
        </div>

        <!-- 评论列表 -->
        <div v-if="comments.length" class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <el-avatar :size="36" style="background: #068fa5">{{ (c.userNickname || '?')[0] }}</el-avatar>
            <div class="comment-body">
              <div class="c-head">
                <span class="c-name">{{ c.userNickname }}</span>
                <span v-if="c.ipRegion" class="c-region">IP属地：{{ c.ipRegion }}</span>
              </div>
              <div class="c-content">{{ c.content }}</div>
              <div class="c-foot">
                <span class="c-time">{{ c.createdAt }}</span>
                <span class="c-act" :class="{ liked: c.liked }" @click="likeComment(c)">
                  <el-icon><Pointer /></el-icon> {{ c.likeCount || 0 }}
                </span>
                <span class="c-act" @click="openReply(c.id, c.userId, c.userNickname)">
                  <el-icon><ChatLineSquare /></el-icon> 回复
                </span>
                <span v-if="canDeleteComment(c)" class="c-act danger" @click="removeComment(c)">删除</span>
              </div>

              <!-- 回复列表（楼中楼） -->
              <div v-if="c.replies && c.replies.length" class="reply-list">
                <div v-for="r in c.replies" :key="r.id" class="reply-item">
                  <el-avatar :size="28" style="background: #068fa5">{{ (r.userNickname || '?')[0] }}</el-avatar>
                  <div class="comment-body">
                    <div class="c-head">
                      <span class="c-name">{{ r.userNickname }}</span>
                      <span v-if="r.replyToNickname" class="c-reply-to">回复 @{{ r.replyToNickname }}</span>
                      <span v-if="r.ipRegion" class="c-region">IP属地：{{ r.ipRegion }}</span>
                    </div>
                    <div class="c-content">{{ r.content }}</div>
                    <div class="c-foot">
                      <span class="c-time">{{ r.createdAt }}</span>
                      <span class="c-act" :class="{ liked: r.liked }" @click="likeComment(r)">
                        <el-icon><Pointer /></el-icon> {{ r.likeCount || 0 }}
                      </span>
                      <span class="c-act" @click="openReply(c.id, r.userId, r.userNickname)">
                        <el-icon><ChatLineSquare /></el-icon> 回复
                      </span>
                      <span v-if="canDeleteComment(r)" class="c-act danger" @click="removeComment(r)">删除</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 回复输入框 -->
              <div v-if="replyBox.topId === c.id" class="reply-input">
                <el-input
                  v-model="replyText"
                  type="textarea"
                  :rows="2"
                  maxlength="500"
                  :placeholder="`回复 @${replyBox.nickname}：`"
                />
                <div class="input-bar">
                  <el-button size="small" @click="closeReply">取消</el-button>
                  <el-button size="small" type="primary" :loading="sending" @click="submitReply">回复</el-button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="comments.length < commentTotal" class="load-more">
            <el-button :loading="loadingMore" @click="loadMoreComments">加载更多评论</el-button>
          </div>
        </div>
        <el-empty v-else-if="!loadingComments" description="还没有评论，快来抢沙发" :image-size="60" />
      </div>
    </div>
    <el-skeleton v-else :rows="6" animated />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api, { isLoggedIn, getAuth, isAdmin } from '../../api/index.js'
import { splitImages } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()
const post = ref(null)
const imgs = computed(() => post.value ? splitImages(post.value.images) : [])

// 当前用户
const me = computed(() => {
  const u = getAuth().user
  return u ? Number(u.id) : null
})
const isAuthor = computed(() => post.value && me.value != null && Number(post.value.authorId) === me.value)
const isAdminUser = computed(() => isAdmin())

// ==================== 互动 ====================
function interact(type) {
  if (!isLoggedIn()) return goLogin()
  api.interactPost(post.value.id, type)
    .then(res => {
      const d = res.data
      post.value.likeCount = d.likeCount
      post.value.collectCount = d.collectCount
      post.value.usefulCount = d.usefulCount
      if (type === 1) post.value.liked = d.isActive
      if (type === 2) post.value.collected = d.isActive
    })
    .catch(e => ElMessage.error(e.message))
}

// ==================== 删除帖子 ====================
function removePost() {
  ElMessageBox.confirm('确定删除这篇帖子？删除后不可恢复。', '提示', { type: 'warning' })
    .then(() => api.deletePost(post.value.id))
    .then(() => {
      ElMessage.success('帖子已删除')
      router.push('/community')
    })
    .catch(() => {})
}

// ==================== 评论 ====================
const comments = ref([])
const commentTotal = ref(0)
const commentPage = ref(1)
const commentPageSize = 10
const commentText = ref('')
const sending = ref(false)
const loadingComments = ref(false)
const loadingMore = ref(false)

const replyBox = ref({ topId: null, replyToUserId: null, nickname: '' })
const replyText = ref('')

function loadComments(reset = false) {
  if (reset) { commentPage.value = 1; comments.value = [] }
  loadingComments.value = true
  api.getComments(post.value.id, commentPage.value, commentPageSize)
    .then(res => {
      commentTotal.value = res.data.total || 0
      const list = res.data.list || []
      if (reset) comments.value = list
      else comments.value = comments.value.concat(list)
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loadingComments.value = false })
}

function loadMoreComments() {
  commentPage.value += 1
  loadingMore.value = true
  api.getComments(post.value.id, commentPage.value, commentPageSize)
    .then(res => {
      commentTotal.value = res.data.total || 0
      comments.value = comments.value.concat(res.data.list || [])
    })
    .catch(() => { commentPage.value -= 1 })
    .finally(() => { loadingMore.value = false })
}

function submitComment() {
  if (!isLoggedIn()) return goLogin()
  if (!commentText.value.trim()) return ElMessage.warning('请输入评论内容')
  sending.value = true
  api.addComment({ postId: post.value.id, content: commentText.value.trim() })
    .then(() => {
      ElMessage.success('评论成功')
      commentText.value = ''
      loadComments(true)
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { sending.value = false })
}

function openReply(topId, replyToUserId, nickname) {
  if (!isLoggedIn()) return goLogin()
  replyBox.value = { topId, replyToUserId, nickname }
  replyText.value = ''
}

function closeReply() {
  replyBox.value = { topId: null, replyToUserId: null, nickname: '' }
  replyText.value = ''
}

function submitReply() {
  if (!isLoggedIn()) return goLogin()
  if (!replyText.value.trim()) return ElMessage.warning('请输入回复内容')
  sending.value = true
  api.addComment({
    postId: post.value.id,
    content: replyText.value.trim(),
    parentId: replyBox.value.topId,
    replyToUserId: replyBox.value.replyToUserId
  })
    .then(() => {
      ElMessage.success('回复成功')
      closeReply()
      loadComments(true)
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { sending.value = false })
}

function likeComment(c) {
  if (!isLoggedIn()) return goLogin()
  api.likeComment(c.id)
    .then(res => {
      c.liked = res.data.isActive
      c.likeCount = res.data.likeCount
    })
    .catch(e => ElMessage.error(e.message))
}

function canDeleteComment(c) {
  if (me.value == null) return false
  if (Number(c.userId) === me.value) return true
  if (isAuthor.value) return true
  if (isAdminUser.value) return true
  return false
}

function removeComment(c) {
  ElMessageBox.confirm('确定删除这条评论？', '提示', { type: 'warning' })
    .then(() => api.deleteComment(c.id))
    .then(() => {
      ElMessage.success('评论已删除')
      loadComments(true)
    })
    .catch(() => {})
}

// ==================== 登录跳转 ====================
function goLogin() {
  ElMessage.warning('请先登录')
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

onMounted(() => {
  api.getPost(route.params.id)
    .then(res => {
      post.value = res.data
      loadComments(true)
    })
    .catch(e => ElMessage.error(e.message))
})
</script>

<style scoped>
.detail { max-width: 760px; margin: 0 auto; }
.head { display: flex; align-items: center; gap: 12px; }
.author-info { flex: 1; }
.aname { font-size: 15px; font-weight: 600; }
.time { font-size: 12px; color: #a3a29f; }
.title { margin: 16px 0 4px; font-size: 24px; font-weight: 700; }
.loc { color: #61605c; font-size: 13px; margin-bottom: 12px; }
.content { font-size: 15px; line-height: 1.8; color: #212012; white-space: pre-wrap; }

/* 图片画廊 */
.gallery { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; margin-top: 16px; }
.gallery-img { width: 100%; height: 160px; border-radius: 10px; overflow: hidden; cursor: zoom-in; }
.gallery-img :deep(.el-image__inner) { width: 100%; height: 100%; object-fit: cover; }

.actions { display: flex; gap: 12px; flex-wrap: wrap; }

/* 评论区 */
.comment-box { margin-top: 20px; }
.comment-title { margin: 0 0 16px; font-size: 17px; font-weight: 700; }
.comment-input { margin-bottom: 20px; }
.input-bar { display: flex; justify-content: flex-end; margin-top: 10px; }

.comment-list { display: flex; flex-direction: column; gap: 16px; }
.comment-item { display: flex; gap: 10px; }
.comment-body { flex: 1; min-width: 0; }
.c-head { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.c-name { font-size: 13px; font-weight: 600; color: #068fa5; }
.c-region { font-size: 12px; color: #a3a29f; }
.c-reply-to { font-size: 12px; color: #61605c; }
.c-content { font-size: 14px; line-height: 1.7; color: #212012; margin-top: 4px; word-break: break-word; }
.c-foot { display: flex; align-items: center; gap: 16px; margin-top: 8px; }
.c-time { font-size: 12px; color: #a3a29f; }
.c-act {
  display: inline-flex; align-items: center; gap: 3px;
  font-size: 12px; color: #61605c; cursor: pointer; transition: color 0.15s;
}
.c-act:hover { color: #068fa5; }
.c-act.liked { color: #068fa5; }
.c-act.danger:hover { color: #f56c6c; }

.reply-list {
  margin-top: 12px; padding: 10px 12px;
  background: #f4f5f3; border-radius: 8px;
  display: flex; flex-direction: column; gap: 12px;
}
.reply-item { display: flex; gap: 8px; }

.reply-input { margin-top: 12px; }
.load-more { text-align: center; margin-top: 8px; }
</style>
