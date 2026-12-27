<template>
  <div class="home">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-seal">考据 · 存证 · 求真</div>
        <h1 class="hero-title">让每一份史料，<br />都有链上铁证</h1>
        <p class="hero-desc">面向历史爱好者的多方考据归档平台。上传古籍拓片、老照片、碑刻影像，
          关键哈希写入区块链存证；考据人发布观点、互相引证，形成可追溯的证据链。</p>
        <div class="hero-actions">
          <router-link to="/events"><el-button type="primary" size="large" round>浏览历史事件</el-button></router-link>
          <router-link to="/verify"><el-button size="large" round plain style="color:#f3e9d2;border-color:rgba(243,233,210,.5)">档案核验工具</el-button></router-link>
        </div>
        <div class="hero-stats">
          <div class="hs-item" v-for="s in heroStats" :key="s.label">
            <div class="hs-num">{{ s.value }}</div>
            <div class="hs-label">{{ s.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <div class="page">
      <!-- 概览卡片 -->
      <h2 class="section-title">平台概览</h2>
      <div class="overview-grid">
        <div class="paper-card hoverable ov-card" v-for="c in overviewCards" :key="c.label">
          <div class="ov-icon" :style="{ background: c.bg, color: c.color }">
            <el-icon :size="22"><component :is="c.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-num">{{ c.value }}</div>
            <div class="ov-label">{{ c.label }}</div>
          </div>
        </div>
      </div>

      <!-- 图表区 -->
      <div class="chart-grid">
        <div class="paper-card">
          <h3 class="card-title">各朝代档案数量</h3>
          <div ref="dynastyChart" class="chart-box"></div>
        </div>
        <div class="paper-card">
          <h3 class="card-title">史料类型分布</h3>
          <div ref="typeChart" class="chart-box"></div>
        </div>
      </div>
      <div class="chart-grid">
        <div class="paper-card">
          <h3 class="card-title">链上存证趋势（按月）</h3>
          <div ref="trendChart" class="chart-box"></div>
        </div>
        <div class="paper-card">
          <h3 class="card-title">事件分类构成</h3>
          <div ref="categoryChart" class="chart-box"></div>
        </div>
      </div>

      <!-- 热门事件 -->
      <div class="section-head">
        <h2 class="section-title">热门考据事件</h2>
        <router-link to="/events" class="more-link">全部事件 →</router-link>
      </div>
      <div class="event-grid">
        <router-link v-for="e in hotEvents" :key="e.id" :to="'/events/' + e.id" class="paper-card hoverable event-card">
          <div class="event-top">
            <span class="dynasty-tag">{{ e.dynasty }}</span>
            <span class="event-views"><el-icon><View /></el-icon> {{ e.value }}</span>
          </div>
          <div class="event-title">{{ e.title }}</div>
          <div class="event-foot">
            <span class="seal">考据中</span>
            <span class="event-arrow">查阅 →</span>
          </div>
        </router-link>
      </div>

      <!-- 最近存证 -->
      <div class="section-head">
        <h2 class="section-title">最近链上存证</h2>
        <span class="more-link"><el-icon><Link /></el-icon> 哈希实时上链</span>
      </div>
      <div class="paper-card">
        <el-table :data="recentChains" style="width:100%">
          <el-table-column label="类型" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="row.bizType === 'MATERIAL' ? 'warning' : 'success'">
                {{ row.bizType === 'MATERIAL' ? '史料' : '观点' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="txHash" label="交易哈希" min-width="260">
            <template #default="{ row }"><span class="hash-text">{{ row.txHash }}</span></template>
          </el-table-column>
          <el-table-column prop="blockNumber" label="区块高度" width="110" />
          <el-table-column prop="chainTime" label="上链时间" width="170" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import api from '../api'

const heroStats = ref([{ label: '历史事件', value: '—' }, { label: '史料档案', value: '—' }, { label: '考据观点', value: '—' }, { label: '链上存证', value: '—' }])
const overviewCards = ref([])
const hotEvents = ref([])
const recentChains = ref([])

const dynastyChart = ref(null)
const typeChart = ref(null)
const trendChart = ref(null)
const categoryChart = ref(null)
let charts = []

function makeChart(el, option) {
  if (!el) return
  const c = echarts.init(el)
  c.setOption(option)
  charts.push(c)
}

async function load() {
  const overview = await api.get('/stats/overview')
  heroStats.value = [
    { label: '历史事件', value: overview.eventCount },
    { label: '史料档案', value: overview.materialCount },
    { label: '考据观点', value: overview.claimCount },
    { label: '链上存证', value: overview.chainCount }
  ]
  overviewCards.value = [
    { label: '历史事件', value: overview.eventCount, icon: 'Collection', bg: '#f2e5c9', color: '#8a5a2e' },
    { label: '史料档案', value: overview.materialCount, icon: 'Document', bg: '#e3e8d8', color: '#3f6b4a' },
    { label: '考据观点', value: overview.claimCount, icon: 'EditPen', bg: '#f3ddd8', color: '#8c2f2f' },
    { label: '链上存证', value: overview.chainCount, icon: 'Link', bg: '#e8e2f0', color: '#5a4a7a' },
    { label: '累计核验', value: overview.verifyCount, icon: 'Search', bg: '#dceaf0', color: '#2f5f7a' },
    { label: '注册用户', value: overview.userCount, icon: 'User', bg: '#f0e8d6', color: '#7a5a1f' }
  ]
  const dynasty = await api.get('/stats/dynasty')
  makeChart(dynastyChart.value, {
    tooltip: {},
    grid: { left: 50, right: 20, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: dynasty.map(d => d.name), axisLabel: { interval: 0, rotate: 35, color: '#6b5638' }, axisLine: { lineStyle: { color: '#c9b58a' } } },
    yAxis: { type: 'value', axisLabel: { color: '#6b5638' }, splitLine: { lineStyle: { color: '#efe5cf' } } },
    series: [{
      type: 'bar', data: dynasty.map(d => d.value), barWidth: 22,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#c9a227' }, { offset: 1, color: '#7a4a21' }])
      }
    }]
  })
  const types = await api.get('/stats/source-type')
  makeChart(typeChart.value, {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { color: '#6b5638' } },
    series: [{
      type: 'pie', radius: ['38%', '66%'], center: ['50%', '46%'],
      itemStyle: { borderRadius: 6, borderColor: '#fffdf6', borderWidth: 2 },
      label: { color: '#6b5638' },
      data: types.map(t => ({ name: t.name, value: t.value }))
    }]
  })
  const trend = await api.get('/stats/chain-trend')
  makeChart(trendChart.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: trend.map(t => t.name), axisLabel: { color: '#6b5638' }, axisLine: { lineStyle: { color: '#c9b58a' } } },
    yAxis: { type: 'value', axisLabel: { color: '#6b5638' }, splitLine: { lineStyle: { color: '#efe5cf' } } },
    series: [{
      type: 'line', data: trend.map(t => t.value), smooth: true, symbolSize: 8,
      lineStyle: { color: '#8c2f2f', width: 3 },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(140,47,47,.25)' }, { offset: 1, color: 'rgba(140,47,47,0)' }]) },
      itemStyle: { color: '#8c2f2f' }
    }]
  })
  const category = await api.get('/stats/category')
  makeChart(categoryChart.value, {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { color: '#6b5638' } },
    series: [{
      type: 'pie', roseType: 'radius', radius: ['20%', '70%'], center: ['50%', '46%'],
      itemStyle: { borderRadius: 6, borderColor: '#fffdf6', borderWidth: 2 },
      label: { color: '#6b5638' },
      data: category.map(c => ({ name: c.name, value: c.value }))
    }]
  })
  hotEvents.value = await api.get('/stats/hot-events')
  recentChains.value = await api.get('/stats/recent-chains')
}

