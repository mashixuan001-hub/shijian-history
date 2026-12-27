<template>
  <div class="page">
    <h1 class="page-title">个人中心</h1>
    <p class="page-sub">管理我的史料、考据观点、通知与核验记录</p>

    <div class="profile-layout">
      <div class="paper-card user-card">
        <el-avatar :size="72" :src="user.avatar" class="big-avatar">{{ user.realName.slice(0,1) }}</el-avatar>
        <h2>{{ user.realName }}</h2>
        <p class="u-bio">{{ user.bio }}</p>
        <div class="u-meta">
          <el-tag size="small" :type="roleTag">{{ roleName }}</el-tag>
          <span class="u-reg">注册于 {{ user.createTime }}</span>
        </div>
      </div>

      <div class="paper-card notif-card">
        <div class="card-head">
          <h3 class="card-title">我的通知（{{ unread }} 未读）</h3>
          <el-button size="small" text type="primary" @click="readAll">全部已读</el-button>
        </div>
        <div v-if="notifications.length" class="notif-list">
          <div v-for="n in notifications" :key="n.id" class="notif-item" :class="{ unread: n.isRead === 0 }" @click="read(n)">
            <el-tag size="small" :type="notifType[n.type] || 'info'" effect="plain">{{ n.type }}</el-tag>
            <div class="n-body">
              <b>{{ n.title }}</b>
              <span class="n-time">{{ n.createTime }}</span>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无通知" :image-size="80" />
      </div>

      <div class="paper-card my-card">
        <h3 class="card-title">我的核验记录</h3>
        <el-table :data="verifyHistory" size="small" style="width:100%">
          <el-table-column label="结果" width="80">
            <template #default="{ row }">
              <el-tag size="small" :type="row.verifyResult === 1 ? 'success' : 'danger'">{{ row.verifyResult === 1 ? '未篡改' : '已篡改' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="fileHash" label="文件哈希" min-width="170">
            <template #default="{ row }"><span class="hash-text">{{ row.fileHash.slice(0, 20) }}…</span></template>
          </el-table-column>
          <el-table-column prop="verifyTime" label="时间" width="150" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const notifications = ref([])
const unread = ref(0)
const verifyHistory = ref([])
const notifType = { '存证成功': 'success', '核验结果': 'warning', '观点被评论': 'primary', '观点被驳回': 'danger', '系统公告': 'info' }

const roleName = computed(() => ({ 1: '爱好者', 2: '考据撰稿人', 3: '管理员' }[user.value.role] || ''))
const roleTag = computed(() => ({ 1: 'info', 2: 'warning', 3: 'danger' }[user.value.role] || 'info'))

onMounted(async () => {
  const me = await api.get('/auth/me')
  user.value = me
  localStorage.setItem('user', JSON.stringify(me))
  notifications.value = await api.get('/notifications/my')
  unread.value = notifications.value.filter(n => n.isRead === 0).length
  const vh = await api.get('/verify/history', { params: { page: 1, size: 10 } })
  verifyHistory.value = vh.records || []
})

async function read(n) {
  if (n.isRead === 1) return
  await api.post(`/notifications/${n.id}/read`)
  n.isRead = 1
  unread.value = notifications.value.filter(x => x.isRead === 0).length
}

async function readAll() {
  await api.post('/notifications/read-all')
  notifications.value.forEach(n => n.isRead = 1)
  unread.value = 0
  ElMessage.success('全部标记为已读')
}
</script>

<style scoped>
.profile-layout { display: grid; grid-template-columns: 300px 1fr; gap: 18px; }
.user-card { text-align: center; padding: 30px 20px; }
.big-avatar { background: linear-gradient(135deg, var(--brown), var(--gold)); font-size: 30px; color: #fff; }
.user-card h2 { margin: 14px 0 6px; color: var(--brown-deep); }
.u-bio { color: var(--ink-light); font-size: 13px; margin: 0 0 12px; }
.u-meta { display: flex; flex-direction: column; gap: 8px; align-items: center; }
.u-reg { color: #a89a80; font-size: 12px; }
.card-head { display: flex; justify-content: space-between; align-items: center; }
.notif-list { display: flex; flex-direction: column; }
.notif-item {
  display: flex; gap: 12px; align-items: center; padding: 12px 6px; border-bottom: 1px dashed #e8dcc0; cursor: pointer;
}
.notif-item.unread { background: rgba(185,138,47,.06); }
.n-body { display: flex; flex-direction: column; gap: 3px; }
.n-time { color: #a89a80; font-size: 12px; }
.my-card { grid-column: 1 / -1; }
@media (max-width: 900px) { .profile-layout { grid-template-columns: 1fr; } }
</style>
