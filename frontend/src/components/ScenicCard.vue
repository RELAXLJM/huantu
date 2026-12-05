<template>
  <div class="scenic-card" @click="$router.push(`/scenic/${scenic.id}`)">
    <div class="cover">
      <img v-if="cover" :src="cover" alt="" />
      <div v-else class="cover-ph"><el-icon><component :is="icon" /></el-icon></div>
      <el-tag class="type-tag" :type="typeTag" size="small" effect="dark">{{ typeLabel }}</el-tag>
    </div>
    <div class="body">
      <div class="name">{{ scenic.name }}</div>
      <div class="meta">
        <span v-if="scenic.rating" class="rating"><el-icon><StarFilled /></el-icon> {{ scenic.rating }}</span>
        <span v-if="scenic.city" class="city">{{ scenic.city }}</span>
      </div>
      <div class="addr">{{ scenic.address || ' ' }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { splitImages, poiTypeLabel, poiTypeIcon, poiTypeTag } from '../utils/format.js'

const props = defineProps({ scenic: { type: Object, required: true } })

const cover = computed(() => splitImages(props.scenic.images)[0] || '')
const typeLabel = computed(() => poiTypeLabel(props.scenic.poiType))
const icon = computed(() => poiTypeIcon(props.scenic.poiType))
const typeTag = computed(() => poiTypeTag(props.scenic.poiType))
</script>

<style scoped>
.scenic-card {
  background: #f7f8f6;
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.18s, box-shadow 0.18s;
}
.scenic-card:hover { transform: translateY(-3px); box-shadow: 0 8px 22px rgba(0, 0, 0, 0.1); }
.cover { position: relative; height: 150px; background: #eaf5f6; }
.cover img { width: 100%; height: 100%; object-fit: cover; display: block; }
.cover-ph {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  font-size: 46px;
  background: linear-gradient(135deg, #d8eef1, #a3d8e0);
}
.type-tag { position: absolute; top: 10px; left: 10px; }
.body { padding: 12px 14px 14px; }
.name { font-size: 16px; font-weight: 600; color: #212012; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.meta { display: flex; align-items: center; gap: 10px; margin-top: 6px; font-size: 13px; }
.rating { color: #e6a23c; font-weight: 600; }
.city { color: #909399; }
.addr { margin-top: 4px; font-size: 12px; color: #a3a29f; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