function onResize() { charts.forEach(c => c.resize()) }

onMounted(async () => {
  await load()
  window.addEventListener('resize', onResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped>
.hero-seal {
  display: inline-block; border: 1px solid rgba(217,180,92,.6); color: var(--gold-light);
  padding: 5px 16px; border-radius: 4px; letter-spacing: 6px; font-size: 13px; margin-bottom: 18px;
}
.hero-title { font-size: 52px; line-height: 1.25; margin: 0 0 18px; letter-spacing: 4px; color: #f7edda; }
.hero-desc { max-width: 620px; color: #cfbb94; font-size: 16px; line-height: 1.9; margin: 0 0 28px; }
.hero-actions { display: flex; gap: 14px; margin-bottom: 40px; }
.hero-stats { display: flex; gap: 44px; flex-wrap: wrap; border-top: 1px solid rgba(217,180,92,.25); padding-top: 24px; }
.hs-num { font-size: 34px; font-weight: 800; color: var(--gold-light); }
.hs-label { color: #b99f70; font-size: 13px; letter-spacing: 2px; margin-top: 4px; }

.section-title { font-size: 24px; color: var(--brown-deep); margin: 44px 0 18px; letter-spacing: 2px; position: relative; padding-left: 16px; }
.section-title::before { content: ""; position: absolute; left: 0; top: 4px; bottom: 4px; width: 5px; background: linear-gradient(180deg, var(--gold), var(--brown)); border-radius: 3px; }
.section-head { display: flex; align-items: center; justify-content: space-between; }
.section-head .section-title { margin-bottom: 18px; }
.more-link { color: var(--brown); font-size: 14px; text-decoration: none; display: inline-flex; align-items: center; gap: 4px; }

.overview-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 16px; }
.ov-card { display: flex; align-items: center; gap: 14px; }
.ov-icon { width: 46px; height: 46px; border-radius: 10px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.ov-label { color: var(--ink-light); font-size: 13px; margin-top: 2px; }

.chart-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; margin-top: 18px; }
.card-title { margin: 0 0 14px; font-size: 16px; color: var(--brown-deep); letter-spacing: 1px; }

.event-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 18px; }
.event-card { text-decoration: none; color: inherit; display: block; }
.event-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.event-views { display: inline-flex; align-items: center; gap: 3px; color: var(--ink-light); font-size: 13px; }
.event-title { font-size: 18px; font-weight: 700; color: var(--brown-deep); margin-bottom: 16px; line-height: 1.5; }
.event-foot { display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #e5d5b0; padding-top: 12px; }
.event-arrow { color: var(--gold); font-size: 13px; }

@media (max-width: 768px) {
  .hero-title { font-size: 34px; }
  .chart-grid { grid-template-columns: 1fr; }
  .hero-stats { gap: 24px; }
}
</style>
