import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as Icons from '@element-plus/icons-vue'
import App from './App.vue'
import './styles/global.css'

const routes = [
  { path: '/', name: 'home', component: () => import('./views/Home.vue'), meta: { title: '首页' } },
  { path: '/events', name: 'events', component: () => import('./views/EventList.vue'), meta: { title: '历史事件' } },
  { path: '/events/:id', name: 'eventDetail', component: () => import('./views/EventDetail.vue'), meta: { title: '事件详情' } },
  { path: '/chain/:claimId', name: 'evidenceChain', component: () => import('./views/EvidenceChain.vue'), meta: { title: '证据链' } },
  { path: '/upload', name: 'materialUpload', component: () => import('./views/MaterialUpload.vue'), meta: { title: '史料存证', requiresAuth: true } },
  { path: '/verify', name: 'verifyTool', component: () => import('./views/VerifyTool.vue'), meta: { title: '档案核验' } },
  { path: '/publish', name: 'claimPublish', component: () => import('./views/ClaimPublish.vue'), meta: { title: '发布考据', requiresAuth: true, requiresWriter: true } },
  { path: '/login', name: 'login', component: () => import('./views/Login.vue'), meta: { title: '登录' } },
  { path: '/profile', name: 'profile', component: () => import('./views/Profile.vue'), meta: { title: '个人中心', requiresAuth: true } },
  {
    path: '/admin',
    component: () => import('./views/admin/AdminLayout.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('./views/admin/Dashboard.vue'), meta: { title: '数据看板' } },
      { path: 'users', component: () => import('./views/admin/Users.vue'), meta: { title: '用户管理' } },
      { path: 'materials', component: () => import('./views/admin/Materials.vue'), meta: { title: '史料审核' } },
      { path: 'claims', component: () => import('./views/admin/Claims.vue'), meta: { title: '观点审核' } },
      { path: 'reports', component: () => import('./views/admin/Reports.vue'), meta: { title: '举报处理' } },
      { path: 'chains', component: () => import('./views/admin/Chains.vue'), meta: { title: '链上存证' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() { return { top: 0 } }
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (to.meta.requiresAuth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && (!user || user.role !== 3)) {
    return { path: '/' }
  }
  if (to.meta.requiresWriter && (!user || (user.role !== 2 && user.role !== 3))) {
    return { path: '/' }
  }
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '史鉴'
})

const app = createApp(App)
for (const [name, comp] of Object.entries(Icons)) {
  app.component(name, comp)
}
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
