<template>
  <div class="card">
    <div class="toolbar">
      <el-select v-model="month" placeholder="选择账期" style="width: 160px" @change="load">
        <el-option v-for="m in months" :key="m" :label="m" :value="m" />
      </el-select>
      <el-button type="primary" :icon="Coin" :loading="generating" @click="generate">生成结算单</el-button>
      <div class="spacer"></div>
      <span class="pill line">摄影师 80% · 平台 20%</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="摄影师" min-width="150">
        <template #default="{ row }">
          <div class="cell-title">{{ row.photographerName }}</div>
          <div class="cell-sub">P{{ 1000 + row.photographerId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="账期" prop="month" min-width="100" />
      <el-table-column label="订单数" prop="orderCount" min-width="90" />
      <el-table-column label="成交额" min-width="120">
        <template #default="{ row }">{{ money(row.amount) }}</template>
      </el-table-column>
      <el-table-column label="摄影师分成" min-width="130">
        <template #default="{ row }"><b style="color: #8f6616">{{ money(row.photographerFee) }}</b></template>
      </el-table-column>
      <el-table-column label="平台服务费" min-width="120">
        <template #default="{ row }">{{ money(row.platformFee) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <span class="tag" :class="SETTLE_TAG[row.status]">{{ SETTLE_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="打款时间" min-width="130">
        <template #default="{ row }">{{ fmtTime(row.payTime) }}</template>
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

  <div class="card">
    <div class="card-title">结算规则<span class="sub">需求 3.3</span></div>
    <div class="muted" style="line-height: 2">
      1. 按月归集：以订单「已付款 / 已发证」时间为归属月份，待付款订单不计入；<br />
      2. 分成比例：摄影师 80%，平台 20%（含支付通道费与运营成本）；<br />
      3. 打款节奏：每月生成结算单，摄影师在收益结算页确认后打款；<br />
      4. 争议处理：侵权投诉核实成立的作品，其对应授权已暂停，后续收益自动停止累计。
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Coin } from '@element-plus/icons-vue'
import { api } from '../../api'
import { SETTLE_STATUS, SETTLE_TAG, fmtTime, money } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const generating = ref(false)
const month = ref('')
const query = reactive({ page: 1, size: 10 })

const months = computed(() => {
  const out = []
  const now = new Date()
  for (let i = 0; i < 7; i++) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    out.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`)
  }
  return out
})

async function load() {
  loading.value = true
  try {
    const data = await api.stat.settlements({ ...query, month: month.value || undefined })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function generate() {
  if (!month.value) {
    ElMessage.warning('请先选择账期')
    return
  }
  generating.value = true
  try {
    const res = await api.stat.generate({ month: month.value })
    ElMessage.success(`已生成 ${res.month} 结算单：新增 ${res.created} 条，更新 ${res.updated} 条`)
    load()
  } finally {
    generating.value = false
  }
}

onMounted(async () => {
  const d = new Date()
  d.setMonth(d.getMonth() - 1)
  month.value = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
  load()
})
</script>
