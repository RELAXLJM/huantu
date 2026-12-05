<template>
  <el-container style="height: 100vh">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" style="transition: width 0.25s; overflow: hidden">
      <div class="aside">
        <div class="aside-logo">
          <span v-if="!isCollapse"><el-icon style="margin-right: 6px"><Position /></el-icon>寰途后台</span>
          <span v-else><el-icon><Position /></el-icon></span>
        </div>

        <el-menu
          :default-active="route.path"
          :collapse="isCollapse"
          router
          class="aside-menu"
        >
          <el-menu-item index="/admin/dashboard"><el-icon><DataAnalysis /></el-icon><template #title>数据看板</template></el-menu-item>
          <el-menu-item index="/admin/users"><el-icon><UserFilled /></el-icon><template #title>用户管理</template></el-menu-item>
          <el-menu-item index="/admin/routes"><el-icon><Guide /></el-icon><template #title>路线管理</template></el-menu-item>
          <el-menu-item index="/admin/scenics"><el-icon><Location /></el-icon><template #title>景点管理</template></el-menu-item>
          <el-menu-item index="/admin/posts"><el-icon><ChatDotSquare /></el-icon><template #title>帖子管理</template></el-menu-item>
          <el-menu-item index="/admin/rankings"><el-icon><Trophy /></el-icon><template #title>榜单配置</template></el-menu-item>
        </el-menu>

        <div class="aside-footer">
          <el-button text @click="isCollapse = !isCollapse">
            <el-icon><Fold v-if="!isCollapse" /><Expand v-else /></el-icon>
          </el-button>
        </div>
      </div>
    </el-aside>

    <!-- 主内容 -->
    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <span class="title">{{ route.meta?.title || '管理后台' }}</span>
        </div>
        <div class="header-right">
          <el-button text @click="router.push('/')"><template #icon><el-icon><Compass /></el-icon></template>返回前台</el-button>
          <el-dropdown @command="onCommand">
            <span class="admin-chip">
              <el-avatar :size="28" style="background: #068fa5">{{ (user?.nickname || '管')[0] }}</el-avatar>
              <span>{{ user?.nickname || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api, { getAuth, clearAuth } from '../api/index.js'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)
const user = computed(() => getAuth().user)

function onCommand(cmd) {
  if (cmd === 'logout') {
    api.logout().catch(() => {})
    clearAuth()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.aside {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #0b3b43 0%, #093038 100%);
}
.aside-logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.aside-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  padding-top: 8px;
}
.aside-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.7);
  margin: 4px 8px;
  border-radius: 8px;
}
.aside-menu :deep(.el-menu-item:hover) { background: rgba(255, 255, 255, 0.08); }
.aside-menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: rgba(6, 143, 165, 0.5);
}
.aside-footer {
  padding: 12px;
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.6);
}

.admin-header {
  background: #f7f8f6;
  border-bottom: 1px solid #e7e7e2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}
.header-left .title { font-size: 17px; font-weight: 600; color: #212012; }
.header-right { display: flex; align-items: center; gap: 12px; }
.admin-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #212012;
}
.admin-main { background: #f7f8f6; padding: 24px; }
</style>
