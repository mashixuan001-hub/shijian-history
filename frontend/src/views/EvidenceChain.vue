<template>
  <div class="page" v-loading="loading">
    <template v-if="claim">
      <el-page-header @back="$router.back()" :content="'证据链 · ' + claim.claimTitle" class="page-header" />
      <div class="chain-layout">
        <!-- 左侧：证据链图 -->
        <div class="paper-card graph-card">
          <div class="graph-head">
            <h3 class="card-title">证据链可视化</h3>
            <div class="legend">
              <span v-for="(c, i) in categories" :key="c" class="legend-item">
                <i class="legend-dot" :style="{ background: catColors[i] }"></i>{{ c }}
              </span>
            </div>
          </div>
          <div ref="graphEl" class="graph-box"></div>
        </div>

        <!-- 右侧：观点信息 -->
        <div class="side-col">
          <div class="paper-card info-card">
            <div class="info-head">
              <h3 class="card-title">观点信息</h3>
              <el-tag v-if="claim.chainStatus === 1" type="success" effect="dark">
                <el-icon><Link /></el-icon> 已上链
              </el-tag>
              <el-tag v-else type="info">未上链</el-tag>
            </div>
            <p class="info-content">{{ claim.claimContent }}</p>
            <div class="info-meta">
              <p>作者：{{ author?.realName || '未知' }}（{{ roleName }}）</p>
              <p>发布时间：{{ claim.createTime }}</p>
              <p>支持 {{ claim.supportCount }} · 反对 {{ claim.opposeCount }}</p>
            </div>
            <div class="info-actions">
              <el-button size="small" type="primary" plain @click="vote('support')"><el-icon><CaretTop /></el-icon> 支持</el-button>
              <el-button size="small" type="danger" plain @click="vote('oppose')"><el-icon><CaretBottom /></el-icon> 反对</el-button>
              <el-button v-if="claim.chainStatus !== 1" size="small" type="warning" plain @click="doChain" :loading="chaining">
                <el-icon><Link /></el-icon> 提交上链
              </el-button>
            </div>
          </div>

          <div class="paper-card chain-card" v-if="chainInfo">
            <h3 class="card-title">链上存证信息</h3>
            <div class="kv"><span>交易哈希</span><code class="hash-text">{{ chainInfo.txHash }}</code></div>
            <div class="kv"><span>内容哈希</span><code class="hash-text">{{ chainInfo.contentHash }}</code></div>
            <div class="kv"><span>区块高度</span><b>{{ chainInfo.blockNumber }}</b></div>
            <div class="kv"><span>上链时间</span><b>{{ chainInfo.chainTime }}</b></div>
            <div class="kv"><span>链状态</span><el-tag size="small" type="success">已确认</el-tag></div>
          </div>
        </div>
      </div>

      <!-- 证据清单 -->
      <h2 class="section-title">引用证据清单（{{ evidences.length }}）</h2>
      <div class="paper-card">
        <el-table :data="evidences" style="width:100%">
          <el-table-column label="证据性质" width="110">
            <template #default="{ row }">
              <el-tag size="small" :type="row.evidenceType === 1 ? 'success' : (row.evidenceType === 2 ? 'warning' : 'danger')">
                {{ row.evidenceType === 1 ? '直接证据' : (row.evidenceType === 2 ? '间接证据' : '反证') }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="史料" min-width="260">
            <template #default="{ row }">
              <div class="mat-cell">
                <b>{{ row.material.title }}</b>
                <span class="mat-source">{{ row.material.sourceBook }} · {{ row.material.sourceType }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="material.contentExcerpt" label="摘录" min-width="260" show-overflow-tooltip />
          <el-table-column label="哈希" width="180">
            <template #default="{ row }"><span class="hash-text">{{ row.material.fileSha256 ? row.material.fileSha256.slice(0, 18) + '…' : '—' }}</span></template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 评论 -->
      <h2 class="section-title">考据讨论（{{ comments.length }}）</h2>
      <div class="paper-card">
        <div class="comment-form">
          <el-input v-model="commentText" type="textarea" :rows="2" placeholder="发表你的考据意见、补充证据或商榷观点…" />
          <el-button type="primary" :disabled="!commentText.trim()" @click="postComment" style="margin-top:10px">发表评论</el-button>
        </div>
        <el-divider />
        <div v-if="comments.length" class="comment-list">
          <div class="comment-item" v-for="c in comments" :key="c.comment.id">
            <el-avatar :size="34" :src="c.avatar" class="c-avatar">{{ (c.userName || '匿').slice(0,1) }}</el-avatar>
            <div class="c-body">
              <div class="c-head"><b>{{ c.userName }}</b><span class="c-time">{{ c.comment.createTime }}</span></div>
              <p class="c-text">{{ c.comment.content }}</p>
            </div>
          </div>
        </div>
        <el-empty v-else description="还没有讨论，来发表第一条" :image-size="80" />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import api from '../api'

const route = useRoute()
const router = useRouter()
const claim = ref(null)
const author = ref(null)
const evidences = ref([])
const chainInfo = ref(null)
const comments = ref([])
const categories = ref([])
const commentText = ref('')
const loading = ref(true)
const chaining = ref(false)

const catColors = ['#8c2f2f', '#b98a2f', '#2f7a5a', '#c98a2f', '#5a4a7a']
const graphEl = ref(null)
let chart = null

const roleName = computed(() => ({ 1: '爱好者', 2: '考据撰稿人', 3: '管理员' }[author.value?.role] || ''))

async function load() {
  loading.value = true
  try {
    const data = await api.get('/claims/' + route.params.claimId)
    claim.value = data.claim
    author.value = data.author
    evidences.value = data.evidences || []
    chainInfo.value = data.chain ? {
      txHash: data.chain.txHash,
      contentHash: data.chain.contentHash,
      blockNumber: data.chain.blockNumber,
      chainTime: data.chain.chainTime
    } : (claim.value.chainStatus === 1 ? {
      txHash: claim.value.chainTxHash || '—',
      contentHash: 'SHA256 摘要已固化',
      blockNumber: '—',
      chainTime: claim.value.updateTime || claim.value.createTime
    } : null)
    comments.value = await api.get('/claims/' + route.params.claimId + '/comments')
    const graph = await api.get('/claims/' + route.params.claimId + '/evidence-chain')
    categories.value = graph.categories
    await nextTick()
    renderGraph(graph)
  } finally { loading.value = false }
}

function renderGraph(graph) {
  if (!graphEl.value) return
  if (chart) chart.dispose()
  chart = echarts.init(graphEl.value)
  chart.setOption({
    tooltip: { formatter: p => p.dataType === 'edge' ? p.data.type : `<b>${p.data.name}</b>${p.data.sha ? '<br/><span class="hash-text">' + p.data.sha + '</span>' : ''}` },
    legend: [{ data: graph.categories, bottom: 4, textStyle: { color: '#6b5638', fontSize: 12 } }],
    series: [{
      type: 'graph', layout: 'force', roam: true, draggable: true,
      force: { repulsion: 420, edgeLength: [80, 160], gravity: 0.12 },
      label: { show: true, position: 'bottom', fontSize: 11, color: '#3b2a1a', formatter: p => p.data.name },
      edgeSymbol: ['circle', 'arrow'], edgeSymbolSize: [3, 7],
      lineStyle: { color: '#c9b58a', width: 1.6, curveness: 0.12 },
      data: graph.nodes.map(n => ({ ...n, itemStyle: { color: catColors[n.category] } })),
      links: graph.links.map(l => ({ ...l, lineStyle: { color: l.type === '反证' ? '#8c2f2f' : '#b98a2f' } })),
      categories: graph.categories.map((name, i) => ({ name, itemStyle: { color: catColors[i] } }))
    }]
  })
}

async function vote(type) {
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (!user) return router.push('/login')
  await api.post(`/claims/${claim.value.id}/${type}`)
  ElMessage.success(type === 'support' ? '已支持' : '已记录反对')
  load()
}

async function doChain() {
  chaining.value = true
  try {
    const rec = await api.post(`/claims/${claim.value.id}/chain`)
    ElMessage.success('观点已写入区块链存证')
    chainInfo.value = { txHash: rec.txHash, contentHash: rec.contentHash, blockNumber: rec.blockNumber, chainTime: rec.chainTime }
    load()
  } finally { chaining.value = false }
}

async function postComment() {
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (!user) return router.push('/login')
  await api.post('/comments', { claimId: claim.value.id, content: commentText.value, parentId: 0 })
  commentText.value = ''
  ElMessage.success('评论已发表')
  comments.value = await api.get('/claims/' + claim.value.id + '/comments')
}

function onResize() { chart && chart.resize() }
onMounted(() => { load(); window.addEventListener('resize', onResize) })
onUnmounted(() => { window.removeEventListener('resize', onResize); chart && chart.dispose() })
</script>

<style scoped>
.page-header { margin-bottom: 10px; }
.chain-layout { display: grid; grid-template-columns: 1fr 330px; gap: 18px; margin-top: 10px; }
.graph-head { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 8px; }
.legend { display: flex; gap: 12px; flex-wrap: wrap; }
.legend-item { display: inline-flex; align-items: center; gap: 4px; font-size: 12px; color: var(--ink-light); }
.legend-dot { width: 10px; height: 10px; border-radius: 50%; display: inline-block; }
.graph-box { height: 480px; }
.side-col { display: flex; flex-direction: column; gap: 18px; }
.info-head { display: flex; justify-content: space-between; align-items: center; }
.info-content { line-height: 2; color: var(--ink); font-size: 14px; }
.info-meta { color: var(--ink-light); font-size: 13px; border-top: 1px dashed #e5d5b0; padding-top: 10px; }
.info-meta p { margin: 4px 0; }
.info-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.chain-card .kv { display: flex; flex-direction: column; gap: 4px; margin-bottom: 12px; }
.chain-card .kv span { color: var(--ink-light); font-size: 12px; }
.section-title { font-size: 20px; color: var(--brown-deep); margin: 30px 0 14px; padding-left: 14px; border-left: 4px solid var(--gold); }
.mat-cell { display: flex; flex-direction: column; }
.mat-source { color: var(--gold); font-size: 12px; }
.comment-list { display: flex; flex-direction: column; gap: 16px; }
.comment-item { display: flex; gap: 12px; }
.c-avatar { background: var(--brown); color: #f3e9d2; flex-shrink: 0; }
.c-head { display: flex; gap: 10px; align-items: baseline; }
.c-time { color: #a89a80; font-size: 12px; }
.c-text { margin: 6px 0 0; line-height: 1.8; color: var(--ink); font-size: 14px; }
@media (max-width: 900px) {
  .chain-layout { grid-template-columns: 1fr; }
}
</style>
