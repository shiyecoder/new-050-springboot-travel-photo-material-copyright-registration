<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="姓名 / 账号 / 手机号" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.roleCode" placeholder="全部角色" clearable style="width: 180px" @change="search">
        <el-option label="平台运营" value="OPERATOR" />
        <el-option label="摄影师" value="PHOTOGRAPHER" />
        <el-option label="商用客户" value="CLIENT" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="正常" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增用户</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="用户" min-width="180">
        <template #default="{ row }">
          <div style="display: flex; gap: 10px; align-items: center">
            <img :src="row.avatar" class="thumb" style="width: 32px; height: 32px; border-radius: 50%" alt="" />
            <div>
              <div class="cell-title">{{ row.realName || '未填写' }}</div>
              <div class="cell-sub">{{ row.username }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="角色" width="120">
        <template #default="{ row }">
          <span class="tag" :class="row.roleCode === 'OPERATOR' ? 'gold' : 'info'">{{ ROLE_LABEL[row.roleCode] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="手机号" prop="phone" min-width="130" />
      <el-table-column label="城市" prop="city" min-width="100" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <span class="tag" :class="row.status === 1 ? 'ok' : 'bad'">{{ row.status === 1 ? '正常' : '禁用' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" min-width="140">
        <template #default="{ row }">{{ fmtTime(row.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="primary" @click="resetPwd(row)">重置密码</el-button>
          <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="toggle(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        background
        @current-change="load"
        @size-change="search"
      />
    </div>
  </div>

  <el-dialog v-model="visible" :title="form.id ? '编辑用户' : '新增用户'" width="520px">
    <el-form :model="form" label-width="88px">
      <el-form-item label="账号">
        <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录账号，至少 3 位" />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.roleCode" style="width: 100%">
          <el-option label="平台运营" value="OPERATOR" />
          <el-option label="摄影师" value="PHOTOGRAPHER" />
          <el-option label="商用客户" value="CLIENT" />
        </el-select>
      </el-form-item>
      <el-form-item label="姓名 / 企业">
        <el-input v-model="form.realName" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="所在城市">
        <el-input v-model="form.city" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.intro" />
      </el-form-item>
      <div class="muted" style="padding-left: 88px">新增用户默认密码 123456，首次登录后请提醒其修改。</div>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { ROLE_LABEL, fmtTime } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', roleCode: '', status: null })
const form = reactive({ id: null, username: '', roleCode: 'PHOTOGRAPHER', realName: '', phone: '', city: '', intro: '' })

async function load() {
  loading.value = true
  try {
    const data = await api.ops.users({ ...query })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function openDialog(row) {
  Object.assign(form, {
    id: row ? row.id : null,
    username: row ? row.username : '',
    roleCode: row ? row.roleCode : 'PHOTOGRAPHER',
    realName: row ? row.realName : '',
    phone: row ? row.phone : '',
    city: row ? row.city : '',
    intro: row ? row.intro : ''
  })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    await api.ops.saveUser({ ...form })
    ElMessage.success('已保存')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function resetPwd(row) {
  await ElMessageBox.confirm(`将 ${row.realName || row.username} 的密码重置为 123456？`, '重置密码', { type: 'warning' })
  await api.ops.resetPwd(row.id)
  ElMessage.success('密码已重置为 123456')
}

async function toggle(row) {
  await ElMessageBox.confirm(`确认${row.status === 1 ? '禁用' : '启用'} ${row.realName || row.username}？`, '提示', {
    type: 'warning'
  })
  await api.ops.userStatus(row.id, { status: row.status === 1 ? 0 : 1 })
  ElMessage.success('已更新')
  load()
}

onMounted(load)
</script>
