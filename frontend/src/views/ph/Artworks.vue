<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="作品名 / 城市" clearable style="width: 220px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="待审" :value="0" />
        <el-option label="已登记" :value="1" />
        <el-option label="驳回" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Upload" @click="router.push('/ph/upload')">上传登记</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="作品" min-width="240">
        <template #default="{ row }">
          <div style="display: flex; gap: 10px; align-items: center">
            <img :src="row.previewUrl" class="thumb lg" alt="" />
            <div>
              <div class="cell-title">{{ row.title }}</div>
              <div class="cell-sub">{{ row.city }} · {{ row.style }} · {{ fmtDate(row.shotDate) }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="哈希" min-width="140">
        <template #default="{ row }"><span class="hash">{{ shortHash(row.fileHash) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="130">
        <template #default="{ row }">
          <span class="tag" :class="ARTWORK_TAG[row.status]">{{ ARTWORK_STATUS[row.status] }}</span>
          <div v-if="row.rejectReason" class="cell-sub" style="color: var(--bad)">{{ row.rejectReason }}</div>
        </template>
      </el-table-column>
      <el-table-column label="授权" width="110">
        <template #default="{ row }">
          <span class="tag" :class="row.licenseCount ? 'gold' : 'wait'">{{ row.licenseCount ? '已定价' : '未定价' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="浏览" prop="viewCount" width="80" />
      <el-table-column label="操作" width="150" align="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="primary" @click="router.push('/ph/licenses')">定价</el-button>
          <el-button link type="primary" @click="detail(row)">详情</el-button>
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
        @size-change="search"
      />
    </div>
  </div>

  <el-dialog v-model="visible" title="作品详情" width="640px">
    <div v-if="current" style="display: flex; gap: 16px">
      <img :src="current.previewUrl" style="width: 260px; border-radius: 10px" alt="" />
      <div style="flex: 1">
        <div class="serif" style="font-size: 19px">{{ current.title }}</div>
        <div class="meta-list" style="margin-top: 8px">
          <div class="row"><span>登记号</span><b>{{ current.artworkNo }}</b></div>
          <div class="row"><span>拍摄地</span><b>{{ current.city }}</b></div>
          <div class="row"><span>风格</span><b>{{ current.style }}</b></div>
          <div class="row"><span>拍摄日期</span><b>{{ fmtDate(current.shotDate) }}</b></div>
          <div class="row"><span>机身镜头</span><b>{{ current.cameraModel || '—' }}</b></div>
          <div class="row"><span>状态</span><b>{{ ARTWORK_STATUS[current.status] }}</b></div>
          <div class="row"><span>原图哈希</span><span class="hash">{{ current.fileHash }}</span></div>
          <div v-if="current.rejectReason" class="row"><span>驳回原因</span><b style="color: var(--bad)">{{ current.rejectReason }}</b></div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Upload } from '@element-plus/icons-vue'
import { api } from '../../api'
import { ARTWORK_STATUS, ARTWORK_TAG, fmtDate, shortHash } from '../../utils/format'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const visible = ref(false)
const current = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })

async function load() {
  loading.value = true
  try {
    const data = await api.artwork.my({ ...query })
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

function detail(row) {
  current.value = row
  visible.value = true
}

onMounted(load)
</script>
