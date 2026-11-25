<template>
  <div class="grid-13">
    <div class="card" style="text-align: center">
      <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
        <img :src="avatar" style="width: 86px; height: 86px; border-radius: 50%; object-fit: cover; margin: 6px auto 12px" alt="头像" />
      </el-upload>
      <div class="serif" style="font-size: 18px">{{ form.realName || state.user?.username }}</div>
      <div class="muted">{{ roleLabel }} · {{ form.city || '未填写城市' }}</div>
      <div style="margin-top: 10px">
        <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
          <el-button size="small">更换头像</el-button>
        </el-upload>
      </div>
      <div class="rowline" style="margin-top: 16px"><span>账号</span><b>{{ state.user?.username }}</b></div>
      <div class="rowline"><span>角色</span><span class="tag gold">{{ roleLabel }}</span></div>
      <div class="rowline"><span>入驻时间</span><b>{{ fmtDate(state.user?.createTime) }}</b></div>
    </div>

    <div>
      <div class="card">
        <div class="card-title">个人资料</div>
        <div class="form-grid" style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px 22px">
          <div class="field">
            <div class="muted" style="margin-bottom: 4px">姓名 / 企业名称</div>
            <el-input v-model="form.realName" />
          </div>
          <div class="field">
            <div class="muted" style="margin-bottom: 4px">手机号</div>
            <el-input v-model="form.phone" />
          </div>
          <div class="field">
            <div class="muted" style="margin-bottom: 4px">所在城市</div>
            <el-input v-model="form.city" />
          </div>
          <div class="field">
            <div class="muted" style="margin-bottom: 4px">
              {{ state.user?.roleCode === 'CLIENT' ? '常用投放场景' : '擅长题材 / 简介' }}
            </div>
            <el-input v-model="form.intro" />
          </div>
        </div>
        <div style="margin-top: 16px">
          <el-button type="primary" :loading="saving" @click="save">保存资料</el-button>
        </div>
      </div>

      <div class="card" style="margin-top: 16px">
        <div class="card-title">修改密码</div>
        <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 14px">
          <div>
            <div class="muted" style="margin-bottom: 4px">原密码</div>
            <el-input v-model="pwd.oldPassword" type="password" show-password />
          </div>
          <div>
            <div class="muted" style="margin-bottom: 4px">新密码</div>
            <el-input v-model="pwd.newPassword" type="password" show-password placeholder="至少 6 位" />
          </div>
          <div>
            <div class="muted" style="margin-bottom: 4px">确认新密码</div>
            <el-input v-model="pwd.confirm" type="password" show-password />
          </div>
        </div>
        <el-button type="primary" style="margin-top: 14px" @click="changePassword">更新密码</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { clearSession, patchUser, ROLE_LABEL, state } from '../store/user'
import { fmtDate } from '../utils/format'

const router = useRouter()
const saving = ref(false)
const form = reactive({ realName: '', phone: '', city: '', intro: '', avatar: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const avatar = computed(() => form.avatar || state.user?.avatar || '/uploads/seed/avatar/01.jpg')
const roleLabel = computed(() => ROLE_LABEL[state.user?.roleCode] || '用户')

async function uploadAvatar({ file }) {
  const res = await api.upload(file, 'avatar')
  form.avatar = res.url
  await api.auth.updateProfile({ avatar: res.url })
  patchUser({ avatar: res.url })
  ElMessage.success('头像已更新')
}

async function save() {
  saving.value = true
  try {
    await api.auth.updateProfile(form)
    patchUser(form)
    ElMessage.success('资料已保存')
  } finally {
    saving.value = false
  }
}

async function changePassword() {
  if (!pwd.newPassword || pwd.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwd.newPassword !== pwd.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  await api.auth.password({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
  ElMessage.success('密码已更新，请重新登录')
  clearSession()
  router.push('/login')
}

onMounted(async () => {
  const p = await api.auth.profile()
  Object.assign(form, {
    realName: p.realName || '',
    phone: p.phone || '',
    city: p.city || '',
    intro: p.intro || '',
    avatar: p.avatar || ''
  })
  patchUser(p)
})
</script>
