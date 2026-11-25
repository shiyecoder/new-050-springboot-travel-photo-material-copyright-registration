<template>
  <div class="login-wrap">
    <div class="login-art">
      <img :src="bg" alt="旅拍作品" />
      <div class="mask"></div>
      <div class="art-txt">
        <h1>每一次按下快门<br />都值得被证明</h1>
        <p>
          原图哈希存证 · 权属审核 · 授权线上签发<br />
          让旅拍作品从「发出去就被盗」变成「可检索、可授权、可举证」
        </p>
        <div style="display: flex; gap: 26px; margin-top: 22px; font-size: 11px; color: #cfe0e3">
          <span>原图哈希唯一存证</span>
          <span>授权书即时签发</span>
          <span>摄影师分成 80%</span>
        </div>
      </div>
    </div>

    <div class="login-form">
      <div class="login-brand">
        <div class="brand-logo">版</div>
        <div>
          <div class="brand-name">旅拍版权</div>
          <div class="brand-sub">LICENSED TRAVEL PHOTO</div>
        </div>
      </div>

      <div class="login-box">
        <h2>欢迎回来</h2>
        <div class="sub">登录旅拍素材版权登记与授权系统</div>

        <div class="role-tabs">
          <div v-for="r in roles" :key="r.code" :class="{ on: role === r.code }" @click="pickRole(r)">
            {{ r.label }}
          </div>
        </div>

        <el-form @submit.prevent="submit">
          <el-form-item>
            <el-input v-model="form.username" size="large" placeholder="账号 / 手机号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              placeholder="密码"
              :prefix-icon="Lock"
              @keyup.enter="submit"
            />
          </el-form-item>
          <el-button type="primary" size="large" style="width: 100%; height: 42px" :loading="loading" @click="submit">
            登 录
          </el-button>
        </el-form>

        <div class="login-caps">
          <div class="cap">
            <el-icon><Lock /></el-icon>
            <span>原图哈希存证</span>
          </div>
          <div class="cap">
            <el-icon><DocumentChecked /></el-icon>
            <span>登记审核留痕</span>
          </div>
          <div class="cap">
            <el-icon><Tickets /></el-icon>
            <span>授权书即签发</span>
          </div>
        </div>

        <div class="login-foot">
          还没有账号？<a style="color: var(--primary-2); cursor: pointer" @click="registerVisible = true">注册摄影师 / 商用客户</a><br />
          演示账号　平台运营 admin / admin123　摄影师 ph01 / 123456　客户 cl01 / 123456
        </div>
      </div>
    </div>

    <el-dialog v-model="registerVisible" title="注册账号" width="480px">
      <el-form :model="reg" label-width="88px">
        <el-form-item label="角色">
          <el-radio-group v-model="reg.roleCode">
            <el-radio label="PHOTOGRAPHER">摄影师</el-radio>
            <el-radio label="CLIENT">商用客户</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="reg.username" placeholder="至少 3 位，登录用" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="reg.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item :label="reg.roleCode === 'CLIENT' ? '企业名称' : '真实姓名'">
          <el-input v-model="reg.realName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="reg.phone" placeholder="用于联系与找回" />
        </el-form-item>
        <el-form-item label="所在城市">
          <el-input v-model="reg.city" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="regLoading" @click="doRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DocumentChecked, Lock, Tickets, User } from '@element-plus/icons-vue'
import bg from '../assets/login-bg.jpg'
import { api } from '../api'
import { homeOf, setSession } from '../store/user'

const router = useRouter()
const route = useRoute()

const roles = [
  { code: 'PHOTOGRAPHER', label: '摄影师', demo: 'ph01' },
  { code: 'CLIENT', label: '商用客户', demo: 'cl01' },
  { code: 'OPERATOR', label: '平台运营', demo: 'admin' }
]
const role = ref('PHOTOGRAPHER')
const form = reactive({ username: 'ph01', password: '123456' })
const loading = ref(false)
const registerVisible = ref(false)
const regLoading = ref(false)
const reg = reactive({ roleCode: 'PHOTOGRAPHER', username: '', password: '', realName: '', phone: '', city: '' })

function pickRole(r) {
  role.value = r.code
  form.username = r.demo
  form.password = r.code === 'OPERATOR' ? 'admin123' : '123456'
}

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const data = await api.auth.login({ username: form.username.trim(), password: form.password })
    setSession(data.token, data.userInfo)
    ElMessage.success('欢迎回来，' + (data.userInfo.realName || data.userInfo.username))
    const target = route.query.redirect || homeOf(data.userInfo.roleCode)
    router.push(target)
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  if (!reg.username || reg.username.length < 3) {
    ElMessage.warning('账号至少 3 位')
    return
  }
  if (!reg.password || reg.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  regLoading.value = true
  try {
    await api.auth.register(reg)
    ElMessage.success('注册成功，请使用新账号登录')
    registerVisible.value = false
    role.value = reg.roleCode
    form.username = reg.username
    form.password = reg.password
  } finally {
    regLoading.value = false
  }
}
</script>
