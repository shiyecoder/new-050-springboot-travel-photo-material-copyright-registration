<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="订单号 / 作品 / 购买方" clearable style="width: 230px" @keyup.enter="search" />
      <el-select v-model="query.usageType" placeholder="全部用途" clearable style="width: 150px" @change="search">
        <el-option label="个人授权" :value="1" />
        <el-option label="商用授权" :value="2" />
        <el-option label="买断授权" :value="3" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 150px" @change="search">
        <el-option label="待付款" :value="0" />
        <el-option label="已付款" :value="1" />
        <el-option label="已发证" :value="2" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="search">查询</el-button>
      <div class="spacer"></div>
      <span class="pill line">共 {{ total }} 笔</span>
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
              <div class="cell-sub">{{ row.photographerName }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="购买方" prop="buyerName" min-width="110" />
      <el-table-column label="用途" min-width="90">
        <template #default="{ row }">{{ USAGE_SHORT[row.usageType] }}</template>
      </el-table-column>
      <el-table-column label="金额" min-width="110">
        <template #default="{ row }">{{ money(row.amount) }}</template>
      </el-table-column>
      <el-table-column label="使用场景" min-width="200" show-overflow-tooltip prop="usageDesc" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="ORDER_TAG[row.status]">{{ ORDER_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" min-width="130">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="130" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openCert(row)">授权书</el-button>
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
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { ORDER_STATUS, ORDER_TAG, USAGE_SHORT, fmtTime, money } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 10, keyword: '', usageType: null, status: null })

async function load() {
  loading.value = true
  try {
    const data = await api.order.list({ ...query })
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

function openCert(row) {
  window.open(api.license.certUrl(row.orderNo), '_blank')
}

onMounted(load)
</script>
