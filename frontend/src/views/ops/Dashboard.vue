<template>
  <div class="kpi-row">
    <div class="kpi">
      <div class="lbl">在库作品</div>
      <div class="num">{{ data.artworkTotal || 0 }}</div>
      <div class="foot">已登记 {{ data.registered || 0 }} · 待审 {{ data.pending || 0 }}</div>
    </div>
    <div class="kpi">
      <div class="lbl">累计授权订单</div>
      <div class="num">{{ data.totalOrders || 0 }}</div>
      <div class="foot">含历史已付款订单</div>
    </div>
    <div class="kpi">
      <div class="lbl">本月成交额</div>
      <div class="num g">{{ money0(data.monthAmount) }}</div>
      <div class="foot">{{ data.month }} · {{ data.monthOrders || 0 }} 笔</div>
    </div>
    <div class="kpi">
      <div class="lbl">待处理投诉</div>
      <div class="num o">{{ data.pendingReports || 0 }}</div>
      <div class="foot">核实成立将暂停对应授权</div>
    </div>
  </div>

  <div class="grid-13">
    <div class="card">
      <div class="card-title">授权成交额<span class="sub">近 6 个月（元）</span></div>
      <ChartBox :option="amountOption" height="210px" />
    </div>
    <div class="card">
      <div class="card-title">作品题材分布<span class="sub">按已登记作品统计</span></div>
      <ChartBox :option="styleOption" height="210px" />
    </div>
  </div>

  <div class="grid2">
    <div class="card">
      <div class="card-title">待审登记<span class="sub">按提交时间倒序</span></div>
      <el-table :data="data.recentAudits || []" size="small" style="width: 100%">
        <el-table-column label="作品" min-width="200">
          <template #default="{ row }">
            <div style="display: flex; gap: 9px; align-items: center">
              <img :src="row.previewUrl" class="thumb" alt="" />
              <div>
                <div class="cell-title">{{ row.title }}</div>
                <div class="cell-sub">{{ row.city }} · {{ row.style }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="摄影师" prop="photographerName" min-width="90" />
        <el-table-column label="提交时间" min-width="130">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="audit(row, true)">通过</el-button>
            <el-button link type="danger" @click="audit(row, false)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <div class="card-title">结算进度<span class="sub">按月归集 · 摄影师 80%</span></div>
      <div class="rowline"><span>本期应结</span><b>{{ money(settleTotal) }}</b></div>
      <div class="rowline"><span>已打款</span><b style="color: var(--ok)">{{ money(settlePaid) }}</b></div>
      <div class="rowline"><span>待确认</span><b style="color: var(--warn)">{{ money(settleWait) }}</b></div>
      <div class="rowline"><span>平台服务费</span><b>20%</b></div>
      <ChartBox :option="settleOption" height="150px" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ChartBox from '../../components/ChartBox.vue'
import { api } from '../../api'
import { fmtTime, money, money0, monthLabel } from '../../utils/format'

const data = reactive({})
const settlements = computed(() => data.settlements || [])

const settleTotal = computed(() =>
  settlements.value.reduce((s, x) => s + Number(x.photographerFee || 0), 0)
)
const settlePaid = computed(() =>
  settlements.value.filter((x) => x.status === 1).reduce((s, x) => s + Number(x.photographerFee || 0), 0)
)
const settleWait = computed(() => settleTotal.value - settlePaid.value)

const amountOption = computed(() => {
  const rows = (data.monthly || []).slice(-6)
  return {
    grid: { left: 6, right: 12, top: 24, bottom: 2, containLabel: true },
    xAxis: {
      type: 'category',
      data: rows.map((r) => monthLabel(r.m)),
      axisLine: { lineStyle: { color: '#E5E0D6' } },
      axisTick: { show: false },
      axisLabel: { color: '#8A979C' }
    },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F0ECE3' } }, axisLabel: { color: '#8A979C' } },
    tooltip: { trigger: 'axis', formatter: (p) => `${p[0].axisValue}<br/>成交额 ¥ ${Number(p[0].value).toLocaleString()}` },
    series: [
      {
        type: 'bar',
        data: rows.map((r) => Number(r.amt)),
        barWidth: '46%',
        itemStyle: { borderRadius: [4, 4, 0, 0], color: '#2E6B7E' }
      }
    ]
  }
})

const styleOption = computed(() => {
  const rows = data.styles || []
  return {
    tooltip: { trigger: 'item', formatter: '{b}：{c} 件（{d}%）' },
    legend: { orient: 'vertical', right: 10, top: 'middle', itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 11 } },
    series: [
      {
        type: 'pie',
        radius: ['52%', '74%'],
        center: ['36%', '50%'],
        label: { show: false },
        itemStyle: { borderColor: '#FFFDF9', borderWidth: 2 },
        data: rows.map((r) => ({ name: r.style || '未分类', value: Number(r.c) }))
      }
    ]
  }
})

const settleOption = computed(() => {
  // 用按月归集的结算数据（settlements 是明细 top6，月份会重复）
  const rows = (data.settleMonthly || []).slice(-6)
  return {
    grid: { left: 6, right: 8, top: 16, bottom: 0, containLabel: true },
    xAxis: {
      type: 'category',
      data: rows.map((r) => monthLabel(r.m)),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#E5E0D6' } },
      axisLabel: { color: '#8A979C' }
    },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F0ECE3' } }, axisLabel: { show: false } },
    tooltip: { trigger: 'axis' },
    series: [
      {
        type: 'bar',
        data: rows.map((r) => Number(r.fee)),
        barWidth: '42%',
        itemStyle: { borderRadius: [4, 4, 0, 0], color: '#C9922E' }
      }
    ]
  }
})

async function load() {
  Object.assign(data, await api.stat.ops())
}

async function audit(row, pass) {
  if (!pass) {
    const r = await ElMessageBox.prompt('请填写驳回原因', '驳回登记', {
      inputPlaceholder: '例：人像作品缺少肖像授权'
    }).catch(() => null)
    if (!r) return
    await api.artwork.audit(row.id, { pass: false, reason: r.value })
  } else {
    await api.artwork.audit(row.id, { pass: true })
  }
  ElMessage.success(pass ? '已通过登记' : '已驳回')
  load()
}

onMounted(load)
</script>
