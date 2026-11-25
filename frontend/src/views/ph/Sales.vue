<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="订单号 / 作品 / 购买方" clearable style="width: 240px" @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="待付款" :value="0" />
        <el-option label="已付款" :value="1" />
        <el-option label="已发证" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <span class="pill line">累计 {{ total }} 笔</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="订单号" min-width="150">
        <template #default="{ row }"><span class="hash">{{ row.orderNo }}</span></template>
      </el-table-column>
      <el-table-column label="作品" min-width="200">
        <template #default="{ row }">
          <div style="display: flex; gap: 9px; align-items: center">
            <img :src="row.previewUrl" class="thumb" alt="" />
            <div>
              <div class="cell-title">{{ row.artworkTitle }}</div>
              <div class="cell-sub">{{ row.city }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="购买方" prop="buyerName" min-width="110" />
      <el-table-column label="用途" min-width="90">
        <template #default="{ row }">{{ USAGE_SHORT[row.usageType] }}</template>
      </el-table-column>
      <el-table-column label="成交额" min-width="110">
        <template #default="{ row }">{{ money(row.amount) }}</template>
      </el-table-column>
      <el-table-column label="我的分成" min-width="110">
        <template #default="{ row }">
          <b style="color: #8f6616">{{ money(Number(row.amount) * 0.8) }}</b>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="ORDER_TAG[row.status]">{{ ORDER_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" min-width="130">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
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
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { ORDER_STATUS, ORDER_TAG, USAGE_SHORT, fmtTime, money } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })

async function load() {
  loading.value = true
  try {
    const data = await api.order.sales({ ...query })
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

onMounted(load)
</script>
