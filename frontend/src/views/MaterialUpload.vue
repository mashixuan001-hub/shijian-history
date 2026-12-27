<template>
  <div class="page">
    <h1 class="page-title">史料存证</h1>
    <p class="page-sub">上传古籍扫描件、碑刻拓片、老照片等数字化档案，系统计算 SHA256 哈希并写入区块链存证，防止篡改与盗用</p>

    <div class="upload-layout">
      <div class="paper-card form-card">
        <el-form label-width="90px">
          <el-form-item label="关联事件" required>
            <el-select v-model="form.eventId" filterable placeholder="选择历史事件" style="width:100%">
              <el-option v-for="e in eventOptions" :key="e.id" :label="`${e.title}（${e.dynasty}）`" :value="e.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="史料标题" required>
            <el-input v-model="form.title" placeholder="如：《资治通鉴》卷一九一 武德九年六月纪事" />
          </el-form-item>
          <el-form-item label="史料类型" required>
            <el-select v-model="form.sourceType" style="width:100%">
              <el-option v-for="t in sourceTypes" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>
          <el-form-item label="出处">
            <el-input v-model="form.sourceBook" placeholder="如：《明史·成祖本纪》" />
          </el-form-item>
          <el-form-item label="作者/记录者">
            <el-input v-model="form.author" placeholder="如：司马光 / 佚名" />
          </el-form-item>
          <el-form-item label="关键摘录">
            <el-input v-model="form.contentExcerpt" type="textarea" :rows="3" placeholder="录入该史料的关键原文摘录…" />
          </el-form-item>
          <el-form-item label="原件文件" required>
            <el-upload drag :auto-upload="false" :limit="1" accept=".pdf,.png,.jpg,.jpeg,.tif,.doc,.docx,.txt" :on-change="onFileChange" :on-remove="() => file = null">
              <el-icon style="font-size:40px;color:var(--gold)"><UploadFilled /></el-icon>
              <div class="el-upload__text">拖拽文件到此处，或 <em>点击选择</em></div>
              <template #tip><div class="el-upload__tip">支持 PDF / 图片 / 文档，最大 20MB；文件哈希将写入区块链</div></template>
            </el-upload>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="submitting" @click="submit">
              <el-icon><Link /></el-icon>&nbsp;上传并存证
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="side-col">
        <div class="paper-card info-card">
          <h3 class="card-title"><el-icon><InfoFilled /></el-icon> 存证流程</h3>
          <ol class="steps">
            <li>选择文件，系统读取二进制内容</li>
            <li>计算 SHA256 文件哈希</li>
            <li>业务元数据存入 MySQL</li>
            <li>哈希 + 时间戳写入区块链存证合约</li>
            <li>返回交易哈希与区块高度</li>
          </ol>
        </div>
        <div v-if="result" class="paper-card result-card">
          <h3 class="card-title" style="color:var(--green)"><el-icon><CircleCheckFilled /></el-icon> 存证成功</h3>
          <div class="kv"><span>存证编号</span><b>#{{ result.chainRecord.id }}</b></div>
          <div class="kv"><span>交易哈希</span><code class="hash-text">{{ result.chainRecord.txHash }}</code></div>
          <div class="kv"><span>区块高度</span><b>{{ result.chainRecord.blockNumber }}</b></div>
          <div class="kv"><span>上链时间</span><b>{{ result.chainRecord.chainTime }}</b></div>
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
const form = ref({ eventId: null, title: '', sourceType: '史书', sourceBook: '', author: '', contentExcerpt: '' })
const sourceTypes = ['史书', '私人笔记', '实物影像', '考古报告', '地方志', '碑刻', '口述记录', '官方档案']
const file = ref(null)
const submitting = ref(false)
const result = ref(null)

onMounted(async () => {
  const data = await api.get('/events', { params: { page: 1, size: 100 } })
  eventOptions.value = data.records
})

function onFileChange(f) { file.value = f.raw }

async function submit() {
  if (!form.value.eventId) return ElMessage.warning('请选择关联事件')
  if (!form.value.title.trim()) return ElMessage.warning('请填写史料标题')
  if (!file.value) return ElMessage.warning('请选择原件文件')
  submitting.value = true
  try {
    const fd = new FormData()
    fd.append('file', file.value)
    fd.append('eventId', form.value.eventId)
    fd.append('title', form.value.title)
    fd.append('sourceType', form.value.sourceType)
    fd.append('sourceBook', form.value.sourceBook)
    fd.append('author', form.value.author)
    fd.append('contentExcerpt', form.value.contentExcerpt)
    result.value = await api.post('/materials/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    ElMessage.success('史料上传成功，哈希已写入区块链！')
  } finally { submitting.value = false }
}
</script>

<style scoped>
.upload-layout { display: grid; grid-template-columns: 1fr 340px; gap: 18px; }
.side-col { display: flex; flex-direction: column; gap: 18px; }
.steps { padding-left: 20px; line-height: 2.1; color: var(--ink-light); font-size: 14px; }
.result-card .kv { display: flex; flex-direction: column; gap: 4px; margin-bottom: 12px; }
.result-card .kv span { color: var(--ink-light); font-size: 12px; }
@media (max-width: 900px) { .upload-layout { grid-template-columns: 1fr; } }
</style>
