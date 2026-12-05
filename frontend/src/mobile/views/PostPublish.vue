<template>
  <div class="publish">
    <van-nav-bar :title="isEditing ? '编辑草稿' : '发布游记'" left-arrow @click-left="router.back()" />

    <div class="form-box">
      <van-form @submit="submit">
        <van-cell-group inset>
          <van-field v-model="form.title" label="标题" placeholder="给这篇游记起个标题（可选）" maxlength="200" />
          <van-field
            v-model="form.content"
            label="正文"
            type="textarea"
            rows="6"
            autosize
            maxlength="2000"
            show-word-limit
            placeholder="分享你的旅行故事、攻略、美食推荐…"
            :rules="[{ required: true, message: '请输入正文内容' }]"
          />
          <van-field v-model="form.city" label="城市" placeholder="如：广州（可选）" />
          <van-field v-model="form.locationTag" label="位置标签" placeholder="如：北京路步行街（可选）" />
        </van-cell-group>

        <div class="upload-title">上传图片（最多 9 张）</div>
        <van-uploader
          v-model="fileList"
          multiple
          :max-count="9"
          :after-read="afterRead"
          @delete="onDelete"
          accept="image/*"
        />

        <div class="btn-row">
          <van-button round block :loading="draftLoading" @click="saveDraft">存草稿</van-button>
          <van-button round block type="primary" native-type="submit" :loading="loading">发布</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../../api/index.js'
import { splitImages, resolveImageUrl } from '../../utils/format.js'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const draftLoading = ref(false)
const uploading = ref(false)

const draftId = ref(route.query.id ? Number(route.query.id) : null)
const isEditing = ref(!!draftId.value)

const fileList = ref([])       // 预览用（url 已重写）
const uploadedImages = ref([]) // 提交用（后端原始 url）

const form = reactive({ title: '', content: '', city: '', locationTag: '' })

onMounted(() => {
  if (draftId.value) {
    api.getPost(draftId.value)
      .then((res) => {
        const p = res.data
        form.title = p.title || ''
        form.content = p.content || ''
        form.city = p.city || ''
        form.locationTag = p.locationTag || ''
        const urls = splitImages(p.images)
        uploadedImages.value = urls
        fileList.value = urls.map((u) => ({ url: resolveImageUrl(u) }))
      })
      .catch(() => {
        draftId.value = null
        isEditing.value = false
        router.replace({ path: '/post/new' })
      })
  }
})

function afterRead(item) {
  uploading.value = true
  api.uploadImage(item.file)
    .then((res) => {
      const url = res.data
      if (!url) return showToast('上传返回异常')
      if (uploadedImages.value.length >= 9) return showToast('最多上传 9 张图片')
      uploadedImages.value.push(url)
      fileList.value.push({ url: resolveImageUrl(url) })
    })
    .catch((e) => showToast(e.message))
    .finally(() => { uploading.value = false })
}

function onDelete(file, index) {
  uploadedImages.value.splice(index, 1)
}

function doSubmit(draft) {
  if (!form.content.trim()) return showToast('请输入正文内容')
  const images = uploadedImages.value.join(',')
  if (draft) draftLoading.value = true
  else loading.value = true

  api.publishPost({
    id: draftId.value || null,
    draft,
    title: form.title,
    content: form.content,
    city: form.city,
    locationTag: form.locationTag,
    images
  })
    .then((res) => {
      if (draft) {
        showToast('草稿已保存')
        if (res.data && res.data.id) {
          draftId.value = res.data.id
          isEditing.value = true
        }
      } else {
        showToast('发布成功，审核通过后将展示在社区')
        router.replace(`/post/${res.data.id}`)
      }
    })
    .catch((e) => showToast(e.message))
    .finally(() => { loading.value = false; draftLoading.value = false })
}

function submit() { doSubmit(0) }
function saveDraft() { doSubmit(1) }
</script>

<style scoped>
.publish { min-height: 100vh; }
.form-box { padding: 8px 12px 40px; }
.upload-title { font-size: 14px; color: #666; margin: 14px 4px 8px; }
.btn-row { display: flex; gap: 12px; margin-top: 20px; padding: 0 4px; }
</style>
