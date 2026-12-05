<template>
  <div class="page">
    <div class="ht-card" style="max-width: 640px; margin: 0 auto">
      <div class="profile-head">
        <el-avatar :size="72" style="background: #068fa5; font-size: 30px">{{ (profile.nickname || '游')[0] }}</el-avatar>
        <div class="p-info">
          <div class="nickname">{{ profile.nickname }}</div>
          <div class="phone muted">{{ profile.phone }}</div>
        </div>
        <el-button @click="toggleEdit">{{ editMode ? '取消' : '编辑资料' }}</el-button>
      </div>

      <div class="stats">
        <div class="stat"><div class="v">{{ profile.routeCount || 0 }}</div><div class="l">路线</div></div>
        <div class="stat"><div class="v">{{ profile.footprintCount || 0 }}</div><div class="l">足迹城市</div></div>
      </div>

      <el-divider />

      <template v-if="!editMode">
        <div class="info-row"><span class="label">城市</span><span>{{ profile.city || '未填写' }}</span></div>
        <div class="info-row"><span class="label">简介</span><span>{{ profile.bio || '这个人很懒，什么都没写' }}</span></div>
        <div class="info-row"><span class="label">注册时间</span><span>{{ profile.createdAt }}</span></div>
      </template>

      <el-form v-else label-position="top">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" maxlength="20" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="form.city" placeholder="如：广州" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.bio" type="textarea" :rows="3" maxlength="200" />
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </el-form>
    </div>

    <!-- 开发者信息（仅管理员可见） -->
    <div v-if="isAdmin" class="ht-card dev-card">
      <h3 class="dev-card-title">开发者信息 <span class="dev-badge">仅管理员可见</span></h3>
      <p class="dev-card-tip">此处填写的信息将展示在网站首页的「关于开发者」介绍页</p>
      <el-form label-position="top">
        <el-form-item label="姓名">
          <el-input v-model="devForm.name" maxlength="50" placeholder="如：寰途开发者" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="devForm.email" maxlength="100" placeholder="如：developer@huantu.com" />
        </el-form-item>
        <el-form-item label="头衔">
          <el-input v-model="devForm.title" maxlength="100" placeholder="如：全栈开发者 · 旅行爱好者" />
        </el-form-item>
        <el-form-item label="个人介绍">
          <el-input v-model="devForm.intro" type="textarea" :rows="3" maxlength="500" placeholder="介绍一下你自己" />
        </el-form-item>
        <el-form-item label="头像">
          <div class="avatar-upload">
            <div class="avatar-preview">
              <img v-if="devForm.avatarUrl" :src="devForm.avatarUrl" alt="头像" />
              <span v-else class="avatar-empty">未设置</span>
            </div>
            <div class="avatar-ops">
              <label class="bg-add">
                <input type="file" accept="image/*" @change="onUploadAvatar" hidden />
                <el-icon><Plus /></el-icon>
                <span>{{ avatarUploading ? '上传中…' : '上传头像' }}</span>
              </label>
              <el-button v-if="devForm.avatarUrl" size="small" @click="devForm.avatarUrl = ''">移除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="背景图（轮播）">
          <div class="bg-upload">
            <div v-for="(img, i) in devBgList" :key="img + i" class="bg-thumb">
              <img :src="img" alt="" />
              <span class="bg-remove" @click="removeBg(i)">×</span>
            </div>
            <label class="bg-add">
              <input type="file" accept="image/*" @change="onUploadBg" hidden />
              <el-icon><Plus /></el-icon>
              <span>{{ bgUploading ? '上传中…' : '上传图片' }}</span>
            </label>
          </div>
        </el-form-item>
        <el-button type="primary" :loading="devSaving" @click="saveDev">保存开发者信息</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api, { getAuth } from '../../api/index.js'
import { splitImages } from '../../utils/format.js'

const profile = ref({})
const editMode = ref(false)
const saving = ref(false)
const form = reactive({ nickname: '', city: '', bio: '' })

// 开发者信息（仅管理员可编辑）
const isAdmin = computed(() => getAuth().role === '1')
const devSaving = ref(false)
const devForm = reactive({ name: '', email: '', title: '', intro: '', avatarUrl: '' })
const devBgList = ref([])
const bgUploading = ref(false)
const avatarUploading = ref(false)

