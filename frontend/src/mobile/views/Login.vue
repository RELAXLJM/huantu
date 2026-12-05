<template>
  <div class="login">
    <van-nav-bar title="登录 / 注册" left-arrow @click-left="router.back()" />

    <div class="login-card">
      <van-tabs v-model:active="tab">
        <van-tab title="登录">
          <van-form @submit="handleLogin">
            <van-cell-group inset>
              <van-field
                v-model="loginPhone"
                type="tel"
                label="手机号"
                placeholder="请输入手机号"
                maxlength="11"
                :rules="[{ required: true, message: '请输入手机号' }]"
              />
              <van-field
                v-model="loginPwd"
                type="password"
                label="密码"
                placeholder="请输入密码"
                :rules="[{ required: true, message: '请输入密码' }]"
              />
            </van-cell-group>
            <div class="submit">
              <van-button round block type="primary" native-type="submit" :loading="loading">登录</van-button>
            </div>
          </van-form>
        </van-tab>

        <van-tab title="注册">
          <van-form @submit="handleRegister">
            <van-cell-group inset>
              <van-field v-model="regNickname" label="昵称" placeholder="昵称（20 字内）" maxlength="20" :rules="[{ required: true, message: '请输入昵称' }]" />
              <van-field v-model="regPhone" type="tel" label="手机号" placeholder="手机号（11 位）" maxlength="11" :rules="[{ required: true, message: '请输入手机号' }]" />
              <van-field v-model="regPwd" type="password" label="密码" placeholder="密码（6-20 位）" :rules="[{ required: true, message: '请输入密码' }]" />
            </van-cell-group>
            <div class="submit">
              <van-button round block type="primary" native-type="submit" :loading="loading">注册</van-button>
            </div>
          </van-form>
        </van-tab>
      </van-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import api, { setAuth } from '../../api/index.js'

const route = useRoute()
const router = useRouter()

const tab = ref(0)
const loading = ref(false)
const loginPhone = ref('')
const loginPwd = ref('')
const regNickname = ref('')
const regPhone = ref('')
const regPwd = ref('')

const redirect = route.query.redirect || '/'

async function handleLogin() {
  if (!loginPhone.value || !loginPwd.value) return showToast('请输入手机号和密码')
  loading.value = true
  try {
    const res = await api.login(loginPhone.value, loginPwd.value)
    setAuth(res.data.sessionId, res.data)
    showSuccessToast('登录成功')
    router.replace(redirect)
  } catch (e) {
    showToast(e.message)
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!regNickname.value || !regPhone.value || !regPwd.value) return showToast('请填写完整信息')
  if (!/^1[3-9]\d{9}$/.test(regPhone.value)) return showToast('手机号格式不正确')
  if (regPwd.value.length < 6) return showToast('密码至少 6 位')
  loading.value = true
  try {
    await api.register({ phone: regPhone.value, password: regPwd.value, nickname: regNickname.value })
    showSuccessToast('注册成功，请登录')
    loginPhone.value = regPhone.value
    loginPwd.value = ''
    tab.value = 0
  } catch (e) {
    showToast(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login { min-height: 100vh; background: var(--ht-bg); }
.login-card { padding: 12px 0 calc(32px + env(safe-area-inset-bottom)); }
.submit { padding: 16px 16px 0; }
</style>
