<template>
  <div class="portal">
    <header class="pnav">
      <div class="brand" style="display: flex; align-items: center; gap: 10px">
        <div class="brand-logo">版</div>
        <div>
          <div class="brand-name">旅拍版权</div>
          <div class="brand-sub">LICENSED TRAVEL PHOTO</div>
        </div>
      </div>

      <nav class="links">
        <router-link to="/cl/home" :class="{ on: isOn('/cl/home') }">作品库</router-link>
        <router-link to="/cl/orders" :class="{ on: isOn('/cl/orders') }">我的授权</router-link>
        <router-link to="/cl/certs" :class="{ on: isOn('/cl/certs') }">授权书</router-link>
        <router-link to="/cl/notices" :class="{ on: isOn('/cl/notices') }">公告</router-link>
      </nav>

      <div class="spacer"></div>

      <el-button :icon="Search" @click="router.push('/cl/gallery')">检索作品</el-button>

      <el-dropdown trigger="click" @command="onCommand">
        <div class="puser">
          <img :src="avatar" alt="头像" />
          <span>{{ state.user?.realName || state.user?.username }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人资料</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </header>

    <main class="pbody">
      <slot></slot>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { ArrowDown, Search } from '@element-plus/icons-vue'
import { api } from '../api'
import { clearSession, patchUser, state } from '../store/user'

const route = useRoute()
const router = useRouter()

const avatar = computed(() => state.user?.avatar || '/uploads/seed/avatar/04.jpg')
const isOn = (p) => route.path === p || route.path.startsWith(p + '/')

async function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    await ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' }).catch(() => null)
    await api.auth.logout().catch(() => null)
    clearSession()
    router.push('/login')
  }
}

onMounted(async () => {
  try {
    patchUser(await api.auth.profile())
  } catch (e) {
    /* 拦截器统一处理 */
  }
})
</script>
