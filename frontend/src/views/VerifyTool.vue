<template>
  <div class="page">
    <h1 class="page-title">档案核验</h1>
    <p class="page-sub">上传一份史料文件，系统重新计算哈希并与区块链存证比对——判断它是否被后期篡改</p>

    <div class="verify-layout">
      <div class="paper-card form-card">
        <h3 class="card-title">核验文件</h3>
        <el-upload drag :auto-upload="false" :limit="1" accept=".pdf,.png,.jpg,.jpeg,.tif,.doc,.docx,.txt" :on-change="onFileChange" :on-remove="() => file = null" style="margin-bottom:16px">
          <el-icon style="font-size:40px;color:var(--gold)"><UploadFilled /></el-icon>
          <div class="el-upload__text">拖拽文件到此处，或 <em>点击选择</em></div>
        </el-upload>
        <el-button type="primary" size="large" :loading="verifying" :disabled="!file" @click="doVerify">
          <el-icon><Search /></el-icon>&nbsp;开始核验
        </el-button>

        <div v-if="result" class="result-box" :class="result.verifyResult === 1 ? 'ok' : 'bad'">
          <el-icon :size="46">
            <CircleCheckFilled v-if="result.verifyResult === 1" />
            <WarningFilled v-else />
          </el-icon>
          <div class="r-title">{{ result.message }}</div>
          <div class="r-detail">
            <div class="kv"><span>本次计算哈希</span><code class="hash-text">{{ result.currentHash }}</code></div>
            <div class="kv" v-if="result.onChainHash"><span>链上存证哈希</span><code class="hash-text">{{ result.onChainHash }}</code></div>
            <div class="kv" v-if="result.chainTxHash"><span>链上交易</span><code class="hash-text">{{ result.chainTxHash }}</code></div>
            <div class="kv" v-if="result.blockNumber"><span>区块高度</span><b>{{ result.blockNumber }}</b></div>
            <div class="kv" v-if="result.chainTime"><span>存证时间</span><b>{{ result.chainTime }}</b></div>
          </div>
        </div>
      </div>

      <div class="side-col">
        <div class="paper-card info-card">
          <h3 class="card-title"><el-icon><InfoFilled /></el-icon> 核验原理</h3>
          <p class="tip-text">上传史料时，系统将文件 SHA256 哈希写入区块链。核验时重新计算当前文件的哈希，与链上存证比对：</p>
          <ul class="tips">
            <li><b>哈希一致</b> → 文件未被篡改 ✓</li>
            <li><b>找不到一致存证</b> → 文件被修改，或从未存证 ✗</li>
          </ul>
          <p class="tip-text">区块链的不可篡改性保证存证哈希本身无法被伪造修改。</p>
        </div>
        <div class="paper-card history-card">
          <h3 class="card-title">我的核验记录</h3>
          <el-table :data="history" size="small" style="width:100%">
            <el-table-column label="结果" width="70">
              <template #default="{ row }">
                <el-tag size="small" :type="row.verifyResult === 1 ? 'success' : 'danger'">{{ row.verifyResult === 1 ? '未篡改' : '已篡改' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="fileHash" label="文件哈希" min-width="150">
              <template #default="{ row }"><span class="hash-text">{{ row.fileHash.slice(0, 14) }}…</span></template>
            </el-table-column>
            <el-table-column prop="verifyTime" label="时间" width="120" />
          </el-table>
          <p v-if="!history.length" class="empty-tip">暂无核验记录</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const file = ref(null)
const verifying = ref(false)
const result = ref(null)
const history = ref([])

function onFileChange(f) { file.value = f.raw }

async function doVerify() {
  verifying.value = true
  try {
    const fd = new FormData()
    fd.append('file', file.value)
    result.value = await api.post('/verify', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    loadHistory()
  } finally { verifying.value = false }
}

async function loadHistory() {
  try {
    const data = await api.get('/verify/history', { params: { page: 1, size: 8 } })
    history.value = data.records || []
  } catch (e) { /* 未登录时忽略 */ }
}

onMounted(loadHistory)
</script>

<style scoped>
.verify-layout { display: grid; grid-template-columns: 1fr 360px; gap: 18px; }
.side-col { display: flex; flex-direction: column; gap: 18px; }
.result-box {
  margin-top: 18px; border-radius: 10px; padding: 20px; display: flex; flex-direction: column; align-items: center; text-align: center; gap: 8px;
}
.result-box.ok { background: #eef5ec; border: 1px solid #bcd9b8; color: var(--green); }
.result-box.bad { background: #f9ecea; border: 1px solid #e3b7b0; color: var(--red); }
.r-title { font-size: 17px; font-weight: 700; }
.r-detail { width: 100%; text-align: left; margin-top: 8px; }
.r-detail .kv { display: flex; flex-direction: column; gap: 2px; margin-bottom: 8px; }
.r-detail .kv span { color: var(--ink-light); font-size: 12px; }
.tip-text { line-height: 1.9; color: var(--ink-light); font-size: 13px; }
.tips { line-height: 2.2; color: var(--ink); font-size: 14px; padding-left: 18px; }
.empty-tip { color: #a89a80; text-align: center; font-size: 13px; }
@media (max-width: 900px) { .verify-layout { grid-template-columns: 1fr; } }
</style>
