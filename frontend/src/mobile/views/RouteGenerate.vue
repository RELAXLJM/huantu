<template>
  <div class="gen">
    <van-nav-bar title="AI 路线规划" left-arrow @click-left="router.back()" />

    <div class="form-box">
      <van-form @submit="submit">
        <van-cell-group inset>
          <van-field
            v-model="form.destination"
            label="目的地"
            placeholder="如：广州、成都"
            :rules="[{ required: true, message: '请输入目的地' }]"
          />

          <van-field label="游玩天数">
            <template #input>
              <van-stepper v-model="form.days" :min="1" :max="5" />
            </template>
          </van-field>

          <van-field
            v-model="companionText"
            label="同行人"
            placeholder="请选择"
            readonly
            is-link
            @click="showCompanion = true"
          />

          <van-field label="每日预算（元）">
            <template #input>
              <div class="budget">
                <input v-model="form.budgetMin" type="number" placeholder="最低" class="b-input" />
                <span class="b-sep">-</span>
                <input v-model="form.budgetMax" type="number" placeholder="最高" class="b-input" />
              </div>
            </template>
          </van-field>

          <van-field v-model="form.preference" label="偏好标签" placeholder="如：自然,美食,夜景" />
        </van-cell-group>

        <div style="margin: 20px 16px">
          <van-button round block type="primary" native-type="submit" :loading="loading">生成路线</van-button>
        </div>
      </van-form>
    </div>

    <van-popup v-model:show="showCompanion" position="bottom" round>
      <van-picker
        :columns="companionColumns"
        @confirm="onCompanion"
        @cancel="showCompanion = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import api from '../../api/index.js'

const router = useRouter()
const loading = ref(false)
const showCompanion = ref(false)

const companionColumns = [
  { text: '独自', value: 'solo' },
  { text: '情侣', value: 'couple' },
  { text: '家庭', value: 'family' },
  { text: '长辈', value: 'elderly' },
  { text: '带宠物', value: 'pet' }
]

const form = reactive({ destination: '', days: 2, companionType: '', budgetMin: '', budgetMax: '', preference: '' })

const companionText = computed(() => {
  const c = companionColumns.find((x) => x.value === form.companionType)
  return c ? c.text : ''
})

function onCompanion({ selectedOptions }) {
  form.companionType = selectedOptions[0].value
  showCompanion.value = false
}

function submit() {
  if (!form.destination.trim()) return showToast('请输入目的地')
  loading.value = true
  api.generateRoute({
    destination: form.destination,
    days: form.days,
    companionType: form.companionType || null,
    budgetMin: form.budgetMin === '' ? undefined : Number(form.budgetMin),
    budgetMax: form.budgetMax === '' ? undefined : Number(form.budgetMax),
    preference: form.preference || null
  })
    .then((res) => {
      showToast('路线生成成功')
      router.replace(`/route/${res.data.id}`)
    })
    .catch((e) => showToast(e.message))
    .finally(() => { loading.value = false })
}
</script>

<style scoped>
.gen { min-height: 100vh; }
.form-box { padding: 8px 0 40px; }
.budget { display: flex; align-items: center; gap: 8px; width: 100%; }
.b-input { flex: 1; border: none; outline: none; font-size: 14px; text-align: right; min-width: 0; }
.b-sep { color: #999; }
</style>
