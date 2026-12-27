<template>
  <div class="admin-shell">
    <aside class="admin-side">
      <div class="admin-brand">
        <span class="brand-seal">史</span>
        <div>
          <b>管理后台</b>
          <em>ADMIN CONSOLE</em>
        </div>
      </div>
      <nav class="admin-nav">
        <router-link v-for="m in menus" :key="m.path" :to="'/admin/' + m.path" class="admin-link" active-class="active">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.name }}</span>
        </router-link>
      </nav>
      <div class="admin-back">
        <router-link to="/"><el-icon><Back /></el-icon> 返回前台</router-link>
      </div>
    </aside>
    <main class="admin-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
const menus = [
  { path: 'dashboard', name: '数据看板', icon: 'DataAnalysis' },
  { path: 'users', name: '用户管理', icon: 'User' },
  { path: 'materials', name: '史料审核', icon: 'Document' },
  { path: 'claims', name: '观点审核', icon: 'EditPen' },
  { path: 'reports', name: '举报处理', icon: 'Warning' },
  { path: 'chains', name: '链上存证', icon: 'Link' }
]
</script>

<style scoped>
.admin-shell { display: flex; min-height: calc(100vh - 130px); }
.admin-side {
  width: 220px; flex-shrink: 0;
  background: linear-gradient(180deg, #2b1a0a, #3b260f);
  color: #d8c8a8; padding: 20px 14px; display: flex; flex-direction: column;
}
.admin-brand { display: flex; gap: 10px; align-items: center; padding: 6px 8px 18px; border-bottom: 1px solid rgba(217,180,92,.2); margin-bottom: 14px; }
.admin-brand b { display: block; color: #f3e9d2; font-size: 16px; letter-spacing: 2px; }
.admin-brand em { font-style: normal; font-size: 9px; color: #8a7452; letter-spacing: 2px; }
.admin-nav { display: flex; flex-direction: column; gap: 4px; flex: 1; }
.admin-link {
  display: flex; align-items: center; gap: 10px; color: #d8c8a8; text-decoration: none;
  padding: 11px 14px; border-radius: 8px; font-size: 14px; transition: all .2s;
}
.admin-link:hover { background: rgba(217,180,92,.12); color: #fff; }
.admin-link.active { background: var(--gold-light); color: #2b1a0a; font-weight: 700; }
.admin-back { border-top: 1px solid rgba(217,180,92,.2); padding-top: 14px; }
.admin-back a { color: #b99f70; text-decoration: none; display: flex; align-items: center; gap: 6px; font-size: 13px; }
.admin-main { flex: 1; padding: 24px; background: var(--paper); min-width: 0; }
@media (max-width: 768px) {
  .admin-shell { flex-direction: column; }
  .admin-side { width: 100%; flex-direction: row; flex-wrap: wrap; align-items: center; padding: 10px; }
  .admin-nav { flex-direction: row; overflow-x: auto; }
  .admin-main { padding: 14px; }
}
</style>
