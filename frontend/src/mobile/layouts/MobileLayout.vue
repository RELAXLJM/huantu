<template>
  <div class="mobile-layout">
    <div class="layout-content">
      <router-view />
    </div>

    <!-- 底部导航：safe-area-inset-bottom 处理底部手势条；详情/二级页隐藏 -->
    <van-tabbar v-if="!route.meta.hideTabbar" v-model="active" safe-area-inset-bottom>
      <van-tabbar-item replace to="/" icon="wap-home-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/explore" icon="search">探索</van-tabbar-item>
      <van-tabbar-item replace to="/community" icon="friends-o">社区</van-tabbar-item>
      <van-tabbar-item replace to="/profile" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const active = ref(0)

// 按路径高亮对应 Tab；景点详情页归入「探索」Tab 保持高亮
watch(
  () => route.path,
  (p) => {
    if (p === '/') active.value = 0
    else if (p.startsWith('/explore') || p.startsWith('/scenic')) active.value = 1
    else if (p.startsWith('/community')) active.value = 2
    else if (p.startsWith('/profile')) active.value = 3
  },
  { immediate: true }
)
</script>

<style scoped>
.mobile-layout {
  min-height: 100vh;
  background: var(--ht-bg);
}
.layout-content {
  min-height: 100vh;
}
</style>
