<template>
  <div class="page">
    <div class="ht-card" style="max-width: 680px; margin: 0 auto">
      <div class="head-row">
        <h2 class="section-title" style="margin:0"><el-icon><EditPen /></el-icon> {{ isEditing ? '编辑草稿' : '发布游记' }}</h2>
        <el-tag v-if="isEditing" type="warning" effect="light">草稿</el-tag>
      </div>

      <el-form label-position="top">
        <el-form-item label="标题（可选）">
          <el-input v-model="form.title" placeholder="给这篇游记起个标题" maxlength="200" clearable />
        </el-form-item>
        <el-form-item label="正文内容" required>
          <el-input v-model="form.content" type="textarea" :rows="8" maxlength="2000" show-word-limit placeholder="分享你的旅行故事、攻略、美食推荐…" />
        </el-form-item>
        <el-form-item label="所在城市（可选）">
          <el-input v-model="form.city" placeholder="如：广州" clearable />
        </el-form-item>
        <el-form-item label="位置标签（可选）">
          <el-input v-model="form.locationTag" placeholder="如：北京路步行街" clearable />
        </el-form-item>

        <el-form-item label="本地上传图片（最多 9 张）">
          <div class="uploader">
            <div v-for="(u, i) in uploadedImages" :key="u" class="thumb">
              <img :src="u" alt="" />
              <span class="thumb-del" title="删除" @click="removeUpload(i)"><el-icon><Close /></el-icon></span>
            </div>
            <el-upload
              class="upload-trigger"
              :http-request="doUpload"
              :show-file-list="false"
              :before-upload="beforeUpload"
              accept="image/*"
              multiple
              :disabled="uploading || uploadedImages.length >= MAX"
            >
              <div class="upload-plus">
                <el-icon><Plus /></el-icon>
                <span>{{ uploading ? '上传中…' : '上传' }}</span>
              </div>
            </el-upload>
          </div>
          <div class="muted tip">支持 jpg / png / gif / webp，单张不超过 10MB；本地上传与下方「图片链接」可同时使用。</div>
        </el-form-item>

        <el-form-item label="图片链接（可选，多个用逗号分隔）">
          <el-input v-model="form.images" placeholder="https://…, https://…" clearable />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="form.isLocalAuth">我是本地人（本地人认证）</el-checkbox>
        </el-form-item>
        <div class="actions">
          <el-button @click="$router.back()">取消</el-button>
          <el-button :loading="draftLoading" @click="saveDraft">存草稿</el-button>
          <el-button type="primary" :loading="loading" @click="submit">发布</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'
import { splitImages } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const draftLoading = ref(false)
const uploading = ref(false)
const MAX = 9
const draftId = ref(route.query.id ? Number(route.query.id) : null)
const isEditing = ref(!!draftId.value)
const uploadedImages = ref([]) // 本地上传成功的图片 URL
const form = reactive({
  title: '',
  content: '',
  city: '',
  locationTag: '',
  images: '',
  isLocalAuth: false
})

// 编辑草稿：加载已有内容
onMounted(() => {
  if (draftId.value) {
    api.getPost(draftId.value)
      .then(res => {
        const p = res.data
        form.title = p.title || ''
        form.content = p.content || ''
        form.city = p.city || ''
        form.locationTag = p.locationTag || ''
        form.isLocalAuth = !!p.isLocalAuth
        uploadedImages.value = splitImages(p.images)
      })
      .catch(e => {
        ElMessage.error(e.message)
        // 加载失败（草稿不存在/无权限等）时退回新建模式，避免停留在既无法编辑也无法覆盖保存的死状态
        draftId.value = null
        isEditing.value = false
        router.replace({ path: '/post/new' })
      })
  }
})

// 上传前校验
function beforeUpload(file) {
  if (!file.type || !file.type.startsWith('image/')) {
    ElMessage.warning('仅支持图片文件')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('单张图片不能超过 10MB')
    return false
  }
  if (uploadedImages.value.length >= MAX) {
    ElMessage.warning(`最多上传 ${MAX} 张图片`)
    return false
  }
  return true
}

// 自定义上传：调用后端接口，拿到 URL 后加入列表
function doUpload({ file }) {
  uploading.value = true
  api.uploadImage(file)
    .then(res => {
      const url = res.data
      if (!url) return ElMessage.error('上传返回异常，请重试')
      if (uploadedImages.value.length >= MAX) return ElMessage.warning(`最多上传 ${MAX} 张图片`)
      uploadedImages.value.push(url)
      ElMessage.success('图片上传成功')
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { uploading.value = false })
}

function removeUpload(i) {
  uploadedImages.value.splice(i, 1)
}

// 合并本地上传图片 + 手填链接，去重
function collectImages() {
  const manual = (form.images || '').split(',').map(s => s.trim()).filter(Boolean)
  return [...new Set([...uploadedImages.value, ...manual])]
}

function submit() {
  doSubmit(0)
}

function saveDraft() {
  doSubmit(1)
}

function doSubmit(draft) {
  if (!form.content.trim()) return ElMessage.warning('请输入正文内容')
  const images = collectImages()
  if (images.length > MAX) return ElMessage.warning(`最多上传 ${MAX} 张图片，请删减后再操作`)
  loading.value = true
  draftLoading.value = !!draft
  api.publishPost({
    id: draftId.value || null,
    draft,
    title: form.title,
    content: form.content,
    city: form.city,
    locationTag: form.locationTag,
    images: images.join(','),
    isLocalAuth: form.isLocalAuth ? 1 : 0
  })
    .then(res => {
      if (draft) {
        ElMessage.success('草稿已保存')
        if (res.data && res.data.id) {
          draftId.value = res.data.id
          isEditing.value = true
        }
      } else {
        ElMessage.success('发布成功，帖子已提交审核，管理员审核通过后将展示在社区')
        router.push(`/post/${res.data.id}`)
      }
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => {
      loading.value = false
      draftLoading.value = false
    })
}
</script>

<style scoped>
.head-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.actions { display: flex; justify-content: flex-end; gap: 10px; }
.uploader { display: flex; flex-wrap: wrap; gap: 10px; }
.thumb {
  position: relative;
  width: 96px; height: 96px;
  border-radius: 8px; overflow: hidden;
  border: 1px solid #e4e4e0;
}
.thumb img { width: 100%; height: 100%; object-fit: cover; display: block; }
.thumb-del {
  position: absolute; top: 4px; right: 4px;
  width: 20px; height: 20px;
  display: flex; align-items: center; justify-content: center;
  background: rgba(0, 0, 0, 0.55); color: #fff;
  border-radius: 50%; cursor: pointer; font-size: 12px;
}
.thumb-del:hover { background: rgba(0, 0, 0, 0.78); }
.upload-trigger :deep(.el-upload) { display: block; }
.upload-plus {
  width: 96px; height: 96px;
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px;
  border: 1px dashed #c0c0bc; border-radius: 8px;
  color: #068fa5; font-size: 13px; cursor: pointer;
  transition: border-color 0.15s, color 0.15s;
}
.upload-plus:hover { border-color: #068fa5; }
.upload-plus .el-icon { font-size: 22px; }
.tip { font-size: 12px; line-height: 1.6; }
</style>
