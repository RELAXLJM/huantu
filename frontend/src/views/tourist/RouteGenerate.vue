<template>
  <div class="page">
    <div class="ht-card" style="max-width: 620px; margin: 0 auto">
      <h2 class="section-title"><el-icon><MagicStick /></el-icon> AI 路线规划</h2>
      <p class="muted" style="margin-top:-8px">填写目的地与偏好，自动生成多日行程</p>
      <el-form label-position="top">
        <el-form-item label="目的地" required>
          <el-input v-model="form.destination" placeholder="如：广州、成都" size="large" clearable />
        </el-form-item>
        <el-form-item label="游玩天数">
          <el-slider v-model="form.days" :min="1" :max="5" show-stops style="width: 100%" />
          <span class="muted">{{ form.days }} 天</span>
        </el-form-item>
        <el-form-item label="同行人">
          <el-select v-model="form.companionType" placeholder="请选择" clearable style="width: 100%" size="large">
            <el-option label="独自" value="solo" />
            <el-option label="情侣" value="couple" />
            <el-option label="家庭" value="family" />
            <el-option label="长辈" value="elderly" />
            <el-option label="带宠物" value="pet" />
          </el-select>
        </el-form-item>
        <el-form-item label="每日预算（元）">
          <div style="display: flex; gap: 12px; width: 100%">
            <el-input-number v-model="form.budgetMin" :min="0" placeholder="最低" style="flex: 1" />
            <el-input-number v-model="form.budgetMax" :min="0" placeholder="最高" style="flex: 1" />
          </div>
        </el-form-item>
        <el-form-item label="偏好标签（逗号分隔）">
          <el-input v-model="form.preference" placeholder="如：自然,美食,夜景" size="large" clearable />
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="submit">
          生成路线
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  destination: '',
  days: 2,
  companionType: '',
  budgetMin: undefined,
  budgetMax: undefined,
  preference: ''
})

function submit() {
  if (!form.destination.trim()) return ElMessage.warning('请输入目的地')
  loading.value = true
  api.generateRoute({
    destination: form.destination,
    days: form.days,
    companionType: form.companionType || null,
    budgetMin: form.budgetMin,
    budgetMax: form.budgetMax,
    preference: form.preference || null
  })
    .then(res => {
      ElMessage.success('路线生成成功')
      router.push(`/route/${res.data.id}`)
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}
</script>
