<template>
  <div class="page">
    <h1 class="page-title">发布考据观点</h1>
    <p class="page-sub">针对历史事件发表考据论证，引用多方史料形成证据链；关键结论可一键写入区块链固化</p>

    <div class="publish-layout">
      <div class="paper-card form-card">
        <el-form label-width="90px">
          <el-form-item label="关联事件" required>
            <el-select v-model="form.eventId" filterable placeholder="选择历史事件" style="width:100%">
              <el-option v-for="e in eventOptions" :key="e.id" :label="`${e.title}（${e.dynasty}）`" :value="e.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="观点标题" required>
            <el-input v-model="form.claimTitle" placeholder="如：玄武门之变前李建成是否先动手——史料比勘" />
          </el-form-item>
          <el-form-item label="考据内容" required>
            <el-input v-model="form.claimContent" type="textarea" :rows="6" placeholder="展开你的论证：引用史料、对比歧义、分析证据…" />
          </el-form-item>
          <el-form-item label="上链摘要">
            <el-input v-model="form.evidenceSummary" type="textarea" :rows="2" maxlength="200" show-word-limit placeholder="200字以内的结论摘要（将写入区块链）" />
          </el-form-item>

          <el-form-item label="引用证据">
            <div class="evidence-picker">
              <el-select v-model="selectedMaterial" filterable placeholder="选择要引用的史料" style="width:100%">
                <el-option v-for="m in materialOptions" :key="m.id" :label="`${m.sourceBook || '佚名'}·${m.title}`" :value="m.id" />
              </el-select>
              <el-select v-model="evidenceType" style="width:130px">
                <el-option label="直接证据" :value="1" />
                <el-option label="间接证据" :value="2" />
                <el-option label="反证" :value="3" />
              </el-select>
              <el-button @click="addEvidence"><el-icon><Plus /></el-icon> 添加</el-button>
            </div>
            <div v-if="selectedEvidences.length" class="evidence-list">
              <el-tag v-for="(ev, i) in selectedEvidences" :key="i" closable @close="removeEvidence(i)" :type="ev.type === 1 ? 'success' : (ev.type === 2 ? 'warning' : 'danger')">
                {{ ev.typeName }}：{{ ev.title }}
              </el-tag>
            </div>
          </el-form-item>

          <el-form-item>
            <el-checkbox v-model="form.autoChain">发布后立即写入区块链存证（推荐）</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="submitting" @click="submit">
              <el-icon><EditPen /></el-icon>&nbsp;发布考据
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="side-col">
        <div class="paper-card info-card">
          <h3 class="card-title"><el-icon><InfoFilled /></el-icon> 写作建议</h3>
          <ul class="tips">
            <li>先摆史料原文，再作分析</li>
            <li>区分直接证据与间接证据</li>
            <li>主动列出反证并回应</li>
            <li>结论给出明确的倾向判断</li>
          </ul>
        </div>
        <div v-if="result" class="paper-card result-card">
          <h3 class="card-title" style="color:var(--green)"><el-icon><CircleCheckFilled /></el-icon> 发布成功</h3>
          <p>观点《{{ result.claim.claimTitle }}》已发布</p>
          <template v-if="result.chain">
            <div class="kv"><span>交易哈希</span><code class="hash-text">{{ result.chain.txHash }}</code></div>
            <div class="kv"><span>区块高度</span><b>{{ result.chain.blockNumber }}</b></div>
          </template>
          <el-button size="small" type="primary" style="margin-top:8px" @click="$router.push('/chain/' + result.claim.id)">查看证据链 →</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const eventOptions = ref([])
const materialOptions = ref([])
const form = ref({ eventId: null, claimTitle: '', claimContent: '', evidenceSummary: '', autoChain: true })
const selectedMaterial = ref(null)
const evidenceType = ref(1)
const selectedEvidences = ref([])
const submitting = ref(false)
const result = ref(null)

onMounted(async () => {
  const ev = await api.get('/events', { params: { page: 1, size: 100 } })
  eventOptions.value = ev.records
  const mats = await api.get('/materials', { params: { page: 1, size: 100 } })
  materialOptions.value = mats.records
})

function addEvidence() {
  if (!selectedMaterial.value) return ElMessage.warning('请选择史料')
  const m = materialOptions.value.find(x => x.id === selectedMaterial.value)
  if (!m) return
  if (selectedEvidences.value.some(e => e.id === m.id)) return ElMessage.warning('该史料已在列表中')
  selectedEvidences.value.push({ id: m.id, title: (m.sourceBook || '佚名') + '·' + m.title, type: evidenceType.value, typeName: { 1: '直接证据', 2: '间接证据', 3: '反证' }[evidenceType.value] })
  selectedMaterial.value = null
}
function removeEvidence(i) { selectedEvidences.value.splice(i, 1) }

async function submit() {
  if (!form.value.eventId) return ElMessage.warning('请选择关联事件')
  if (!form.value.claimTitle.trim()) return ElMessage.warning('请填写观点标题')
  if (!form.value.claimContent.trim()) return ElMessage.warning('请填写考据内容')
  submitting.value = true
  try {
    result.value = await api.post('/claims', {
      eventId: form.value.eventId,
      claimTitle: form.value.claimTitle,
      claimContent: form.value.claimContent,
      evidenceSummary: form.value.evidenceSummary,
      materialIds: selectedEvidences.value.map(e => e.id),
      evidenceTypes: selectedEvidences.value.map(e => e.type),
      autoChain: form.value.autoChain
    })
    ElMessage.success('考据观点发布成功！')
  } finally { submitting.value = false }
}
</script>

<style scoped>
.publish-layout { display: grid; grid-template-columns: 1fr 340px; gap: 18px; }
.side-col { display: flex; flex-direction: column; gap: 18px; }
.evidence-picker { display: flex; gap: 10px; width: 100%; }
.evidence-list { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 10px; }
.tips { line-height: 2.2; color: var(--ink); font-size: 14px; padding-left: 18px; }
.result-card .kv { display: flex; flex-direction: column; gap: 4px; margin-bottom: 10px; }
.result-card .kv span { color: var(--ink-light); font-size: 12px; }
@media (max-width: 900px) { .publish-layout { grid-template-columns: 1fr; } .evidence-picker { flex-wrap: wrap; } }
</style>
