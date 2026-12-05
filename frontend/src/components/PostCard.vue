<template>
  <div class="post-card" @click="$router.push(`/post/${post.id}`)">
    <div class="head">
      <el-avatar :size="36" style="background: #068fa5">{{ (post.authorNickname || '?')[0] }}</el-avatar>
      <div class="author-info">
        <div class="aname">{{ post.authorNickname }}</div>
        <div class="time">{{ post.createdAt }}</div>
      </div>
      <el-tag v-if="post.city" size="small" type="info" effect="plain">{{ post.city }}</el-tag>
    </div>
    <div v-if="post.title" class="title">{{ post.title }}</div>
    <div class="content">{{ post.content }}</div>
    <div v-if="imgs.length" class="imgs" @click.stop>
      <el-image
        v-for="(im, i) in imgs.slice(0, 3)"
        :key="i"
        :src="im"
        :preview-src-list="imgs"
        :initial-index="i"
        fit="cover"
        preview-teleported
        class="post-img"
      />
    </div>
    <div class="foot">
      <span><el-icon><Pointer /></el-icon> {{ post.likeCount || 0 }}</span>
      <span><el-icon><Star /></el-icon> {{ post.collectCount || 0 }}</span>
      <span><el-icon><Opportunity /></el-icon> {{ post.usefulCount || 0 }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { splitImages } from '../utils/format.js'

const props = defineProps({ post: { type: Object, required: true } })
const imgs = computed(() => splitImages(props.post.images))
</script>

<style scoped>
.post-card {
  background: #f7f8f6;
  border-radius: 14px;
  padding: 18px;
  cursor: pointer;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.18s, box-shadow 0.18s;
}
.post-card:hover { transform: translateY(-2px); box-shadow: 0 8px 22px rgba(0, 0, 0, 0.1); }
.head { display: flex; align-items: center; gap: 10px; }
.author-info { flex: 1; }
.aname { font-size: 14px; font-weight: 600; color: #212012; }
.time { font-size: 12px; color: #a3a29f; }
.title { font-size: 17px; font-weight: 700; color: #212012; margin: 12px 0 6px; }
.content {
  font-size: 14px; color: #61605c; line-height: 1.7;
  display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;
}
.imgs { display: flex; gap: 8px; margin-top: 10px; }
.imgs .post-img { width: 96px; height: 72px; border-radius: 8px; overflow: hidden; flex: none; }
.foot { display: flex; gap: 18px; margin-top: 12px; font-size: 13px; color: #61605c; }
.foot span { display: inline-flex; align-items: center; gap: 4px; }
</style>
