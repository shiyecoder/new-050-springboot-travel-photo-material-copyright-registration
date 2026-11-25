<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="投诉号 / 作品 / 链接" clearable style="width: 240px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="待处理" :value="0" />
        <el-option label="已核实" :value="1" />
        <el-option label="驳回" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <span class="pill line">待处理 {{ pendingCount }} 件</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="投诉号" min-width="150">
        <template #default="{ row }"><span class="hash">{{ row.reportNo }}</span></template>
      </el-table-column>
      <el-table-column label="作品" min-width="190">
        <template #default="{ row }">
          <div style="display: flex; gap: 9px; align-items: center">
            <img :src="row.previewUrl" class="thumb" alt="" />
            <div>
              <div class="cell-title">{{ row.artworkTitle }}</div>
              <div class="cell-sub">{{ row.artworkNo }} · {{ row.reporterName }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="侵权链接" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          <div style="overflow: hidden; text-overflow: ellipsis; white-space: nowrap">
            <a :href="row.url" target="_blank" style="color: var(--primary-2)">{{ row.url }}</a>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="哈希比对" width="120">
        <template #default="{ row }">
          <span class="tag" :class="row.hashMatch === 1 ? 'bad' : ''">{{ row.hashMatch === 1 ? '一致' : '不一致' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="REPORT_TAG[row.status]">{{ REPORT_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" min-width="130">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">举证详情</el-button>
          <el-button v-if="row.status === 0" link type="primary" @click="handle(row, 1)">核实</el-button>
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

  <el-dialog v-model="visible" title="侵权举证详情" width="620px">
    <div v-if="current">
      <div class="rowline"><span>投诉号</span><b class="hash">{{ current.reportNo }}</b></div>
      <div class="rowline"><span>作品</span><b>{{ current.artworkTitle }}（{{ current.artworkNo }}）</b></div>
      <div class="rowline"><span>投诉人</span><b>{{ current.reporterName }}</b></div>
      <div class="rowline"><span>侵权链接</span><a :href="current.url" target="_blank" style="color: var(--primary-2)">{{ current.url }}</a></div>
      <div class="rowline"><span>证据说明</span><span style="max-width: 380px; text-align: right">{{ current.evidence || '—' }}</span></div>
      <div style="margin-top: 14px">
        <div class="muted" style="margin-bottom: 6px">哈希比对（举证辅助认定）</div>
        <div class="rowline"><span>登记哈希</span><span class="hash">{{ current.registeredHash }}</span></div>
        <div class="rowline"><span>投诉方哈希</span><span class="hash">{{ current.suspectHash || '未提供' }}</span></div>
        <div class="rowline">
          <span>比对结果</span>
          <b :style="{ color: current.hashMatch === 1 ? 'var(--bad)' : 'var(--ink-3)' }">
            {{ current.hashMatch === 1 ? '完全一致，可作为初步举证' : '不一致，需人工核验' }}
          </b>
        </div>
      </div>
      <div v-if="current.handleNote" class="rowline"><span>处理结论</span><b>{{ current.handleNote }}</b></div>
    </div>
    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
      <el-button v-if="current && current.status === 0" plain type="danger" @click="handle(current, 2)">驳回</el-button>
      <el-button v-if="current && current.status === 0" type="primary" @click="handle(current, 1)">核实成立</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { REPORT_STATUS, REPORT_TAG, fmtTime } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })
const visible = ref(false)
const current = ref(null)
const pendingCount = computed(() => rows.value.filter((r) => r.status === 0).length)

async function load() {
  loading.value = true
  try {
    const data = await api.infringe.list({ ...query })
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

function open(row) {
  current.value = row
  visible.value = true
}

async function handle(row, status) {
  if (status === 1) {
    const r = await ElMessageBox.prompt('请填写核实结论（将暂停该作品的在售授权）', '核实成立', {
      inputValue: '已核实，侵权方已下架，对应授权暂停销售',
      inputValidator: (v) => (v && v.length >= 4 ? true : '请填写核实结论')
    }).catch(() => null)
    if (!r) return
    await api.infringe.handle(row.id, { status: 1, handleNote: r.value })
    ElMessage.success('已核实，作品授权已暂停')
  } else {
    const r = await ElMessageBox.prompt('请填写驳回理由', '驳回投诉', {
      inputPlaceholder: '例：哈希不一致，无法认定为同一原图',
      inputValidator: (v) => (v && v.length >= 4 ? true : '请填写驳回理由')
    }).catch(() => null)
    if (!r) return
    await api.infringe.handle(row.id, { status: 2, handleNote: r.value })
    ElMessage.success('已驳回')
  }
  visible.value = false
  load()
}

onMounted(load)
</script>
