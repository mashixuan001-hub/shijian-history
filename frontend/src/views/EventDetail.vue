<template>
  <div class="page" v-loading="loading">
    <template v-if="event">
      <el-page-header @back="$router.back()" :content="event.title" class="page-header" />
      <div class="detail-head">
        <div class="detail-title-row">
          <h1 class="page-title" style="margin:10px 0 0">{{ event.title }}</h1>
          <span class="dynasty-tag" style="align-self:center">{{ event.dynasty }}</span>
        </div>
        <p class="page-sub">{{ event.startYear }} — {{ event.endYear }} · {{ event.location || '地点未详' }} · 浏览 {{ event.viewCount }}</p>
        <p class="detail-summary">{{ event.summary }}</p>
      </div>

      <el-tabs v-model="tab" class="detail-tabs">
        <!-- 史料 -->
        <el-tab-pane label="多方史料" name="materials">
          <div class="material-grid" v-if="materials.length">
            <div class="paper-card hoverable mat-card" v-for="m in materials" :key="m.id">
              <div class="mat-top">
                <span class="dynasty-tag">{{ m.sourceType }}</span>
                <el-tag v-if="m.fileSha256" size="small" type="success" effect="plain" style="border:none">
                  <el-icon><Link /></el-icon> 已存证
                </el-tag>
              </div>
              <div class="mat-title">{{ m.title }}</div>
              <div class="mat-source">出处：{{ m.sourceBook || '未著录' }}<template v-if="m.author"> · {{ m.author }}</template></div>
              <p class="mat-excerpt">{{ m.contentExcerpt }}</p>
              <div class="mat-foot">
                <span class="hash-text">{{ m.fileSha256 ? m.fileSha256.slice(0, 16) + '…' : '未计算哈希' }}</span>
                <el-button size="small" text type="primary" @click.prevent="goMaterial(m)">查看存证 →</el-button>
              </div>
            </div>
          </div>
          <el-empty v-else description="该事件暂无史料，欢迎上传" />
        </el-tab-pane>

        <!-- 考据观点 -->
        <el-tab-pane name="claims">
          <div class="claim-list" v-if="claims.length">
            <div class="paper-card claim-card" v-for="c in claims" :key="c.id">
              <div class="claim-head">
                <router-link :to="'/chain/' + c.id" class="claim-title">
                  {{ c.claimTitle }}
                  <el-tag v-if="c.chainStatus === 1" size="small" type="success" effect="dark" style="margin-left:8px">
                    <el-icon><Link /></el-icon> 链上固化
                  </el-tag>
                </router-link>
                <span class="claim-score">
                  <el-icon style="color:#8c2f2f"><CaretTop /></el-icon> {{ c.supportCount }}
                  <el-icon style="color:#3f6b4a;margin-left:8px"><CaretBottom /></el-icon> {{ c.opposeCount }}
                </span>
              </div>
              <p class="claim-summary">{{ c.claimContent }}</p>
              <div class="claim-foot">
                <span class="claim-time">{{ c.createTime }}</span>
                <router-link :to="'/chain/' + c.id" class="event-arrow">查看证据链 →</router-link>
              </div>
            </div>
          </div>
          <el-empty v-else description="该事件暂无考据观点" />
        </el-tab-pane>

        <!-- 事件背景 -->
        <el-tab-pane label="历史背景" name="background">
          <div class="paper-card bg-card">
            <h3>事件概述</h3>
            <p>{{ event.summary }}</p>
            <h3>历史背景</h3>
            <p>{{ event.background }}</p>
          </div>
        </el-tab-pane>
      </el-tabs>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'

const route = useRoute()
const router = useRouter()
const event = ref(null)
const materials = ref([])
const claims = ref([])
const tab = ref('materials')
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const data = await api.get('/events/' + route.params.id)
    event.value = data.event
    materials.value = data.materials
    claims.value = data.claims
  } finally { loading.value = false }
}

function goMaterial(m) {
  router.push('/events/' + route.params.id + '?mat=' + m.id)
  tab.value = 'materials'
}

onMounted(load)
</script>

<style scoped>
.page-header { margin-bottom: 8px; }
.detail-head { margin-bottom: 8px; }
.detail-title-row { display: flex; gap: 14px; align-items: flex-start; }
.detail-summary { font-size: 16px; line-height: 2; color: var(--ink); background: var(--paper-deep); border-left: 4px solid var(--gold); padding: 14px 18px; border-radius: 6px; }
.detail-tabs { margin-top: 12px; }
.material-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 16px; }
.mat-card { display: flex; flex-direction: column; }
.mat-top { display: flex; justify-content: space-between; margin-bottom: 10px; }
.mat-title { font-size: 17px; font-weight: 700; color: var(--brown-deep); margin-bottom: 6px; }
.mat-source { color: var(--gold); font-size: 13px; margin-bottom: 10px; }
.mat-excerpt {
  color: var(--ink-light); font-size: 13px; line-height: 1.8; flex: 1;
  display: -webkit-box; -webkit-line-clamp: 4; -webkit-box-orient: vertical; overflow: hidden; margin: 0 0 12px;
}
.mat-foot { display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #e5d5b0; padding-top: 10px; }
.claim-card { margin-bottom: 16px; }
.claim-head { display: flex; justify-content: space-between; align-items: center; gap: 12px; }
.claim-title { font-size: 17px; font-weight: 700; color: var(--brown-deep); text-decoration: none; }
.claim-title:hover { color: var(--brown); }
.claim-score { white-space: nowrap; color: var(--ink-light); font-size: 14px; display: inline-flex; align-items: center; }
.claim-summary {
  color: var(--ink-light); font-size: 14px; line-height: 1.9; margin: 12px 0;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.claim-foot { display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #e5d5b0; padding-top: 10px; }
.claim-time { color: #a89a80; font-size: 13px; }
.event-arrow { color: var(--gold); font-size: 13px; text-decoration: none; }
.bg-card h3 { color: var(--brown-deep); letter-spacing: 1px; }
.bg-card p { line-height: 2.1; color: var(--ink); }
</style>
