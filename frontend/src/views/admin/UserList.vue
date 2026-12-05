<template>
  <div>
    <div class="toolbar">
      <div class="left">
        <h3 style="margin:0"><el-icon style="margin-right:6px"><UserFilled /></el-icon>用户管理</h3>
        <el-tag size="small" effect="plain">共 {{ total }} 位用户</el-tag>
      </div>
      <div class="right">
        <el-input v-model="keyword" placeholder="搜索昵称或手机号" style="width: 220px" clearable @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" @click="search">搜索</el-button>
        <el-button @click="load"><el-icon><Refresh /></el-icon> 刷新</el-button>
      </div>
    </div>

    <el-card shadow="never" style="border-radius: 14px">
      <el-table :data="users" stripe v-loading="loading" style="width: 100%" :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="65" align="center" />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="city" label="城市" width="90" align="center">
          <template #default="{ row }">{{ row.city || '-' }}</template>
        </el-table-column>
        <el-table-column prop="bio" label="简介" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.bio || '-' }}</template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.role === 1" type="danger" size="small">管理员</el-tag>
            <el-tag v-else type="info" size="small">用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="150" align="center" />
      </el-table>
      <el-empty v-if="!users.length && !loading" description="暂无用户数据" />
      <div class="pager" v-if="total > 0">
        <el-pagination
          layout="total, prev, pager, next, sizes"
          :total="total"
          :current-page="page"
          :page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="onPage"
          @size-change="onSize"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api/index.js'

const users = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')

function load() {
  loading.value = true
  api.adminUserList(page.value, pageSize.value, keyword.value || null)
    .then(res => {
      users.value = (res.data && res.data.list) || []
      total.value = (res.data && res.data.total) || 0
    })
    .catch(e => ElMessage.error(e.message))
    .finally(() => { loading.value = false })
}

function search() { page.value = 1; load() }
function onPage(p) { page.value = p; load() }
function onSize(s) { pageSize.value = s; page.value = 1; load() }

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; gap: 12px; flex-wrap: wrap; }
.left { display: flex; align-items: center; gap: 12px; }
.right { display: flex; gap: 10px; align-items: center; }
.pager { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
