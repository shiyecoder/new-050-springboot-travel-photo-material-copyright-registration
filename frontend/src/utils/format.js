/**
 * 全系统统一的时间与金额格式化（需求 9：全局时间格式化函数，全系统统一调用）。
 * 后端时间统一 yyyy-MM-dd HH:mm:ss，日期字段 yyyy-MM-dd；页面内不得自行拼字符串。
 */
const pad = (n) => (n < 10 ? '0' + n : '' + n)

function toDate(v) {
  if (v === null || v === undefined || v === '') return null
  if (v instanceof Date) return v
  if (typeof v === 'number') return new Date(v)
  const s = String(v).trim()
  const d = new Date(s.replace(' ', 'T'))
  return isNaN(d.getTime()) ? null : d
}

/** 2026-11-02 09:20 */
export function fmtTime(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** 2026-11-02 */
export function fmtDate(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

/** 11-02 */
export function fmtDay(v) {
  const d = toDate(v)
  if (!d) return '—'
  return `${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

/** 3 天前 */
export function fromNow(v) {
  const d = toDate(v)
  if (!d) return '—'
  const diff = (Date.now() - d.getTime()) / 1000
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + ' 分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + ' 小时前'
  if (diff < 86400 * 30) return Math.floor(diff / 86400) + ' 天前'
  return fmtDate(v)
}

/** 金额：¥ 1,280.00（需求 5.1 金额以字符串传输，前端统一格式化） */
export function money(v) {
  const n = Number(v)
  if (v === null || v === undefined || v === '' || isNaN(n)) return '—'
  return '¥ ' + n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/** 金额取整：¥ 1,280 */
export function money0(v) {
  const n = Number(v)
  if (v === null || v === undefined || v === '' || isNaN(n)) return '—'
  return '¥ ' + n.toLocaleString('zh-CN', { maximumFractionDigits: 2 })
}

/** 短哈希：9f2c41ab…f2e9 */
export function shortHash(v) {
  if (!v) return '—'
  const s = String(v)
  return s.length > 16 ? s.slice(0, 8) + '…' + s.slice(-4) : s
}

/** 月份：2026-11 → 11 月 */
export function monthLabel(m) {
  if (!m) return '—'
  const parts = String(m).split('-')
  return parts.length === 2 ? `${Number(parts[1])} 月` : m
}

export const USAGE_LABEL = { 1: '个人授权', 2: '商用授权', 3: '买断授权' }
export const USAGE_SHORT = { 1: '个人', 2: '商用', 3: '买断' }

/** 角色中文名：登录、用户管理、公告范围等多处复用，统一放这里 */
export const ROLE_LABEL = {
  OPERATOR: '平台运营',
  PHOTOGRAPHER: '摄影师',
  CLIENT: '商用客户'
}

export const ARTWORK_STATUS = ['待审', '已登记', '驳回']
export const ARTWORK_TAG = ['wait', 'ok', 'bad']

export const ORDER_STATUS = ['待付款', '已付款', '已发证']
export const ORDER_TAG = ['wait', 'info', 'ok']

export const REPORT_STATUS = ['待处理', '已核实', '驳回']
export const REPORT_TAG = ['wait', 'ok', 'bad']

export const SETTLE_STATUS = ['待确认', '已打款']
export const SETTLE_TAG = ['wait', 'ok']

export const NOTICE_STATUS = ['草稿', '已发布', '已下线']
export const NOTICE_TAG = ['gray', 'ok', 'bad']

/** 授权期限文案：买断不限期 */
export function periodText(usageType, months) {
  if (usageType === 3) return '不限期'
  return months ? months + ' 个月' : '—'
}
