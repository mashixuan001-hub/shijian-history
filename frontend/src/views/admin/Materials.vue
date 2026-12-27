<template>
  <div class="admin-page">
    <div class="toolbar">
      <h1 class="page-title" style="margin:0">史料审核</h1>
      <div class="tools">
        <el-radio-group v-model="status" @change="load(1)">
          <el-radio-button :value="1">正常</el-radio-button>
          <el-radio-button :value="2">待审</el-radio-button>
          <el-radio-button :value="3">驳回</el-radio-button>
          <el-radio-button :value="null">全部</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    <div class="paper-card">
      <el-table :data="materials" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="史料标题" min-width="200">
          <template #default="{ row }"><b>{{ row.title }}</b><br /><span style="font-size:12px;color:var(--ink-light)">{{ row.sourceBook || '未著录' }} · {{ row.sourceType }}</span></template>
        </el-table-column>
        <el-table-column prop="contentExcerpt" label="摘录" min-width="220" show-overflow-tooltip />
        <el-table-column label="哈希" width="150">
          <template #default="{ row }"><span class="hash-text">{{ row.fileSha256 ? row.fileSha256.slice(0, 16) + '…' : '—' }}</span></template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" width="160" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="{ 1: 'success', 2: 'warning', 3: 'danger' }[row.status]">{{ { 1: '正常', 2: '待审', 3: '驳回' }[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" plain :disabled="row.status === 1" @click="setStatus(row, 1)">通过</el-button>
            <el-button size="small" type="danger" plain :disabled="row.status === 3" @click="setStatus(row, 3)">驳回</el-button>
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

const materials = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(null)

async function load(p) {
  page.value = p
  const params = { page: p, size }
  if (status.value !== null) params.status = status.value
  const data = await api.get('/admin/materials', { params })
  materials.value = data.records
  total.value = data.total
}

async function setStatus(row, s) {
  await api.put(`/admin/materials/${row.id}/status`, null, { params: { status: s } })
  ElMessage.success('审核完成')
  load(page.value)
}

onMounted(() => load(1))
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
