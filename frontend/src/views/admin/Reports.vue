<template>
  <div class="admin-page">
    <div class="toolbar">
      <h1 class="page-title" style="margin:0">举报处理</h1>
      <div class="tools">
        <el-radio-group v-model="status" @change="load(1)">
          <el-radio-button :value="0">待处理</el-radio-button>
          <el-radio-button :value="1">已处理</el-radio-button>
          <el-radio-button :value="2">已驳回</el-radio-button>
          <el-radio-button :value="null">全部</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    <div class="paper-card">
      <el-table :data="reports" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="对象" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="row.targetType === 'MATERIAL' ? 'warning' : (row.targetType === 'CLAIM' ? 'success' : 'info')">
              {{ { MATERIAL: '史料', CLAIM: '观点', COMMENT: '评论' }[row.targetType] }} #{{ row.targetId }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="举报理由" min-width="220" show-overflow-tooltip />
        <el-table-column prop="createTime" label="举报时间" width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="{ 0: 'danger', 1: 'success', 2: 'info' }[row.status]">{{ { 0: '待处理', 1: '已处理', 2: '已驳回' }[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" plain :disabled="row.status === 1" @click="handle(row, 1)">确认违规</el-button>
            <el-button size="small" type="info" plain :disabled="row.status === 2" @click="handle(row, 2)">驳回举报</el-button>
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

const reports = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(0)

async function load(p) {
  page.value = p
  const params = { page: p, size }
  if (status.value !== null) params.status = status.value
  const data = await api.get('/admin/reports', { params })
  reports.value = data.records
  total.value = data.total
}

async function handle(row, s) {
  await api.put(`/admin/reports/${row.id}/handle`, null, { params: { status: s } })
  ElMessage.success('处理完成')
  load(page.value)
}

onMounted(() => load(1))
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
