<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="订单号 / 作品 / 摄影师" clearable style="width: 250px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px" @change="search">
        <el-option label="待付款" :value="0" />
        <el-option label="已付款" :value="1" />
        <el-option label="已发证" :value="2" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <div class="spacer"></div>
      <span class="pill line">共 {{ total }} 笔授权订单</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="订单号" min-width="150">
        <template #default="{ row }"><span class="hash">{{ row.orderNo }}</span></template>
      </el-table-column>
      <el-table-column label="作品" min-width="210">
        <template #default="{ row }">
          <div style="display: flex; gap: 9px; align-items: center">
            <img :src="row.previewUrl" class="thumb" alt="" />
            <div>
              <div class="cell-title">{{ row.artworkTitle }}</div>
              <div class="cell-sub">{{ row.city }} · {{ row.photographerName }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="档位" width="100">
        <template #default="{ row }">
          <span class="tag gold">{{ USAGE_LABEL[row.usageType] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="授权期限" width="110">
        <template #default="{ row }">{{ periodText(row.usageType, row.periodMonths) }}</template>
      </el-table-column>
      <el-table-column label="使用场景" min-width="180">
        <template #default="{ row }">
          <div class="cell-sub" style="line-height: 1.6">{{ row.usageDesc }}</div>
        </template>
      </el-table-column>
      <el-table-column label="金额" width="110">
        <template #default="{ row }">{{ money(row.amount) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="95">
        <template #default="{ row }">
          <span class="tag" :class="ORDER_TAG[row.status]">{{ ORDER_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" width="130">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="primary" link @click="pay(row)">去支付</el-button>
          <el-button v-if="row.status === 2" type="primary" link @click="download(row)">授权书</el-button>
          <el-button link @click="openDetail(row)">详情</el-button>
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

    <el-dialog v-model="detailVisible" title="授权订单详情" width="560px">
      <div v-if="current">
        <div class="rowline"><span>订单号</span><b class="hash">{{ current.orderNo }}</b></div>
        <div class="rowline"><span>作品编号</span><b class="hash">{{ current.artworkNo }}</b></div>
        <div class="rowline"><span>作品名称</span><b>{{ current.artworkTitle }}</b></div>
        <div class="rowline"><span>摄影师</span><b>{{ current.photographerName }}</b></div>
        <div class="rowline"><span>授权档位</span><b>{{ USAGE_LABEL[current.usageType] }}</b></div>
        <div class="rowline"><span>授权期限</span><b>{{ periodText(current.usageType, current.periodMonths) }}</b></div>
        <div class="rowline"><span>生效日期</span><b>{{ fmtDate(current.startDate) }}</b></div>
        <div class="rowline"><span>到期日期</span><b>{{ current.usageType === 3 ? '不限期' : fmtDate(current.expireDate) }}</b></div>
        <div class="rowline"><span>支付时间</span><b>{{ fmtTime(current.payTime) }}</b></div>
        <div class="rowline"><span>订单金额</span><b style="color: #8f6616">{{ money(current.amount) }}</b></div>
        <div style="margin-top: 12px">
          <div class="muted" style="font-size: 11px; margin-bottom: 4px">使用场景</div>
          <div style="font-size: 12px; line-height: 1.9; color: #3a4a4f">{{ current.usageDesc }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="current && current.status === 2" type="primary" @click="download(current)">下载授权书</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../../api'
import { ORDER_STATUS, ORDER_TAG, USAGE_LABEL, fmtDate, fmtTime, money, periodText } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const current = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })

async function load() {
  loading.value = true
  try {
    const d = await api.order.my({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status === null || query.status === '' ? undefined : query.status
    })
    rows.value = d.records || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

async function pay(row) {
  await ElMessageBox.confirm(`确认支付 ${money(row.amount)}？支付后立即签发授权书。`, '支付确认', { type: 'info' })
  await api.order.pay(row.orderNo)
  ElMessage.success('支付成功，授权书已签发')
  load()
}

async function download(row) {
  const html = await api.license.certHtml(row.orderNo)
  const url = URL.createObjectURL(new Blob([html], { type: 'text/html;charset=utf-8' }))
  window.open(url, '_blank')
  setTimeout(() => URL.revokeObjectURL(url), 60000)
}

function openDetail(row) {
  current.value = row
  detailVisible.value = true
}

onMounted(load)
</script>
