<template>
  <div>
    <van-nav-bar :title="title" left-arrow @click-left="router.back()" />
    <div class="ph">
      <van-empty description="该页面尚未迁移到移动端" />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const title = computed(() => route.meta.title || '页面')
</script>

<style scoped>
.ph { padding-top: 40px; }
</style>
