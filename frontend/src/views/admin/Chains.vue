<template>
  <div class="admin-page">
    <div class="toolbar">
      <h1 class="page-title" style="margin:0">链上存证记录</h1>
      <el-tag type="success" effect="dark"><el-icon><Link /></el-icon> 全部哈希已固化于区块链</el-tag>
    </div>
    <div class="paper-card">
      <el-table :data="records" style="width:100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="业务" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.bizType === 'MATERIAL' ? 'warning' : 'success'">{{ row.bizType === 'MATERIAL' ? '史料' : '观点' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="bizId" label="业务ID" width="90" />
        <el-table-column prop="contentHash" label="内容哈希" min-width="240">
          <template #default="{ row }"><span class="hash-text">{{ row.contentHash }}</span></template>
        </el-table-column>
        <el-table-column prop="txHash" label="交易哈希" min-width="260">
          <template #default="{ row }"><span class="hash-text">{{ row.txHash }}</span></template>
        </el-table-column>
        <el-table-column prop="blockNumber" label="区块高度" width="110" />
        <el-table-column prop="chainTime" label="上链时间" width="160" />
      </el-table>
      <el-pagination class="pager" background layout="prev, pager, next, total" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../../api'

const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 15

async function load(p) {
  page.value = p
  const data = await api.get('/admin/chain-records', { params: { page: p, size } })
  records.value = data.records
  total.value = data.total
}

onMounted(() => load(1))
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }
.pager { margin-top: 16px; justify-content: flex-end; }
</style>
