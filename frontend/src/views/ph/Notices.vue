<template>
  <div class="grid-13">
    <div class="card">
      <div class="card-title">
        公告列表
        <span class="pill line">共 {{ total }} 条</span>
      </div>

      <div v-loading="loading" style="min-height: 220px">
        <div
          v-for="n in rows"
          :key="n.id"
          class="notice-item"
          :style="current && current.id === n.id ? 'border-left-color:#c9922e' : ''"
          @click="open(n)"
        >
          <div class="h">{{ n.title }}</div>
          <div class="b">{{ excerpt(n.content) }}</div>
          <div class="t">{{ fmtTime(n.publishAt) }}</div>
        </div>
        <el-empty v-if="!loading && !rows.length" description="暂无公告" :image-size="70" />
      </div>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.size"
          :total="total"
          layout="prev, pager, next"
          background
          small
          @current-change="load"
        />
      </div>
    </div>

    <div class="card">
      <template v-if="current">
        <div class="card-title">{{ current.title }}</div>
        <div class="muted" style="font-size: 11px; margin-bottom: 14px">
          发布 {{ fmtTime(current.publishAt) }}
          <span v-if="current.targetRole"> · 面向 {{ ROLE_LABEL[current.targetRole] }}</span>
          <span v-else> · 面向全部角色</span>
        </div>
        <div class="serif" style="font-size: 13px; line-height: 2.1; color: #3a4a4f; white-space: pre-wrap">{{ current.content }}</div>
      </template>
      <el-empty v-else description="选择左侧公告查看全文" :image-size="70" />

      <div style="margin-top: 18px; padding-top: 14px; border-top: 1px dashed #eee8dc">
        <div class="muted" style="font-size: 11px; line-height: 1.9">
          公告用于传达平台规则调整、结算周期变更与侵权处理结果。摄影师需关注「登记规范」与「分成结算」两类公告，
          以免因材料不全影响登记审核。
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { api } from '../../api'
import { fmtTime } from '../../utils/format'

const ROLE_LABEL = { OPERATOR: '平台运营', PHOTOGRAPHER: '摄影师', CLIENT: '商用客户' }

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const current = ref(null)
const query = reactive({ page: 1, size: 8 })

const excerpt = (s) => (s ? (s.length > 46 ? s.slice(0, 46) + '…' : s) : '')

async function load() {
  loading.value = true
  try {
    const d = await api.notice.list({ page: query.page, size: query.size, role: 'PHOTOGRAPHER' })
    rows.value = d.records || []
    total.value = d.total || 0
    if (!current.value && rows.value.length) open(rows.value[0])
  } finally {
    loading.value = false
  }
}

function open(n) {
  current.value = n
}

onMounted(load)
</script>
