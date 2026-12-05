<template>
  <div class="profile">
    <van-nav-bar title="个人中心" />

    <div class="head-card">
      <span class="avatar">{{ (profile.nickname || '游')[0] }}</span>
      <div class="info">
        <div class="nickname">{{ profile.nickname || '游客' }}</div>
        <div class="phone">{{ profile.phone }}</div>
      </div>
      <van-button size="small" round plain @click="toggleEdit">{{ editMode ? '取消' : '编辑资料' }}</van-button>
    </div>

    <div class="stats">
      <div class="stat"><div class="v">{{ profile.routeCount || 0 }}</div><div class="l">路线</div></div>
      <div class="stat"><div class="v">{{ profile.footprintCount || 0 }}</div><div class="l">足迹城市</div></div>
    </div>

    <template v-if="!editMode">
      <van-cell-group inset>
        <van-cell title="城市" :value="profile.city || '未填写'" />
        <van-cell title="简介" :value="profile.bio || '这个人很懒，什么都没写'" />
        <van-cell title="注册时间" :value="profile.createdAt" />
      </van-cell-group>
    </template>

    <van-cell-group v-else inset>
      <van-field v-model="form.nickname" label="昵称" maxlength="20" />
      <van-field v-model="form.city" label="城市" placeholder="如：广州" />
      <van-field v-model="form.bio" label="简介" type="textarea" rows="3" maxlength="200" />
    </van-cell-group>

    <div v-if="editMode" style="margin: 16px">
      <van-button round block type="primary" :loading="saving" @click="save">保存</van-button>
    </div>

    <div style="margin: 24px 16px">
      <van-button round block type="danger" plain @click="logout">退出登录</van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import api, { clearAuth } from '../../api/index.js'

const router = useRouter()
const profile = ref({})
const editMode = ref(false)
const saving = ref(false)
const form = reactive({ nickname: '', city: '', bio: '' })

function load() {
  api.getProfile()
    .then((res) => {
      profile.value = res.data
      form.nickname = res.data.nickname || ''
      form.city = res.data.city || ''
      form.bio = res.data.bio || ''
    })
    .catch((e) => showToast(e.message))
}

function toggleEdit() {
  editMode.value = !editMode.value
  if (editMode.value) {
    form.nickname = profile.value.nickname
    form.city = profile.value.city
    form.bio = profile.value.bio
  }
}

function save() {
  saving.value = true
  api.updateProfile({ nickname: form.nickname, city: form.city, bio: form.bio })
    .then(() => { showToast('已保存'); editMode.value = false; load() })
    .catch((e) => showToast(e.message))
    .finally(() => { saving.value = false })
}

function logout() {
  showConfirmDialog({ title: '提示', message: '确定退出登录？' })
    .then(() => {
      api.logout().catch(() => {})
      clearAuth()
      showToast('已退出登录')
      router.replace('/')
    })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.profile { min-height: 100vh; padding-bottom: 40px; }
.head-card {
  display: flex; align-items: center; gap: 14px;
  background: #fff; border-radius: 12px; padding: 16px; margin: 12px;
}
.avatar {
  width: 56px; height: 56px; border-radius: 50%; background: #068fa5; color: #fff;
  display: flex; align-items: center; justify-content: center; font-size: 24px; flex-shrink: 0;
}
.info { flex: 1; min-width: 0; }
.nickname { font-size: 18px; font-weight: 700; }
.phone { font-size: 13px; color: #999; margin-top: 3px; }
.stats { display: flex; gap: 40px; margin: 8px 12px 16px; }
.stat { text-align: center; }
.stat .v { font-size: 24px; font-weight: 800; color: #068fa5; }
.stat .l { font-size: 12px; color: #999; }
</style>
