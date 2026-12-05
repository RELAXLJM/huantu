<template>
  <div class="login-page">
    <!-- 全屏视频背景（深色模糊，保持不变） -->
    <video class="login-video" autoplay muted loop playsinline preload="auto">
      <source src="https://videos.pexels.com/video-files/6441724/6441724-hd_1920_1080_30fps.mp4" type="video/mp4" />
    </video>
    <div class="login-overlay"></div>

    <!-- 左侧竖排文字 -->
    <div class="vertical-quote">
      <p>世界是一本书</p>
      <p>不旅行的人只读了一页</p>
    </div>

    <!-- 居中登录卡片 -->
    <div class="login-content">
      <div class="form-card">
        <div class="card-logo">
          <el-icon class="logo-icon"><Promotion /></el-icon>
          <span class="logo-text">寰途</span>
        </div>
        <h1 class="card-title">让每一次出发都恰到好处</h1>
        <p class="card-sub">AI 路线规划 · 本地旅游社区 · 足迹打卡</p>

        <!-- 游客登录 -->
        <template v-if="!registering">
          <el-form @submit.prevent="handleUserLogin">
            <el-form-item>
              <el-input v-model="loginPhone" placeholder="请输入手机号" size="large" maxlength="11" clearable>
                <template #prefix><el-icon><Iphone /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-input v-model="loginPwd" placeholder="请输入密码" type="password" size="large" show-password @keyup.enter="handleUserLogin">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleUserLogin">
              登 录
            </el-button>
          </el-form>
          <div class="card-foot">
            <span>还没有账号？</span>
            <el-link :underline="false" class="foot-link" @click="registering = true">立即注册</el-link>
          </div>
        </template>

        <!-- 注册 -->
        <template v-else>
          <el-form @submit.prevent="handleRegister">
            <el-form-item>
              <el-input v-model="regNickname" placeholder="昵称（20字内）" size="large" maxlength="20" clearable>
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-input v-model="regPhone" placeholder="手机号（11位）" size="large" maxlength="11" clearable>
                <template #prefix><el-icon><Iphone /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-input v-model="regPwd" placeholder="密码（6-20位）" type="password" size="large" show-password @keyup.enter="handleRegister">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleRegister">
              注 册
            </el-button>
          </el-form>
          <div class="card-foot">
            <span>已有账号？</span>
            <el-link :underline="false" class="foot-link" @click="registering = false">返回登录</el-link>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api, { setAuth } from '../../api/index.js'

const route = useRoute()
const router = useRouter()

const registering = ref(false)
const loading = ref(false)

// 游客登录
const loginPhone = ref('')
const loginPwd = ref('')

// 注册
const regNickname = ref('')
const regPhone = ref('')
const regPwd = ref('')

const redirect = route.query.redirect || '/'

async function handleUserLogin() {
  if (!loginPhone.value || !loginPwd.value) return ElMessage.warning('请输入手机号和密码')
  loading.value = true
  try {
    const res = await api.login(loginPhone.value, loginPwd.value)
    setAuth(res.data.sessionId, res.data)
    // 管理员账号登录后直接进入后台，普通用户进入原目标页
    if (Number(res.data.role) === 1) {
      ElMessage.success('管理员登录成功')
      router.push('/admin/dashboard')
    } else {
      ElMessage.success('登录成功')
      router.push(redirect)
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!regNickname.value || !regPhone.value || !regPwd.value) return ElMessage.warning('请填写完整信息')
  if (!/^1[3-9]\d{9}$/.test(regPhone.value)) return ElMessage.warning('手机号格式不正确')
  if (regPwd.value.length < 6) return ElMessage.warning('密码至少 6 位')
  loading.value = true
  try {
    await api.register({ phone: regPhone.value, password: regPwd.value, nickname: regNickname.value })
    ElMessage.success('注册成功，请登录')
    loginPhone.value = regPhone.value
    loginPwd.value = ''
    registering.value = false
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 48px 20px;
  background: linear-gradient(150deg, #068fa5 0%, #057485 55%, #056270 100%);
}
.login-video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 0;
  filter: blur(7px) brightness(0.5);
  transform: scale(1.1);
}
.login-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  background: radial-gradient(ellipse at center, rgba(6, 39, 44, 0.3) 0%, rgba(3, 20, 24, 0.72) 100%);
}

/* 左侧竖排文字 */
.vertical-quote {
  position: absolute;
  left: 56px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
  writing-mode: vertical-rl;
  font-family: var(--ht-font-brush);
  font-size: 19px;
  letter-spacing: 10px;
  line-height: 2.4;
  color: rgba(255, 255, 255, 0.62);
  text-shadow: 0 1px 8px rgba(0, 0, 0, 0.5);
}
.vertical-quote p { margin: 0; }

/* 居中登录卡片 */
.login-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 384px;
  display: flex;
  justify-content: center;
}
.form-card {
  width: 100%;
  background: rgba(10, 16, 18, 0.55);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 20px;
  padding: 30px 30px 22px;
  color: #fff;
}

.card-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;
}
.logo-icon { font-size: 30px; color: #ffc558; }
.logo-text { font-size: 28px; font-weight: 800; letter-spacing: 3px; }

.card-title {
  font-family: var(--ht-font-brush);
  font-size: 21px;
  font-weight: 700;
  text-align: center;
  margin: 0 0 8px;
  letter-spacing: 0.05em;
}
.card-sub {
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  margin: 0 0 22px;
}

/* 分段切换 */
.seg {
  display: flex;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 20px;
}
.seg-item {
  flex: 1;
  border: none;
  background: transparent;
  color: rgba(255, 255, 255, 0.7);
  padding: 10px 0;
  border-radius: 9px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}
.seg-item.active {
  background: linear-gradient(90deg, #ffb74a, #ff7043);
  color: #fff;
  font-weight: 700;
}

/* 深色输入框 */
.form-card :deep(.el-form-item) { margin-bottom: 16px; }
.form-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.08);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.12) inset;
  border-radius: 10px;
}
.form-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px rgba(255, 183, 74, 0.65) inset;
}
.form-card :deep(.el-input__inner) { color: #fff; }
.form-card :deep(.el-input__inner::placeholder) { color: rgba(255, 255, 255, 0.4); }
.form-card :deep(.el-input__prefix),
.form-card :deep(.el-input__suffix) { color: rgba(255, 255, 255, 0.6); }

/* 橙色渐变按钮 */
.submit-btn {
  width: 100%;
  border: none;
  border-radius: 12px;
  font-weight: 800;
  font-size: 16px;
  letter-spacing: 8px;
  text-indent: 8px;
  background: linear-gradient(90deg, #ffb74a, #ff7043);
  box-shadow: 0 8px 24px rgba(255, 112, 67, 0.35);
  transition: filter 0.18s, transform 0.18s;
}
.submit-btn:hover {
  filter: brightness(1.06);
  transform: translateY(-1px);
}

.card-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}
.card-foot .foot-link { color: #ffb74a; font-size: 13px; }
.card-foot .muted { color: rgba(255, 255, 255, 0.4); font-size: 12px; }

@media (max-width: 900px) {
  .vertical-quote { display: none; }
}
@media (max-width: 560px) {
  .form-card { padding: 24px 20px 18px; }
}
</style>
