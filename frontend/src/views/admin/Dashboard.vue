<template>
  <div class="admin-page" v-loading="loading">
    <h1 class="page-title" style="margin-top:0">平台数据看板</h1>
    <div class="kpi-grid">
      <div class="paper-card kpi" v-for="k in kpis" :key="k.label">
        <div class="kpi-num">{{ k.value }}</div>
        <div class="kpi-label">{{ k.label }}</div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="paper-card">
        <h3 class="card-title">朝代档案分布</h3>
        <div ref="dynastyEl" class="chart-box"></div>
      </div>
      <div class="paper-card">
        <h3 class="card-title">事件分类构成</h3>
        <div ref="categoryEl" class="chart-box"></div>
      </div>
    </div>
    <div class="chart-grid">
      <div class="paper-card">
        <h3 class="card-title">链上存证趋势</h3>
        <div ref="trendEl" class="chart-box"></div>
      </div>
      <div class="paper-card">
        <h3 class="card-title">热门事件 TOP10</h3>
        <div ref="hotEl" class="chart-box"></div>
      </div>
    </div>

    <div class="paper-card" style="margin-top:18px">
      <h3 class="card-title">最近链上存证</h3>
      <el-table :data="recentChains" size="small" style="width:100%">
        <el-table-column label="业务" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.bizType === 'MATERIAL' ? 'warning' : 'success'">{{ row.bizType === 'MATERIAL' ? '史料' : '观点' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="业务ID" prop="bizId" width="80" />
        <el-table-column prop="txHash" label="交易哈希" min-width="250">
          <template #default="{ row }"><span class="hash-text">{{ row.txHash }}</span></template>
        </el-table-column>
        <el-table-column prop="blockNumber" label="区块" width="100" />
        <el-table-column prop="chainTime" label="时间" width="160" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import api from '../../api'

const loading = ref(true)
const kpis = ref([])
const recentChains = ref([])
const dynastyEl = ref(null)
const categoryEl = ref(null)
const trendEl = ref(null)
const hotEl = ref(null)
let charts = []

function render(el, opt) {
  if (!el) return
  const c = echarts.init(el)
  c.setOption(opt)
  charts.push(c)
}

onMounted(async () => {
  loading.value = true
  try {
    const data = await api.get('/admin/overview')
    kpis.value = [
      { label: '历史事件', value: data.eventCount },
      { label: '史料档案', value: data.materialCount },
      { label: '考据观点', value: data.claimCount },
      { label: '链上存证', value: data.chainCount },
      { label: '观点上链率', value: data.chainRate + '%' },
      { label: '待审史料', value: data.pendingMaterials },
      { label: '待处理举报', value: data.pendingReports },
      { label: '注册用户', value: data.userCount }
    ]
    recentChains.value = data.recentChains
    await nextTick()
    render(dynastyEl.value, {
      tooltip: {}, grid: { left: 45, right: 20, top: 15, bottom: 45 },
      xAxis: { type: 'category', data: data.dynasty.map(d => d.name), axisLabel: { rotate: 35, interval: 0, color: '#6b5638' }, axisLine: { lineStyle: { color: '#c9b58a' } } },
      yAxis: { type: 'value', splitLine: { lineStyle: { color: '#efe5cf' } }, axisLabel: { color: '#6b5638' } },
      series: [{ type: 'bar', data: data.dynasty.map(d => d.value), barWidth: 20, itemStyle: { borderRadius: [6, 6, 0, 0], color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#c9a227' }, { offset: 1, color: '#7a4a21' }]) } }]
    })
    render(categoryEl.value, {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, textStyle: { color: '#6b5638' } },
      series: [{ type: 'pie', roseType: 'radius', radius: ['20%', '68%'], itemStyle: { borderRadius: 6, borderColor: '#fffdf6', borderWidth: 2 }, label: { color: '#6b5638' }, data: data.category.map(c => ({ name: c.name, value: c.value })) }]
    })
    render(trendEl.value, {
      tooltip: { trigger: 'axis' }, grid: { left: 45, right: 20, top: 15, bottom: 30 },
      xAxis: { type: 'category', data: data.chainTrend.map(t => t.name), axisLabel: { color: '#6b5638' }, axisLine: { lineStyle: { color: '#c9b58a' } } },
      yAxis: { type: 'value', splitLine: { lineStyle: { color: '#efe5cf' } }, axisLabel: { color: '#6b5638' } },
      series: [{ type: 'line', smooth: true, data: data.chainTrend.map(t => t.value), lineStyle: { color: '#8c2f2f', width: 3 }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(140,47,47,.22)' }, { offset: 1, color: 'rgba(140,47,47,0)' }]) }, itemStyle: { color: '#8c2f2f' } }]
    })
    render(hotEl.value, {
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, grid: { left: 130, right: 30, top: 15, bottom: 30 },
      xAxis: { type: 'value', splitLine: { lineStyle: { color: '#efe5cf' } }, axisLabel: { color: '#6b5638' } },
      yAxis: { type: 'category', data: data.hotEvents.map(h => h.title).reverse(), axisLabel: { color: '#6b5638' }, axisLine: { lineStyle: { color: '#c9b58a' } } },
      series: [{ type: 'bar', data: data.hotEvents.map(h => h.value).reverse(), barWidth: 14, itemStyle: { borderRadius: [0, 6, 6, 0], color: '#7a4a21' } }]
    })
  } finally { loading.value = false }
})

function onResize() { charts.forEach(c => c.resize()) }
onMounted(() => window.addEventListener('resize', onResize))
onUnmounted(() => { window.removeEventListener('resize', onResize); charts.forEach(c => c.dispose()); charts = [] })
</script>

<style scoped>
.kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 14px; margin-bottom: 18px; }
.kpi { text-align: center; padding: 16px 10px; }
.kpi-num { font-size: 30px; font-weight: 800; color: var(--brown-deep); }
.kpi-label { color: var(--ink-light); font-size: 13px; margin-top: 4px; }
.chart-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; margin-top: 18px; }
.card-title { margin: 0 0 12px; font-size: 16px; color: var(--brown-deep); }
@media (max-width: 900px) { .chart-grid { grid-template-columns: 1fr; } }
</style>
