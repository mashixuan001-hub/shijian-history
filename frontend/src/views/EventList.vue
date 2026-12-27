<template>
  <div class="page">
    <h1 class="page-title">历史事件</h1>
    <p class="page-sub">从史书、笔记、碑刻、考古报告等多方史料出发，重构历史现场</p>

    <div class="filter-bar paper-card">
      <el-input v-model="filters.keyword" placeholder="搜索事件名称 / 概述" clearable style="width:260px" @keyup.enter="load(1)" />
      <el-select v-model="filters.dynasty" placeholder="全部朝代" clearable style="width:150px">
        <el-option v-for="d in dynasties" :key="d" :label="d" :value="d" />
      </el-select>
      <el-select v-model="filters.category" placeholder="全部分类" clearable style="width:150px">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
      <el-button type="primary" @click="load(1)"><el-icon><Search /></el-icon>&nbsp;查询</el-button>
    </div>

    <div v-loading="loading" class="event-grid">
      <router-link v-for="e in events" :key="e.id" :to="'/events/' + e.id" class="paper-card hoverable event-card">
        <div class="event-top">
          <span class="dynasty-tag">{{ e.dynasty }}</span>
          <span class="event-views"><el-icon><View /></el-icon> {{ e.viewCount }}</span>
        </div>
        <div class="event-title">{{ e.title }}</div>
        <div class="event-meta">
          <el-tag size="small" effect="plain" type="warning">{{ e.category }}</el-tag>
          <span class="event-time">{{ e.startYear || '?' }} — {{ e.endYear || '?' }}</span>
        </div>
        <p class="event-summary">{{ e.summary }}</p>
        <div class="event-foot">
          <span class="event-loc"><el-icon><Location /></el-icon> {{ e.location || '未详' }}</span>
          <span class="event-arrow">查阅 →</span>
        </div>
      </router-link>
    </div>

    <div class="pager">
      <el-pagination background layout="prev, pager, next, total" :total="total" :page-size="filters.size" v-model:current-page="filters.page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const events = ref([])
const total = ref(0)
const loading = ref(false)
const filters = ref({ page: 1, size: 9, keyword: '', dynasty: '', category: '' })
const dynasties = ['唐', '宋', '明', '清', '东汉', '东晋', '西晋', '南朝梁', '隋', '东汉末', '近代']
const categories = ['政治', '军事', '经济', '文化', '外交', '史学', '民生', '工程', '治世', '改革', '战役', '起义', '革命', '运动', '统一', '集权', '政变', '战乱', '叛乱', '亡国', '战争', '内乱', '改朝换代', '抗敌', '禁烟', '航海', '盟约', '保卫', '战斗', '治世']

async function load(page) {
  filters.value.page = page
  loading.value = true
  try {
    const params = { page: filters.value.page, size: filters.value.size }
    if (filters.value.keyword) params.keyword = filters.value.keyword
    if (filters.value.dynasty) params.dynasty = filters.value.dynasty
    if (filters.value.category) params.category = filters.value.category
    const data = await api.get('/events', { params })
    events.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

onMounted(() => load(1))
</script>

<style scoped>
.filter-bar { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; margin-bottom: 24px; }
.event-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 18px; min-height: 200px; }
.event-card { text-decoration: none; color: inherit; display: block; }
.event-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.event-views { display: inline-flex; align-items: center; gap: 3px; color: var(--ink-light); font-size: 13px; }
.event-title { font-size: 20px; font-weight: 700; color: var(--brown-deep); margin-bottom: 10px; }
.event-meta { display: flex; align-items: center; gap: 10px; margin-bottom: 10px; }
.event-time { color: var(--ink-light); font-size: 13px; }
.event-summary {
  color: var(--ink-light); font-size: 14px; line-height: 1.8; margin: 0 0 14px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.event-foot { display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #e5d5b0; padding-top: 12px; }
.event-loc { display: inline-flex; align-items: center; gap: 3px; color: var(--ink-light); font-size: 13px; }
.event-arrow { color: var(--gold); font-size: 13px; }
.pager { display: flex; justify-content: center; margin-top: 30px; }
</style>
