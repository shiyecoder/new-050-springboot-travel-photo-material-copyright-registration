<template>
  <div class="grid-13">
    <div class="card">
      <div class="card-title">
        平台公告
        <span class="pill line">共 {{ total }} 条</span>
      </div>

      <div v-loading="loading" style="min-height: 220px">
        <div
          v-for="n in rows"
          :key="n.id"
          class="notice-item"
          :style="current && current.id === n.id ? 'border-left-color:#c9922e' : ''"
          @click="current = n"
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

    <div>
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
      </div>

      <div class="card" style="margin-top: 16px">
        <div class="card-title">常见问题</div>
        <div class="muted" style="font-size: 12px; line-height: 2">
          <b>授权书能否作为商用凭证？</b><br />
          可以。授权书载明作品编号、授权档位、使用场景与有效期，与订单一一对应，可作为投放合规材料留存。<br /><br />
          <b>授权到期后还能继续使用吗？</b><br />
          不能。到期后如需继续使用，请重新下单授权；买断授权不设期限。<br /><br />
          <b>发现素材被他人冒用怎么办？</b><br />
          请通过公告中的联系方式提交线索，平台将核对作品哈希并处理相关授权。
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
    const d = await api.notice.list({ page: query.page, size: query.size, role: 'CLIENT' })
    rows.value = d.records || []
    total.value = d.total || 0
    if (!current.value && rows.value.length) current.value = rows.value[0]
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
