<template>
  <div class="card" style="background: linear-gradient(120deg, #fffdf8, #f6efe0); border-color: #ece2cb">
    <div style="display: flex; align-items: center; gap: 20px">
      <div style="flex: 1">
        <div class="serif" style="font-size: 22px; letter-spacing: 1px">{{ greeting }}，{{ state.user?.realName }}</div>
        <div class="muted" style="margin-top: 6px">
          你共有 {{ data.pending || 0 }} 件作品待审核，{{ data.noPrice || 0 }} 件已登记作品尚未设置授权价格，本月已成交
          {{ data.monthOrders || 0 }} 笔授权。
        </div>
        <div style="margin-top: 14px; display: flex; gap: 10px">
          <el-button type="primary" :icon="Upload" @click="router.push('/ph/upload')">上传新作品</el-button>
          <el-button :icon="PriceTag" @click="router.push('/ph/licenses')">去定价</el-button>
        </div>
      </div>
      <div style="text-align: right">
        <div class="muted">本月预估收益</div>
        <div class="serif" style="font-size: 30px; color: #8f6616">{{ money(data.monthIncome) }}</div>
        <div class="muted">摄影师分成 80% · {{ data.latestSettlement ? data.latestSettlement.month + ' 待确认' : '暂无待结算' }}</div>
      </div>
    </div>
  </div>

  <div class="kpi-row">
    <div class="kpi">
      <div class="lbl">已登记作品</div>
      <div class="num">{{ data.registered || 0 }}</div>
      <div class="foot">共提交 {{ data.artworkTotal || 0 }} 件 · 待审 {{ data.pending || 0 }}</div>
    </div>
    <div class="kpi">
      <div class="lbl">本月授权</div>
      <div class="num g">{{ data.monthOrders || 0 }}</div>
      <div class="foot">{{ data.month }}</div>
    </div>
    <div class="kpi">
      <div class="lbl">累计收益</div>
      <div class="num g">{{ money0(data.totalIncome) }}</div>
      <div class="foot">按成交额 80% 计</div>
    </div>
    <div class="kpi">
      <div class="lbl">我的投诉</div>
      <div class="num o">{{ data.complaints || 0 }}</div>
      <div class="foot">核实成立将暂停对应授权</div>
    </div>
  </div>

  <div class="grid2">
    <div class="card">
      <div class="card-title">近 6 个月授权收入<span class="sub">元</span></div>
      <ChartBox :option="chartOption" height="200px" />
    </div>
    <div class="card">
      <div class="card-title">待办<span class="sub">需要你处理</span></div>
      <div class="rowline"><span>作品审核中</span><span class="tag wait">{{ data.pending || 0 }} 件</span></div>
      <div class="rowline"><span>已登记但未定价</span><span class="tag wait">{{ data.noPrice || 0 }} 件</span></div>
      <div class="rowline">
        <span>最近账期结算单</span>
        <span class="tag" :class="data.latestSettlement && data.latestSettlement.status === 1 ? 'ok' : 'wait'">
          {{ data.latestSettlement ? (data.latestSettlement.status === 1 ? '已打款' : '待确认') : '暂无' }}
        </span>
      </div>
      <div class="rowline"><span>侵权投诉跟进</span><span class="tag info">{{ data.complaints || 0 }} 件</span></div>
      <div class="muted" style="margin-top: 10px">审核通过后即可设置个人 / 商用 / 买断三档授权价格。</div>
    </div>
  </div>

  <div class="card">
    <div class="card-title">最近作品<span class="sub">点击查看详情</span></div>
    <div class="masonry" style="grid-template-columns: repeat(5, 1fr)">
      <div v-for="w in data.recent || []" :key="w.id" class="shot" @click="router.push('/ph/artworks')">
        <div class="ph"><img :src="w.previewUrl" :alt="w.title" /></div>
        <div class="meta">
          <div class="t">{{ w.title }}</div>
          <div class="s"><span>{{ w.city }}</span><span>{{ ARTWORK_STATUS[w.status] }}</span></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { PriceTag, Upload } from '@element-plus/icons-vue'
import ChartBox from '../../components/ChartBox.vue'
import { api } from '../../api'
import { state } from '../../store/user'
import { ARTWORK_STATUS, money, money0, monthLabel } from '../../utils/format'

const router = useRouter()
const data = reactive({})

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const chartOption = computed(() => {
  const rows = data.monthly || []
  return {
    grid: { left: 6, right: 10, top: 24, bottom: 2, containLabel: true },
    xAxis: {
      type: 'category',
      data: rows.map((r) => monthLabel(r.m)),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#E5E0D6' } },
      axisLabel: { color: '#8A979C' }
    },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#F0ECE3' } }, axisLabel: { color: '#8A979C' } },
    tooltip: { trigger: 'axis' },
    series: [
      {
        type: 'bar',
        data: rows.map((r) => Number(r.amt) * 0.8),
        barWidth: '44%',
        itemStyle: { borderRadius: [4, 4, 0, 0], color: '#C9922E' }
      }
    ]
  }
})

onMounted(async () => {
  Object.assign(data, await api.stat.photographer())
})
</script>
