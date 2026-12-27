<template>
  <div class="admin-page">
    <div class="toolbar">
      <h1 class="page-title" style="margin:0">用户管理</h1>
      <div class="tools">
        <el-input v-model="keyword" placeholder="搜索用户名/昵称" clearable style="width:200px" @keyup.enter="load(1)" />
        <el-select v-model="role" placeholder="全部角色" clearable style="width:130px" @change="load(1)">
          <el-option label="爱好者" :value="1" />
          <el-option label="考据撰稿人" :value="2" />
          <el-option label="管理员" :value="3" />
        </el-select>
        <el-button type="primary" @click="load(1)">查询</el-button>
      </div>
    </div>
    <div class="paper-card">
      <el-table :data="users" style="width:100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="realName" label="昵称" width="120" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag size="small" :type="{ 1: 'info', 2: 'warning', 3: 'danger' }[row.role]">{{ { 1: '爱好者', 2: '撰稿人', 3: '管理员' }[row.role] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="bio" label="简介" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '封禁' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.role !== 2" size="small" type="warning" plain @click="setRole(row, 2)">设为撰稿人</el-button>
            <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'" plain @click="toggleStatus(row)">
              {{ row.status === 1 ? '封禁' : '解封' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination class="pager" background layout="prev, pager, next, total" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../api'

const users = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const role = ref(null)

async function load(p) {
  page.value = p
  const params = { page: p, size }
  if (keyword.value) params.keyword = keyword.value
  if (role.value) params.role = role.value
  const data = await api.get('/admin/users', { params })
  users.value = data.records
  total.value = data.total
}

async function toggleStatus(row) {
  await api.put(`/admin/users/${row.id}/status`, null, { params: { status: row.status === 1 ? 0 : 1 } })
  ElMessage.success('操作成功')
  load(page.value)
}

async function setRole(row, r) {
  await api.put(`/admin/users/${row.id}/role`, null, { params: { role: r } })
  ElMessage.success('已设为考据撰稿人')
  load(page.value)
}

onMounted(() => load(1))
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }
.tools { display: flex; gap: 10px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
