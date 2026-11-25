<template>
  <div class="kpi-row">
    <div class="kpi">
      <div class="lbl">待结算</div>
      <div class="num g">{{ money0(waiting) }}</div>
      <div class="foot">最新账期 {{ rows[0] ? rows[0].month : '—' }}</div>
    </div>
    <div class="kpi">
      <div class="lbl">累计已结算</div>
      <div class="num">{{ money0(paid) }}</div>
      <div class="foot">摄影师分成 80%</div>
    </div>
    <div class="kpi">
      <div class="lbl">平台服务费</div>
      <div class="num o">20%</div>
      <div class="foot">含支付通道与运营成本</div>
    </div>
    <div class="kpi">
      <div class="lbl">累计成交额</div>
      <div class="num">{{ money0(totalAmount) }}</div>
      <div class="foot">{{ totalCount }} 笔已付款订单</div>
    </div>
  </div>

  <div class="card">
    <div class="card-title">结算明细<span class="sub">按月归集，已发证订单计入</span></div>
    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="账期" prop="month" min-width="110" />
      <el-table-column label="订单数" prop="orderCount" min-width="90" />
      <el-table-column label="成交额" min-width="130">
        <template #default="{ row }">{{ money(row.amount) }}</template>
      </el-table-column>
      <el-table-column label="摄影师分成 80%" min-width="150">
        <template #default="{ row }"><b style="color: #8f6616">{{ money(row.photographerFee) }}</b></template>
      </el-table-column>
      <el-table-column label="平台服务费" min-width="130">
        <template #default="{ row }">{{ money(row.platformFee) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <span class="tag" :class="SETTLE_TAG[row.status]">{{ SETTLE_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="打款时间" min-width="140">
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
    <div class="card-title">结算说明</div>
    <div class="muted" style="line-height: 2">
      1. 每条结算单由平台运营在月初生成，统计口径为上上月 1 日至月末的「已付款 / 已发证」订单；<br />
      2. 摄影师分成比例 80%，平台服务费 20%；<br />
      3. 若对金额有异议，请在「授权销售」页导出明细核对后联系运营；<br />
      4. 侵权投诉核实成立的作品，其授权已暂停，不再产生新的收益。
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from '../../api'
import { SETTLE_STATUS, SETTLE_TAG, fmtTime, money, money0 } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10 })

const waiting = computed(() => rows.value.filter((r) => r.status === 0).reduce((s, r) => s + Number(r.photographerFee), 0))
const paid = computed(() => rows.value.filter((r) => r.status === 1).reduce((s, r) => s + Number(r.photographerFee), 0))
const totalAmount = computed(() => rows.value.reduce((s, r) => s + Number(r.amount), 0))
const totalCount = computed(() => rows.value.reduce((s, r) => s + Number(r.orderCount), 0))

async function load() {
  loading.value = true
  try {
    const data = await api.stat.settlements({ ...query })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
