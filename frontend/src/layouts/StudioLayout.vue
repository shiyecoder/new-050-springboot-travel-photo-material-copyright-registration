<template>
  <div class="studio">
    <aside class="studio-rail">
      <div class="brand">
        <div class="brand-logo">影</div>
        <div>
          <div class="brand-name">旅拍版权</div>
          <div class="brand-sub">STUDIO</div>
        </div>
      </div>
      <div class="side-role" style="color: #8f6616">
        <span class="dot" style="background: #c9922e; box-shadow: 0 0 0 3px rgba(201, 146, 46, 0.18)"></span>
        摄影师 · {{ state.user?.realName || state.user?.username }}
      </div>

      <nav class="side-nav">
        <template v-for="node in menus" :key="node.id">
          <template v-if="node.children && node.children.length">
            <div class="menu-group">{{ node.name }}</div>
            <div
              v-for="c in node.children"
              :key="c.id"
              class="menu-item"
              :class="{ active: isActive(c.path) }"
              @click="go(c.path)"
            >
              <el-icon><component :is="iconOf(c.icon)" /></el-icon>
              <span>{{ c.name }}</span>
            </div>
          </template>
          <div v-else class="menu-item" :class="{ active: isActive(node.path) }" @click="go(node.path)">
            <el-icon><component :is="iconOf(node.icon)" /></el-icon>
            <span>{{ node.name }}</span>
          </div>
        </template>
      </nav>

      <div class="rail-note">
        已登记作品 {{ stat.registered }} 件<br />
        本月授权 {{ stat.monthOrders }} 笔<br />
        待结算 {{ money(stat.monthIncome) }}
      </div>
    </aside>

    <div class="main" style="background: #fbfaf6">
      <header class="top" style="background: #fffdf8">
        <div>
          <div class="top-title">{{ pageTitle }}</div>
          <div class="top-crumb">摄影师工作室 / {{ pageTitle }}</div>
        </div>
        <div class="top-right">
          <span class="pill line">{{ today }}</span>
          <el-dropdown trigger="click" @command="onCommand">
            <div class="avatar-btn">
              <img :src="avatar" alt="头像" />
              <div>
                <div class="avatar-name">{{ state.user?.realName || state.user?.username }}</div>
                <div class="avatar-role">摄影师</div>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="body">
        <slot></slot>
      </main>
    </div>

    <el-dialog v-model="pwdVisible" title="修改密码" width="440px">
      <el-form :model="pwd" label-width="86px">
        <el-form-item label="原密码">
          <el-input v-model="pwd.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="pwd.confirm" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="changePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowDown, Bell, Coin, Document, Menu as MenuIcon, Odometer, Picture, PriceTag, Warning as Shield, Tickets, Upload, User
} from '@element-plus/icons-vue'
import { api } from '../api'
import { clearSession, patchUser, state } from '../store/user'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()

const ICONS = {
  dashboard: Odometer,
  image: Picture,
  upload: Upload,
  tag: PriceTag,
  order: Tickets,
  coin: Coin,
  shield: Shield,
  bell: Bell,
  log: Document,
  user: User,
  menu: MenuIcon
}

const menus = ref([])
const stat = reactive({ registered: 0, monthOrders: 0, monthIncome: 0 })
const pwdVisible = ref(false)
const pwd = ref({ oldPassword: '', newPassword: '', confirm: '' })

const pageTitle = computed(() => route.meta.title || '工作台')
const avatar = computed(() => state.user?.avatar || '/uploads/seed/avatar/01.jpg')
const today = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
})

const iconOf = (name) => ICONS[name] || Odometer
const isActive = (path) => path && (route.path === path || route.path.startsWith(path + '/'))

function go(path) {
  if (path) router.push(path)
}

async function changePassword() {
  if (!pwd.value.newPassword || pwd.value.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwd.value.newPassword !== pwd.value.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  await api.auth.password({ oldPassword: pwd.value.oldPassword, newPassword: pwd.value.newPassword })
  ElMessage.success('密码已更新，请重新登录')
  pwdVisible.value = false
  clearSession()
  router.push('/login')
}

async function onCommand(cmd) {
  if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'password') {
    pwd.value = { oldPassword: '', newPassword: '', confirm: '' }
    pwdVisible.value = true
  } else if (cmd === 'logout') {
    await ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' }).catch(() => null)
    await api.auth.logout().catch(() => null)
    clearSession()
    router.push('/login')
  }
}

onMounted(async () => {
  try {
    menus.value = await api.auth.menus()
  } catch (e) {
    menus.value = []
  }
  try {
    patchUser(await api.auth.profile())
    Object.assign(stat, await api.stat.photographer())
  } catch (e) {
    /* 拦截器统一处理 */
  }
})
</script>
