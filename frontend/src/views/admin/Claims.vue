<template>
  <div class="admin-page">
    <div class="toolbar">
      <h1 class="page-title" style="margin:0">观点审核</h1>
      <div class="tools">
        <el-radio-group v-model="status" @change="load(1)">
          <el-radio-button :value="1">已发布</el-radio-button>
          <el-radio-button :value="0">草稿</el-radio-button>
          <el-radio-button :value="2">被驳回</el-radio-button>
          <el-radio-button :value="null">全部</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    <div class="paper-card">
      <el-table :data="claims" style="width:100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column label="观点标题" min-width="240">
          <template #default="{ row }">
            <router-link :to="'/chain/' + row.id" style="color:var(--brown-deep);font-weight:700;text-decoration:none">{{ row.claimTitle }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="claimContent" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="上链" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.chainStatus === 1 ? 'success' : 'info'">{{ row.chainStatus === 1 ? '已上链' : '未上链' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="supportCount" label="支持" width="70" />
        <el-table-column prop="opposeCount" label="反对" width="70" />
        <el-table-column prop="createTime" label="发布时间" width="160" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="danger" plain :disabled="row.status === 2" @click="setStatus(row, 2)">驳回</el-button>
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

const claims = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const status = ref(null)

async function load(p) {
  page.value = p
  const params = { page: p, size }
  if (status.value !== null) params.status = status.value
  const data = await api.get('/admin/claims', { params })
  claims.value = data.records
  total.value = data.total
}

async function setStatus(row, s) {
  await api.put(`/admin/claims/${row.id}/status`, null, { params: { status: s } })
  ElMessage.success('操作成功')
  load(page.value)
}

onMounted(() => load(1))
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
