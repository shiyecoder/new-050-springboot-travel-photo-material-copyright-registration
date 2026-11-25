<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="作品名 / 摄影师 / 城市" clearable style="width: 240px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 160px" @change="search">
        <el-option label="待审" :value="0" />
        <el-option label="已登记" :value="1" />
        <el-option label="驳回" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
      <div class="spacer"></div>
      <span class="pill line">同一原图哈希不可重复登记</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="作品" min-width="230">
        <template #default="{ row }">
          <div style="display: flex; gap: 10px; align-items: center">
            <img :src="row.previewUrl" class="thumb lg" alt="" />
            <div>
              <div class="cell-title">{{ row.title }}</div>
              <div class="cell-sub">{{ row.city }} · {{ row.style }} · {{ row.photographerName }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="原图哈希" min-width="150">
        <template #default="{ row }"><span class="hash">{{ shortHash(row.fileHash) }}</span></template>
      </el-table-column>
      <el-table-column label="拍摄日期" min-width="110">
        <template #default="{ row }">{{ fmtDate(row.shotDate) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="ARTWORK_TAG[row.status]">{{ ARTWORK_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" min-width="130">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="190" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="detail(row)">详情</el-button>
          <el-button v-if="row.status === 0" link type="primary" @click="audit(row, true)">通过</el-button>
          <el-button v-if="row.status === 0" link type="danger" @click="audit(row, false)">驳回</el-button>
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

  <div class="card">
    <div class="card-title">审核要点<span class="sub">需求 3.1 / 3.4</span></div>
    <div class="grid3">
      <div class="price-card"><div class="n">权属核对</div><div class="d">核对拍摄信息与摄影师实名资料，确认作品为本人拍摄。</div></div>
      <div class="price-card"><div class="n">哈希唯一</div><div class="d">同一原图哈希不可重复登记，提交时已做唯一性拦截。</div></div>
      <div class="price-card"><div class="n">合规检查</div><div class="d">人像作品需有肖像授权；涉密、涉敏场景一律驳回。</div></div>
    </div>
  </div>

  <el-dialog v-model="detailVisible" title="作品详情" width="640px">
    <div v-if="current" style="display: flex; gap: 16px">
      <img :src="current.previewUrl" style="width: 240px; border-radius: 10px; object-fit: cover" alt="" />
      <div style="flex: 1">
        <div class="serif" style="font-size: 19px">{{ current.title }}</div>
        <div class="meta-list" style="margin-top: 8px">
          <div class="row"><span>摄影师</span><b>{{ current.photographerName }}</b></div>
          <div class="row"><span>拍摄地</span><b>{{ current.city }}</b></div>
          <div class="row"><span>拍摄日期</span><b>{{ fmtDate(current.shotDate) }}</b></div>
          <div class="row"><span>机身镜头</span><b>{{ current.cameraModel || '—' }}</b></div>
          <div class="row"><span>登记号</span><b>{{ current.artworkNo }}</b></div>
          <div class="row"><span>哈希</span><span class="hash">{{ current.fileHash }}</span></div>
          <div class="row"><span>说明</span><b style="font-weight: 400">{{ current.description || '—' }}</b></div>
        </div>
      </div>
    </div>
    <template #footer>
      <el-button @click="detailVisible = false">关闭</el-button>
      <template v-if="current && current.status === 0">
        <el-button type="danger" plain @click="audit(current, false)">驳回</el-button>
        <el-button type="primary" @click="audit(current, true)">通过登记</el-button>
      </template>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { ARTWORK_STATUS, ARTWORK_TAG, fmtDate, fmtTime, shortHash } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: 0 })
const detailVisible = ref(false)
const current = ref(null)

async function load() {
  loading.value = true
  try {
    const data = await api.artwork.search({ page: query.page, size: query.size, keyword: query.keyword, status: query.status })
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

function reset() {
  query.keyword = ''
  query.status = 0
  search()
}

function detail(row) {
  current.value = row
  detailVisible.value = true
}

async function audit(row, pass) {
  if (pass) {
    await ElMessageBox.confirm(`确认通过《${row.title}》的版权登记？通过后将进入作品库。`, '通过登记', { type: 'warning' })
    await api.artwork.audit(row.id, { pass: true })
    ElMessage.success('已通过，作品进入作品库')
  } else {
    const r = await ElMessageBox.prompt('请填写驳回原因（摄影师可见）', '驳回登记', {
      inputPlaceholder: '例：人像作品缺少肖像授权，请补充后重新提交',
      inputValidator: (v) => (v && v.length >= 4 ? true : '请填写至少 4 个字的驳回原因')
    }).catch(() => null)
    if (!r) return
    await api.artwork.audit(row.id, { pass: false, reason: r.value })
    ElMessage.success('已驳回')
  }
  detailVisible.value = false
  load()
}

onMounted(load)
</script>
