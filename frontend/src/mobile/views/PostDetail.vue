<template>
  <div class="post-detail">
    <van-nav-bar title="帖子详情" left-arrow @click-left="router.back()" />

    <div v-if="post" class="body">
      <div class="head">
        <span class="avatar">{{ (post.authorNickname || '?')[0] }}</span>
        <div class="author">
          <div class="name">{{ post.authorNickname }}</div>
          <div class="time">{{ post.createdAt }}</div>
        </div>
        <van-tag v-if="post.city" plain type="primary">{{ post.city }}</van-tag>
      </div>

      <h1 v-if="post.title" class="title">{{ post.title }}</h1>
      <div v-if="post.locationTag" class="loc"><van-icon name="location-o" /> {{ post.locationTag }}</div>
      <div class="content">{{ post.content }}</div>

      <div v-if="imgs.length" class="gallery">
        <img v-for="(im, i) in imgs" :key="i" :src="im" class="g-img" alt="" @click="preview(i)" />
      </div>

      <div class="actions">
        <van-button :type="post.liked ? 'primary' : 'default'" size="small" round @click="interact(1)">
          点赞 {{ post.likeCount || 0 }}
        </van-button>
        <van-button :type="post.collected ? 'warning' : 'default'" size="small" round @click="interact(2)">
          收藏 {{ post.collectCount || 0 }}
        </van-button>
        <van-button size="small" round @click="interact(3)">有用 {{ post.usefulCount || 0 }}</van-button>
        <van-button v-if="isAuthor" size="small" round type="danger" @click="removePost">删除</van-button>
      </div>
    </div>
    <van-skeleton v-else title :row="6" style="margin-top: 16px" />

    <!-- 评论区 -->
    <div v-if="post" class="comments">
      <div class="c-title">评论 {{ commentTotal ? commentTotal : '' }}</div>

      <van-field
        v-model="commentText"
        rows="2"
        autosize
        type="textarea"
        maxlength="500"
        :placeholder="isLoggedIn ? '友善评论，理性发言…' : '登录后参与评论'"
      >
        <template #button>
          <van-button size="small" type="primary" :loading="sending" @click="submitComment">发表</van-button>
        </template>
      </van-field>

      <div v-if="comments.length" class="c-list">
        <div v-for="c in comments" :key="c.id" class="c-item">
          <span class="c-avatar">{{ (c.userNickname || '?')[0] }}</span>
          <div class="c-body">
            <div class="c-head">
              <span class="c-name">{{ c.userNickname }}</span>
              <span v-if="c.ipRegion" class="c-region">IP：{{ c.ipRegion }}</span>
            </div>
            <div class="c-content">{{ c.content }}</div>
            <div class="c-foot">
              <span class="c-time">{{ c.createdAt }}</span>
              <span class="c-act" @click="likeComment(c)">赞 {{ c.likeCount || 0 }}</span>
              <span class="c-act" @click="openReply(c)">回复</span>
              <span v-if="canDelete(c)" class="c-act danger" @click="removeComment(c)">删除</span>
            </div>

            <div v-if="c.replies && c.replies.length" class="replies">
              <div v-for="r in c.replies" :key="r.id" class="reply">
                <div class="c-head">
                  <span class="c-name">{{ r.userNickname }}</span>
                  <span v-if="r.replyToNickname" class="c-region">回复 @{{ r.replyToNickname }}</span>
                </div>
                <div class="c-content">{{ r.content }}</div>
                <div class="c-foot">
                  <span class="c-time">{{ r.createdAt }}</span>
                  <span class="c-act" @click="likeComment(r)">赞 {{ r.likeCount || 0 }}</span>
                  <span class="c-act" @click="openReply(c, r)">回复</span>
                  <span v-if="canDelete(r)" class="c-act danger" @click="removeComment(r)">删除</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="comments.length < commentTotal" style="text-align:center; padding:10px">
          <van-button size="small" :loading="loadingMore" @click="loadMoreComments">加载更多</van-button>
        </div>
      </div>
      <van-empty v-else-if="!loadingComments" description="还没有评论，快来抢沙发" />
    </div>

    <!-- 回复弹层 -->
    <van-dialog v-model:show="replyVisible" :title="`回复 @${replyTarget.nickname}`" show-cancel-button @confirm="submitReply">
      <van-field v-model="replyText" rows="2" autosize type="textarea" maxlength="500" placeholder="输入回复内容" />
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog, showImagePreview } from 'vant'
import api, { isLoggedIn, getAuth, isAdmin } from '../../api/index.js'
import { splitImages, resolveImageUrl } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()
const post = ref(null)
const imgs = computed(() => (post.value ? splitImages(post.value.images).map(resolveImageUrl) : []))

const me = computed(() => {
  const u = getAuth().user
  return u ? Number(u.id) : null
})
const isAuthor = computed(() => post.value && me.value != null && Number(post.value.authorId) === me.value)
const isAdminUser = computed(() => isAdmin())

function preview(i) { showImagePreview({ images: imgs.value, startPosition: i }) }

