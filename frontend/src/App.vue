<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="topbar-inner">
        <router-link to="/" class="brand">
          <span class="brand-seal">史</span>
          <span class="brand-text">史鉴 <em>HISTORY EVIDENCE</em></span>
        </router-link>
        <nav class="nav">
          <router-link to="/" class="nav-link" exact-active-class="active">首页</router-link>
          <router-link to="/events" class="nav-link" active-class="active">历史事件</router-link>
          <router-link to="/verify" class="nav-link" active-class="active">档案核验</router-link>
          <template v-if="user">
            <router-link to="/upload" class="nav-link" active-class="active">史料存证</router-link>
            <router-link v-if="user.role === 2 || user.role === 3" to="/publish" class="nav-link" active-class="active">发布考据</router-link>
            <router-link v-if="user.role === 3" to="/admin" class="nav-link" active-class="active">管理后台</router-link>
          </template>
        </nav>
        <div class="user-area">
          <template v-if="user">
            <el-badge :value="unread" :hidden="unread === 0" class="notif-badge">
              <router-link to="/profile" class="avatar-link">
                <el-avatar :size="32" :src="user.avatar" class="avatar">{{ user.realName.slice(0,1) }}</el-avatar>
              </router-link>
            </el-badge>
            <el-dropdown @command="onCommand">
              <span class="user-name">{{ user.realName }}
                <el-tag size="small" :type="roleTagType" effect="plain" class="role-tag">{{ roleName }}</el-tag>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login"><el-button size="small" round>登录 / 注册</el-button></router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="footer-inner">
        <p>史鉴 · 历史事件多方考据归档平台</p>
        <p class="footer-sub">业务数据存 MySQL · 关键哈希存证区块链 · 前端数据全部来自后端接口</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import api from './api'

const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
const unread = ref(0)

const roleName = computed(() => ({ 1: '爱好者', 2: '撰稿人', 3: '管理员' }[user.value?.role] || ''))
const roleTagType = computed(() => ({ 1: 'info', 2: 'warning', 3: 'danger' }[user.value?.role] || 'info'))

let timer = null
async function loadUnread() {
  if (!user.value) return
  try {
    unread.value = await api.get('/notifications/unread-count')
  } catch (e) { /* ignore */ }
}

function onCommand(cmd) {
  if (cmd === 'profile') router.push('/profile')
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    user.value = null
    router.push('/')
  }
}

function onStorage() {
  user.value = JSON.parse(localStorage.getItem('user') || 'null')
  loadUnread()
}

onMounted(() => {
  loadUnread()
  window.addEventListener('storage', onStorage)
  timer = setInterval(loadUnread, 30000)
})
onUnmounted(() => { clearInterval(timer); window.removeEventListener('storage', onStorage) })

// 路由变化后同步登录态（登录/退出后立即刷新导航）
watch(() => router.currentRoute.value.fullPath, () => {
  const next = JSON.parse(localStorage.getItem('user') || 'null')
  if (JSON.stringify(next) !== JSON.stringify(user.value)) {
    user.value = next
    loadUnread()
  }
})
</script>

<style scoped>
.app-shell { display: flex; flex-direction: column; min-height: 100vh; }
.topbar {
  position: sticky; top: 0; z-index: 100;
  background: linear-gradient(180deg, #2b1a0a, #3b260f);
  box-shadow: 0 2px 16px rgba(0,0,0,.3);
}
.topbar-inner { max-width: 1200px; margin: 0 auto; padding: 10px 20px; display: flex; align-items: center; gap: 26px; }
.brand { display: flex; align-items: center; gap: 10px; text-decoration: none; }
.brand-seal {
  width: 38px; height: 38px; border: 2px solid var(--gold-light); color: var(--gold-light);
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; font-weight: 800; border-radius: 6px; background: rgba(217,180,92,.08);
}
.brand-text { color: #f3e9d2; font-size: 20px; font-weight: 700; letter-spacing: 3px; }
.brand-text em { font-style: normal; font-size: 9px; letter-spacing: 2px; color: #b99f70; display: block; }
.nav { display: flex; gap: 4px; flex: 1; }
.nav-link {
  color: #d8c8a8; text-decoration: none; padding: 8px 14px; border-radius: 8px; font-size: 15px;
  transition: all .2s; letter-spacing: 1px;
}
.nav-link:hover { color: #fff; background: rgba(217,180,92,.14); }
.nav-link.active { color: #2b1a0a; background: var(--gold-light); font-weight: 700; }
.user-area { display: flex; align-items: center; gap: 12px; }
.notif-badge { display: flex; }
.avatar-link { display: flex; }
.avatar { background: var(--brown); color: #f3e9d2; }
.user-name { color: #f3e9d2; cursor: pointer; display: flex; align-items: center; gap: 6px; font-size: 14px; }
.role-tag { margin-left: 2px; }
.main { flex: 1; }
.footer { background: #2b1a0a; color: #b99f70; margin-top: 40px; }
.footer-inner { max-width: 1200px; margin: 0 auto; padding: 26px 20px; text-align: center; }
.footer p { margin: 4px 0; }
.footer-sub { font-size: 12px; color: #8a7452; }
@media (max-width: 900px) {
  .topbar-inner { flex-wrap: wrap; gap: 10px; }
  .nav { order: 3; width: 100%; overflow-x: auto; }
}
</style>
