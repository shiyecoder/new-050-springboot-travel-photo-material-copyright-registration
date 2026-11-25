import { reactive } from 'vue'

/**
 * 极简登录态仓库：令牌与用户资料存 localStorage，刷新不丢；角色决定落地页与布局。
 */
const TOKEN_KEY = 'lvpai_token'
const USER_KEY = 'lvpai_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

export function setSession(token, user) {
  state.token = token
  state.user = user
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function patchUser(patch) {
  state.user = { ...(state.user || {}), ...patch }
  localStorage.setItem(USER_KEY, JSON.stringify(state.user))
}

export function clearSession() {
  state.token = ''
  state.user = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export { ROLE_LABEL } from '../utils/format'

/** 各角色登录后的默认落地页 */
export function homeOf(roleCode) {
  if (roleCode === 'OPERATOR') return '/ops/dashboard'
  if (roleCode === 'PHOTOGRAPHER') return '/ph/home'
  return '/cl/home'
}