function goLogin() {
  showToast('请先登录')
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

function interact(type) {
  if (!isLoggedIn()) return goLogin()
  api.interactPost(post.value.id, type)
    .then((res) => {
      const d = res.data
      post.value.likeCount = d.likeCount
      post.value.collectCount = d.collectCount
      post.value.usefulCount = d.usefulCount
      if (type === 1) post.value.liked = d.isActive
      if (type === 2) post.value.collected = d.isActive
    })
    .catch((e) => showToast(e.message))
}

function removePost() {
  showConfirmDialog({ title: '提示', message: '确定删除这篇帖子？' })
    .then(() => api.deletePost(post.value.id))
    .then(() => { showToast('已删除'); router.push('/community') })
    .catch(() => {})
}

// 评论
const comments = ref([])
const commentTotal = ref(0)
const commentPage = ref(1)
const commentPageSize = 10
const commentText = ref('')
const sending = ref(false)
const loadingComments = ref(false)
const loadingMore = ref(false)

const replyVisible = ref(false)
const replyTarget = ref({ topId: null, replyToUserId: null, nickname: '' })
const replyText = ref('')

function loadComments(reset = false) {
  if (reset) { commentPage.value = 1; comments.value = [] }
  loadingComments.value = true
  api.getComments(post.value.id, commentPage.value, commentPageSize)
    .then((res) => {
      commentTotal.value = res.data.total || 0
      const list = res.data.list || []
      if (reset) comments.value = list
      else comments.value = comments.value.concat(list)
    })
    .catch((e) => showToast(e.message))
    .finally(() => { loadingComments.value = false })
}

function loadMoreComments() {
  commentPage.value += 1
  loadingMore.value = true
  api.getComments(post.value.id, commentPage.value, commentPageSize)
    .then((res) => {
      commentTotal.value = res.data.total || 0
      comments.value = comments.value.concat(res.data.list || [])
    })
    .catch(() => { commentPage.value -= 1 })
    .finally(() => { loadingMore.value = false })
}

function submitComment() {
  if (!isLoggedIn()) return goLogin()
  if (!commentText.value.trim()) return showToast('请输入评论内容')
  sending.value = true
  api.addComment({ postId: post.value.id, content: commentText.value.trim() })
    .then(() => { commentText.value = ''; loadComments(true) })
    .catch((e) => showToast(e.message))
    .finally(() => { sending.value = false })
}

function openReply(top, replyTo) {
  if (!isLoggedIn()) return goLogin()
  replyTarget.value = {
    topId: top.id,
    replyToUserId: replyTo ? replyTo.userId : top.userId,
    nickname: replyTo ? replyTo.userNickname : top.userNickname
  }
  replyText.value = ''
  replyVisible.value = true
}

function submitReply() {
  if (!replyText.value.trim()) return showToast('请输入回复内容')
  sending.value = true
  api.addComment({
    postId: post.value.id,
    content: replyText.value.trim(),
    parentId: replyTarget.value.topId,
    replyToUserId: replyTarget.value.replyToUserId
  })
    .then(() => { replyText.value = ''; loadComments(true) })
    .catch((e) => showToast(e.message))
    .finally(() => { sending.value = false })
}

function likeComment(c) {
  if (!isLoggedIn()) return goLogin()
  api.likeComment(c.id)
    .then((res) => {
      c.liked = res.data.isActive
      c.likeCount = res.data.likeCount
    })
    .catch((e) => showToast(e.message))
}

function canDelete(c) {
  if (me.value == null) return false
  if (Number(c.userId) === me.value) return true
  if (isAuthor.value) return true
  if (isAdminUser.value) return true
  return false
}

function removeComment(c) {
  showConfirmDialog({ title: '提示', message: '确定删除这条评论？' })
    .then(() => api.deleteComment(c.id))
    .then(() => { showToast('已删除'); loadComments(true) })
    .catch(() => {})
}

onMounted(() => {
  api.getPost(route.params.id)
    .then((res) => { post.value = res.data; loadComments(true) })
    .catch((e) => showToast(e.message))
})
</script>

<style scoped>
.post-detail { min-height: 100vh; padding-bottom: 40px; }
.body { background: #fff; border-radius: 12px; padding: 14px; margin: 8px 12px; }
.head { display: flex; align-items: center; gap: 10px; }
.avatar {
  width: 40px; height: 40px; border-radius: 50%; background: #068fa5; color: #fff;
  display: flex; align-items: center; justify-content: center; font-weight: 600; flex-shrink: 0;
}
.author { flex: 1; min-width: 0; }
.name { font-size: 15px; font-weight: 600; }
.time { font-size: 12px; color: #999; }
.title { font-size: 20px; font-weight: 700; margin: 14px 0 4px; }
.loc { font-size: 13px; color: #666; margin-bottom: 10px; }
.content { font-size: 15px; line-height: 1.8; white-space: pre-wrap; }
.gallery { display: grid; grid-template-columns: repeat(3, 1fr); gap: 6px; margin-top: 12px; }
.g-img { width: 100%; height: 100px; object-fit: cover; border-radius: 6px; }
.actions { display: flex; gap: 8px; flex-wrap: wrap; margin-top: 14px; }

.comments { background: #fff; border-radius: 12px; padding: 14px; margin: 8px 12px; }
.c-title { font-size: 16px; font-weight: 700; margin-bottom: 10px; }
.c-list { display: flex; flex-direction: column; gap: 14px; margin-top: 14px; }
.c-item { display: flex; gap: 10px; }
.c-avatar {
  width: 34px; height: 34px; border-radius: 50%; background: #068fa5; color: #fff;
  display: flex; align-items: center; justify-content: center; font-size: 14px; flex-shrink: 0;
}
.c-body { flex: 1; min-width: 0; }
.c-head { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.c-name { font-size: 13px; font-weight: 600; color: #068fa5; }
.c-region { font-size: 12px; color: #999; }
.c-content { font-size: 14px; line-height: 1.7; margin-top: 4px; word-break: break-word; }
.c-foot { display: flex; align-items: center; gap: 14px; margin-top: 8px; }
.c-time { font-size: 12px; color: #999; }
.c-act { font-size: 12px; color: #666; }
.c-act.danger { color: #ee0a24; }
.replies { margin-top: 10px; padding: 10px 12px; background: #f7f8f6; border-radius: 8px; display: flex; flex-direction: column; gap: 10px; }
</style>
