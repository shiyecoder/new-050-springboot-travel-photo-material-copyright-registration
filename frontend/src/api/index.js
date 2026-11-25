import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 统一请求封装：自动带令牌、统一解包 { code, message, data }、401 跳登录。
 * 后端业务失败返回 4xx + message（需求 5.1），这里直接弹提示，页面只处理成功分支。
 */
const http = axios.create({ baseURL: '/api', timeout: 20000 })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('lvpai_token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

http.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const res = err.response
    const msg = res?.data?.message || err.message || '网络异常，请稍后重试'
    if (res?.status === 401) {
      localStorage.removeItem('lvpai_token')
      localStorage.removeItem('lvpai_user')
      if (!location.pathname.includes('/login')) {
        location.href = '/login'
      }
      ElMessage.error('登录已过期，请重新登录')
      return Promise.reject(new Error(msg))
    }
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  }
)

const get = (url, params) => http.get(url, { params }).then((r) => r.data)
const post = (url, data) => http.post(url, data || {}).then((r) => r.data)
const put = (url, data) => http.put(url, data || {}).then((r) => r.data)
const del = (url) => http.delete(url).then((r) => r.data)

export const api = {
  auth: {
    login: (d) => post('/auth/login', d),
    register: (d) => post('/auth/register', d),
    logout: () => post('/auth/logout'),
    profile: () => get('/auth/profile'),
    updateProfile: (d) => put('/auth/profile', d),
    password: (d) => put('/auth/password', d),
    menus: () => get('/auth/menus')
  },
  artwork: {
    search: (p) => get('/artwork/search', p),
    my: (p) => get('/artwork/my', p),
    detail: (id) => get('/artwork/' + id),
    create: (d) => post('/artwork', d),
    update: (id, d) => put('/artwork/' + id, d),
    audit: (id, d) => put('/artwork/' + id + '/audit', d),
    offline: (id, d) => put('/artwork/' + id + '/offline', d),
    myLicenses: () => get('/artwork/my-licenses')
  },
  license: {
    set: (d) => post('/license', d),
    byArtwork: (id) => get('/license/artwork/' + id),
    status: (id, d) => put('/license/' + id + '/status', d),
    order: (d) => post('/license/order', d),
    detail: (orderNo) => get('/license/detail/' + orderNo),
    /** 授权书是 HTML 且要求登录，直接跳链带不上令牌，这里取回文本后另开窗口渲染 */
    certHtml: (orderNo) => http.get('/license/cert/' + orderNo, { responseType: 'text' }).then((html) => html)
  },
  order: {
    pay: (no) => post('/order/' + no + '/pay'),
    my: (p) => get('/order/my', p),
    sales: (p) => get('/order/sales', p),
    list: (p) => get('/order/list', p),
    detail: (no) => get('/order/' + no)
  },
  infringe: {
    submit: (d) => post('/infringe', d),
    my: (p) => get('/infringe/my', p),
    list: (p) => get('/infringe/list', p),
    handle: (id, d) => put('/infringe/' + id + '/handle', d)
  },
  stat: {
    ops: () => get('/stat/ops'),
    photographer: () => get('/stat/photographer'),
    client: () => get('/stat/client'),
    settlements: (p) => get('/stat/settlement', p),
    generate: (d) => post('/stat/settlement/generate', d)
  },
  ops: {
    users: (p) => get('/ops/users', p),
    saveUser: (d) => post('/ops/users', d),
    userStatus: (id, d) => put('/ops/users/' + id + '/status', d),
    resetPwd: (id) => put('/ops/users/' + id + '/reset-password'),
    roles: () => get('/ops/roles'),
    saveRole: (d) => put('/ops/roles', d),
    roleMenus: (id) => get('/ops/roles/' + id + '/menus'),
    saveRoleMenus: (id, d) => put('/ops/roles/' + id + '/menus', d),
    menus: () => get('/ops/menus'),
    saveMenu: (d) => put('/ops/menus', d),
    notices: (p) => get('/ops/notices', p),
    saveNotice: (d) => post('/ops/notices', d),
    deleteNotice: (id) => del('/ops/notices/' + id),
    logs: (p) => get('/ops/logs', p)
  },
  notice: {
    list: (p) => get('/notice/list', p),
    detail: (id) => get('/notice/' + id)
  },
  dict: (type) => get('/dict/' + type),
  upload: (file, bizType) => {
    const fd = new FormData()
    fd.append('file', file)
    if (bizType) fd.append('bizType', bizType)
    return http.post('/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then((r) => r.data)
  }
}
