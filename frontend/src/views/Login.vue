<template>
  <div class="page login-page">
    <div class="paper-card login-card">
      <div class="login-head">
        <div class="brand-seal-lg">史</div>
        <h2>{{ isLogin ? '登录史鉴' : '注册新账号' }}</h2>
        <p class="login-sub">{{ isLogin ? '考据存证，以链为凭' : '加入历史考据社区' }}</p>
      </div>
      <el-form :model="form" label-position="top">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="请输入用户名" size="large">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" @keyup.enter="submit">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item v-if="!isLogin" label="昵称">
          <el-input v-model="form.realName" placeholder="选填，默认使用用户名" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="submit">
          {{ isLogin ? '登 录' : '注 册' }}
        </el-button>
      </el-form>
      <div class="login-foot">
        <span @click="isLogin = !isLogin">{{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}</span>
      </div>
      <el-divider>演示账号</el-divider>
      <div class="demo-accounts">
        <div class="demo-acc" @click="fill('h001')">管理员<br /><code>h001 / 123456</code></div>
        <div class="demo-acc" @click="fill('h003')">撰稿人<br /><code>h003 / 123456</code></div>
        <div class="demo-acc" @click="fill('h018')">爱好者<br /><code>h018 / 123456</code></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const route = useRoute()
const router = useRouter()
const isLogin = ref(true)
const loading = ref(false)
const form = ref({ username: '', password: '', realName: '' })

function fill(u) { form.value.username = u; form.value.password = '123456' }

async function submit() {
  if (!form.value.username || !form.value.password) return ElMessage.warning('请输入用户名和密码')
  loading.value = true
  try {
    if (isLogin.value) {
      const data = await api.post('/auth/login', { username: form.value.username, password: form.value.password })
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
      ElMessage.success('欢迎回来，' + data.user.realName)
      router.push(route.query.redirect || '/')
    } else {
      const user = await api.post('/auth/register', { username: form.value.username, password: form.value.password, realName: form.value.realName })
      ElMessage.success('注册成功，请登录')
      isLogin.value = true
      form.value.password = ''
    }
  } finally { loading.value = false }
}
</script>

<style scoped>
.login-page { display: flex; justify-content: center; padding-top: 50px; }
.login-card { width: 420px; padding: 36px 40px; }
.login-head { text-align: center; margin-bottom: 24px; }
.brand-seal-lg {
  width: 56px; height: 56px; margin: 0 auto 12px; border: 2px solid var(--gold); color: var(--gold);
  display: flex; align-items: center; justify-content: center; font-size: 28px; font-weight: 800; border-radius: 8px;
  background: linear-gradient(135deg, rgba(217,180,92,.12), rgba(122,74,33,.12));
}
.login-head h2 { margin: 0 0 6px; color: var(--brown-deep); letter-spacing: 3px; }
.login-sub { margin: 0; color: var(--ink-light); font-size: 13px; letter-spacing: 2px; }
.login-foot { text-align: center; margin-top: 16px; }
.login-foot span { color: var(--brown); cursor: pointer; font-size: 14px; }
.demo-accounts { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.demo-acc {
  text-align: center; padding: 10px 4px; border: 1px dashed #d9c59a; border-radius: 8px; cursor: pointer;
  color: var(--brown-deep); font-size: 13px; transition: all .2s;
}
.demo-acc:hover { background: var(--paper-deep); border-style: solid; }
.demo-acc code { font-size: 11px; color: var(--ink-light); }
</style>