function load() {
  api.getProfile()
    .then(res => {
      profile.value = res.data
      form.nickname = res.data.nickname
      form.city = res.data.city
      form.bio = res.data.bio
    })
    .catch(e => ElMessage.error(e.message))
}

function loadDev() {
  if (!isAdmin.value) return
  api.getDeveloperInfo()
    .then(res => {
      if (res.data) {
        devForm.name = res.data.name || ''
        devForm.email = res.data.email || ''
        devForm.title = res.data.title || ''
        devForm.intro = res.data.intro || ''
        devForm.avatarUrl = res.data.avatarUrl || ''
        devBgList.value = splitImages(res.data.backgroundImages)
      }
    })
    .catch(() => {})
}

function saveDev() {
  devSaving.value = true
  api.updateDeveloperInfo({ ...devForm, backgroundImages: JSON.stringify(devBgList.value) })
    .then(() => { ElMessage.success('开发者信息已更新'); loadDev() })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { devSaving.value = false })
}

function onUploadBg(e) {
  const file = e.target.files && e.target.files[0]
  if (!file) return
  bgUploading.value = true
  api.uploadFile(file)
    .then(res => {
      const url = res.data
      if (url) {
        devBgList.value.push(url)
        ElMessage.success('背景图已上传，记得点保存')
      }
    })
    .catch(err => ElMessage.error(err.message))
    .finally(() => { bgUploading.value = false; e.target.value = '' })
}

function removeBg(i) {
  devBgList.value.splice(i, 1)
}

function onUploadAvatar(e) {
  const file = e.target.files && e.target.files[0]
  if (!file) return
  avatarUploading.value = true
  api.uploadFile(file)
    .then(res => {
      const url = res.data
      if (url) {
        devForm.avatarUrl = url
        ElMessage.success('头像已上传，记得点保存')
      }
    })
    .catch(err => ElMessage.error(err.message))
    .finally(() => { avatarUploading.value = false; e.target.value = '' })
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
    .then(() => { ElMessage.success('已保存'); editMode.value = false; load() })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { saving.value = false })
}

onMounted(() => { load(); loadDev() })
</script>

<style scoped>
.profile-head { display: flex; align-items: center; gap: 16px; }
.p-info { flex: 1; }
.nickname { font-size: 20px; font-weight: 700; }
.phone { font-size: 13px; margin-top: 4px; }
.stats { display: flex; gap: 40px; margin: 24px 0 8px; }
.stat { text-align: center; }
.stat .v { font-size: 26px; font-weight: 800; color: #068fa5; }
.stat .l { font-size: 13px; color: #a3a29f; }
.info-row { display: flex; gap: 16px; padding: 10px 0; font-size: 14px; }
.info-row .label { color: #a3a29f; width: 70px; flex-shrink: 0; }

.dev-card { max-width: 640px; margin: 20px auto 0; }
.dev-card-title { font-size: 16px; font-weight: 700; margin: 0 0 4px; display: flex; align-items: center; gap: 8px; }
.dev-badge {
  font-size: 11px;
  font-weight: 500;
  color: #068fa5;
  background: #d8eef1;
  border-radius: 999px;
  padding: 2px 10px;
}
.dev-card-tip { font-size: 12px; color: #a3a29f; margin: 0 0 16px; }

.bg-upload { display: flex; flex-wrap: wrap; gap: 10px; }
.bg-thumb {
  position: relative;
  width: 96px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background: #eef1f4;
}
.bg-thumb img { width: 100%; height: 100%; object-fit: cover; display: block; }
.bg-remove {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  font-size: 13px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.bg-add {
  width: 96px;
  height: 60px;
  border: 1px dashed #ccc;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  font-size: 12px;
  color: #909399;
  cursor: pointer;
  transition: border-color 0.15s, color 0.15s;
}
.bg-add:hover { border-color: #068fa5; color: #068fa5; }
.bg-add .el-icon { font-size: 16px; }

.avatar-upload { display: flex; align-items: center; gap: 16px; }
.avatar-preview {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  overflow: hidden;
  background: #eef1f4;
  flex: none;
}
.avatar-preview img { width: 100%; height: 100%; object-fit: cover; display: block; }
.avatar-empty {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #a3a29f;
}
.avatar-ops { display: flex; align-items: center; gap: 10px; }
</style>
