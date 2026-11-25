<template>
  <div class="grid-13">
    <div class="card">
      <div class="card-title">
        有效授权书
        <span class="pill line">{{ total }} 份</span>
      </div>

      <div v-loading="loading" style="min-height: 240px">
        <div
          v-for="c in rows"
          :key="c.orderNo"
          class="rowline"
          style="cursor: pointer; align-items: flex-start"
          :style="current && current.orderNo === c.orderNo ? 'background:#fdf8ec; border-radius:8px; padding:9px 8px' : ''"
          @click="select(c)"
        >
          <div style="display: flex; gap: 10px; align-items: center">
            <img :src="c.previewUrl" class="thumb" alt="" />
            <div>
              <div class="cell-title">{{ c.artworkTitle }}</div>
              <div class="cell-sub">
                <span class="hash">{{ c.orderNo }}</span> · {{ USAGE_LABEL[c.usageType] }}
              </div>
              <div class="cell-sub">
                有效期 {{ fmtDate(c.startDate) }} 至 {{ c.usageType === 3 ? '不限期' : fmtDate(c.expireDate) }}
              </div>
            </div>
          </div>
          <el-button type="primary" link @click.stop="download(c)">下载</el-button>
        </div>

        <el-empty v-if="!loading && !rows.length" description="暂无有效授权书，完成支付后自动签发" :image-size="70" />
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
      <div class="card" v-if="current">
        <div class="card-title">授权书预览</div>
        <div class="cert">
          <h2>作品授权书</h2>
          <div class="no">授权书编号 {{ current.orderNo }}</div>
          <div class="rows">
            <div class="r"><span>被授权方</span><span>{{ current.buyerName }}</span></div>
            <div class="r"><span>授权作品</span><span>{{ current.artworkTitle }}（{{ current.artworkNo }}）</span></div>
            <div class="r"><span>作品来源</span><span>旅拍素材版权登记与授权系统 · 平台已登记</span></div>
            <div class="r"><span>授权档位</span><span>{{ USAGE_LABEL[current.usageType] }}</span></div>
            <div class="r"><span>授权期限</span><span>{{ fmtDate(current.startDate) }} 至 {{ current.usageType === 3 ? '不限期' : fmtDate(current.expireDate) }}</span></div>
            <div class="r"><span>使用场景</span><span>{{ current.usageDesc }}</span></div>
            <div class="r"><span>授权费用</span><span>{{ money(current.amount) }}（已支付）</span></div>
            <div class="r"><span>签发时间</span><span>{{ fmtTime(current.payTime) }}</span></div>
          </div>
          <div style="font-size: 11px; line-height: 1.9; color: #6b5a34; margin-top: 16px">
            本授权书仅证明被授权方在载明的范围内取得该作品的使用权，不含著作权转让。超出授权范围使用、
            转授权第三方或用于未载明的投放渠道，均视为侵权，平台可暂停相关授权。
          </div>
          <div class="seal">
            <b>旅拍素材版权登记与授权系统</b>
            <div style="font-size: 10px">{{ fmtDate(current.payTime) }}</div>
          </div>
        </div>

        <div style="display: flex; gap: 10px; margin-top: 14px">
          <el-button type="primary" @click="download(current)">下载授权书</el-button>
          <el-button @click="router.push('/cl/gallery')">继续检索作品</el-button>
        </div>
      </div>
      <div class="card" v-else>
        <el-empty description="选择左侧授权书查看详情" :image-size="70" />
      </div>

      <div class="card" style="margin-top: 16px">
        <div class="card-title">授权书说明</div>
        <div class="muted" style="font-size: 11px; line-height: 2">
          1. 授权书在订单支付成功后即时签发，编号与订单号一致，可随时下载打印。<br />
          2. 买断授权的授权期限为「不限期」，个人与商用授权按档位载明期限。<br />
          3. 授权书为 HTML 文件，浏览器打开后可直接打印或另存为 PDF 归档。<br />
          4. 授权书内容以系统记录为准，如有异议请通过公告中的联系方式与平台核对。
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../../api'
import { USAGE_LABEL, fmtDate, fmtTime, money } from '../../utils/format'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const current = ref(null)
const query = reactive({ page: 1, size: 10 })

async function load() {
  loading.value = true
  try {
    const d = await api.order.my({ page: query.page, size: query.size, status: 2 })
    rows.value = d.records || []
    total.value = d.total || 0
    if (rows.value.length) {
      const keep = current.value && rows.value.find((r) => r.orderNo === current.value.orderNo)
      current.value = keep || rows.value[0]
    } else {
      current.value = null
    }
  } finally {
    loading.value = false
  }
}

function select(c) {
  current.value = c
}

async function download(c) {
  const html = await api.license.certHtml(c.orderNo)
  const url = URL.createObjectURL(new Blob([html], { type: 'text/html;charset=utf-8' }))
  window.open(url, '_blank')
  setTimeout(() => URL.revokeObjectURL(url), 60000)
}

onMounted(load)
</script>
