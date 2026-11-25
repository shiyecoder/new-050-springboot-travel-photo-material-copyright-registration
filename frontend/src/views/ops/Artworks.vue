<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="作品名 / 摄影师 / 城市" clearable style="width: 240px" @keyup.enter="search" />
      <el-select v-model="query.city" placeholder="全部城市" clearable filterable style="width: 200px" @change="search">
        <el-option v-for="c in cities" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="query.style" placeholder="全部风格" clearable style="width: 150px" @change="search">
        <el-option v-for="s in ['风光', '人文', '街拍', '建筑']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="待审" :value="0" />
        <el-option label="已登记" :value="1" />
        <el-option label="驳回 / 已下架" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <span class="pill line">共 {{ total }} 件</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="作品" min-width="230">
        <template #default="{ row }">
          <div style="display: flex; gap: 10px; align-items: center">
            <img :src="row.previewUrl" class="thumb lg" alt="" />
            <div>
              <div class="cell-title">{{ row.title }}</div>
              <div class="cell-sub">{{ row.artworkNo }} · {{ row.city }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="摄影师" prop="photographerName" min-width="90" />
      <el-table-column label="风格" prop="style" min-width="80" />
      <el-table-column label="商用起价" min-width="110">
        <template #default="{ row }">{{ row.minPrice ? money(row.minPrice) : '未定价' }}</template>
      </el-table-column>
      <el-table-column label="授权档位" min-width="100">
        <template #default="{ row }">{{ row.licenseCount || 0 }} 档</template>
      </el-table-column>
      <el-table-column label="浏览" prop="viewCount" min-width="80" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <span class="tag" :class="ARTWORK_TAG[row.status]">{{ ARTWORK_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="detail(row)">详情</el-button>
          <el-button v-if="row.status === 1" link type="danger" @click="offline(row)">下架</el-button>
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

  <el-dialog v-model="visible" title="作品详情" width="700px">
    <div v-if="current" style="display: flex; gap: 18px">
      <img :src="current.previewUrl" style="width: 280px; border-radius: 10px" alt="" />
      <div style="flex: 1">
        <div class="serif" style="font-size: 19px">{{ current.title }}</div>
        <div class="muted">{{ current.city }} · {{ current.style }} · {{ current.photographerName }}</div>
        <div class="meta-list" style="margin-top: 10px">
          <div class="row"><span>登记号</span><b>{{ current.artworkNo }}</b></div>
          <div class="row"><span>拍摄日期</span><b>{{ fmtDate(current.shotDate) }}</b></div>
          <div class="row"><span>机身镜头</span><b>{{ current.cameraModel || '—' }}</b></div>
          <div class="row"><span>原图哈希</span><span class="hash">{{ current.fileHash }}</span></div>
          <div class="row"><span>审核时间</span><b>{{ fmtTime(current.auditTime) }}</b></div>
          <div v-if="current.rejectReason" class="row"><span>驳回原因</span><b style="color: var(--bad)">{{ current.rejectReason }}</b></div>
        </div>
        <div style="display: flex; gap: 8px; margin-top: 14px">
          <span v-for="l in licenses" :key="l.id" class="tag gold">
            {{ USAGE_LABEL[l.usageType] }} {{ money0(l.price) }}
          </span>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { ARTWORK_STATUS, ARTWORK_TAG, USAGE_LABEL, fmtDate, fmtTime, money, money0 } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', city: '', style: '', status: null })
const cities = ref([])
const visible = ref(false)
const current = ref(null)
const licenses = ref([])

async function load() {
  loading.value = true
  try {
    const data = await api.artwork.search({ ...query })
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

async function detail(row) {
  current.value = row
  const d = await api.artwork.detail(row.id)
  licenses.value = d.licenses || []
  visible.value = true
}

async function offline(row) {
  const r = await ElMessageBox.prompt('请填写下架原因', '下架作品', {
    inputPlaceholder: '例：权属存疑，配合投诉核查',
    inputValidator: (v) => (v && v.length >= 4 ? true : '请填写至少 4 个字')
  }).catch(() => null)
  if (!r) return
  await api.artwork.offline(row.id, { reason: r.value })
  ElMessage.success('已下架')
  load()
}

onMounted(async () => {
  cities.value = (await api.dict('city')).map((x) => x.value)
  load()
})
</script>
