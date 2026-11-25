<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="公告标题" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
        <el-option label="已下线" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Bell" @click="openDialog()">发布公告</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="标题" min-width="260">
        <template #default="{ row }">
          <div class="cell-title">{{ row.title }}</div>
          <div class="cell-sub">{{ (row.content || '').slice(0, 40) }}…</div>
        </template>
      </el-table-column>
      <el-table-column label="目标角色" width="120">
        <template #default="{ row }">{{ row.targetRole ? ROLE_LABEL[row.targetRole] : '全体' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="NOTICE_TAG[row.publishStatus]">{{ NOTICE_STATUS[row.publishStatus] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" min-width="140">
        <template #default="{ row }">{{ fmtTime(row.publishAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        background
        @current-change="load"
      />
    </div>
  </div>

  <el-dialog v-model="visible" :title="form.id ? '编辑公告' : '发布公告'" width="600px">
    <el-form :model="form" label-width="88px">
      <el-form-item label="标题">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="目标角色">
        <el-select v-model="form.targetRole" style="width: 100%" clearable placeholder="留空表示全体">
          <el-option label="全体" value="" />
          <el-option label="摄影师" value="PHOTOGRAPHER" />
          <el-option label="商用客户" value="CLIENT" />
        </el-select>
      </el-form-item>
      <el-form-item label="正文">
        <el-input v-model="form.content" type="textarea" :rows="6" placeholder="支持纯文本，换行会保留" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.publishStatus">
          <el-radio :label="0">存为草稿</el-radio>
          <el-radio :label="1">立即发布</el-radio>
          <el-radio :label="2">下线</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { NOTICE_STATUS, NOTICE_TAG, ROLE_LABEL, fmtTime } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const visible = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })
const form = reactive({ id: null, title: '', content: '', targetRole: '', publishStatus: 1 })

async function load() {
  loading.value = true
  try {
    const data = await api.ops.notices({ ...query })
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
    title: row ? row.title : '',
    content: row ? row.content : '',
    targetRole: row ? row.targetRole || '' : '',
    publishStatus: row ? row.publishStatus : 1
  })
  visible.value = true
}

async function save() {
  if (!form.title) {
    ElMessage.warning('请填写公告标题')
    return
  }
  await api.ops.saveNotice({ ...form })
  ElMessage.success('已保存')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除公告《${row.title}》？`, '删除公告', { type: 'warning' })
  await api.ops.deleteNotice(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
