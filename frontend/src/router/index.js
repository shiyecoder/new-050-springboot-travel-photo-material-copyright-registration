import { createRouter, createWebHistory } from 'vue-router'
import { homeOf, state } from '../store/user'

/**
 * 路由表：layout 决定骨架（ops 后台 / studio 工作室 / portal 门户）；
 * roles 控制访问角色，未登录统一跳登录页。
 */
const routes = [
  { path: '/', redirect: () => (state.user ? homeOf(state.user.roleCode) : '/login') },
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true, title: '登录' } },
  { path: '/profile', component: () => import('../views/Profile.vue'), meta: { layout: 'auto', title: '个人资料' } },

  // ---------- 平台运营 ----------
  { path: '/ops/dashboard', component: () => import('../views/ops/Dashboard.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '运营总览' } },
  { path: '/ops/audits', component: () => import('../views/ops/Audits.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '登记审核' } },
  { path: '/ops/artworks', component: () => import('../views/ops/Artworks.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '作品库' } },
  { path: '/ops/orders', component: () => import('../views/ops/Orders.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '授权订单' } },
  { path: '/ops/settlements', component: () => import('../views/ops/Settlements.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '分成结算' } },
  { path: '/ops/infringes', component: () => import('../views/ops/Infringes.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '侵权投诉' } },
  { path: '/ops/users', component: () => import('../views/ops/Users.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '用户管理' } },
  { path: '/ops/roles', component: () => import('../views/ops/Roles.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '角色权限' } },
  { path: '/ops/menus', component: () => import('../views/ops/Menus.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '菜单管理' } },
  { path: '/ops/notices', component: () => import('../views/ops/Notices.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '公告管理' } },
  { path: '/ops/logs', component: () => import('../views/ops/Logs.vue'), meta: { layout: 'ops', roles: ['OPERATOR'], title: '操作日志' } },

  // ---------- 摄影师 ----------
  { path: '/ph/home', component: () => import('../views/ph/Home.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '工作台' } },
  { path: '/ph/artworks', component: () => import('../views/ph/Artworks.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '我的作品' } },
  { path: '/ph/upload', component: () => import('../views/ph/Upload.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '上传登记' } },
  { path: '/ph/licenses', component: () => import('../views/ph/Licenses.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '授权定价' } },
  { path: '/ph/sales', component: () => import('../views/ph/Sales.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '授权销售' } },
  { path: '/ph/earnings', component: () => import('../views/ph/Earnings.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '收益结算' } },
  { path: '/ph/complaints', component: () => import('../views/ph/Complaints.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '侵权投诉' } },
  { path: '/ph/notices', component: () => import('../views/ph/Notices.vue'), meta: { layout: 'studio', roles: ['PHOTOGRAPHER'], title: '公告' } },

  // ---------- 商用客户 ----------
  { path: '/cl/home', component: () => import('../views/cl/Home.vue'), meta: { layout: 'portal', roles: ['CLIENT'], title: '作品库' } },
  { path: '/cl/gallery', component: () => import('../views/cl/Gallery.vue'), meta: { layout: 'portal', roles: ['CLIENT'], title: '作品库' } },
  { path: '/cl/artworks/:id', component: () => import('../views/cl/Detail.vue'), meta: { layout: 'portal', roles: ['CLIENT'], title: '作品详情' } },
  { path: '/cl/orders', component: () => import('../views/cl/Orders.vue'), meta: { layout: 'portal', roles: ['CLIENT'], title: '我的授权' } },
  { path: '/cl/certs', component: () => import('../views/cl/Certs.vue'), meta: { layout: 'portal', roles: ['CLIENT'], title: '授权书' } },
  { path: '/cl/notices', component: () => import('../views/cl/Notices.vue'), meta: { layout: 'portal', roles: ['CLIENT'], title: '公告' } },

  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const token = localStorage.getItem('lvpai_token')
  if (to.meta.public) {
    return true
  }
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const roles = to.meta.roles
  if (roles && state.user && !roles.includes(state.user.roleCode)) {
    return homeOf(state.user.roleCode)
  }
  return true
})

router.afterEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '旅拍素材版权登记与授权系统'
})

export default router
