<template>
  <div class="card">
    <div class="toolbar">
      <el-input v-model="keyword" placeholder="作品名 / 城市" clearable style="width: 220px" @keyup.enter="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <span class="pill line">买断授权不设期限</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="作品" min-width="230">
        <template #default="{ row }">
          <div style="display: flex; gap: 10px; align-items: center">
            <img :src="row.artwork.previewUrl" class="thumb lg" alt="" />
            <div>
              <div class="cell-title">{{ row.artwork.title }}</div>
              <div class="cell-sub">{{ row.artwork.city }} · {{ row.artwork.style }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column v-for="u in [1, 2, 3]" :key="u" :label="USAGE_LABEL[u]" min-width="130">
        <template #default="{ row }">
          <template v-if="licOf(row, u)">
            <div>{{ money0(licOf(row, u).price) }}</div>
            <div class="cell-sub">
              {{ periodText(u, licOf(row, u).periodMonths) }}
              <span v-if="licOf(row, u).status === 0" style="color: var(--bad)">· 已下架</span>
            </div>
          </template>
          <span v-else class="muted">未设置</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">调整价格</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="card">
    <div class="card-title">授权类型说明<span class="sub">需求 3.2 / 3.4-2</span></div>
    <div class="grid3">
      <div class="price-card"><div class="n">个人授权</div><div class="p">学习与非商业分享</div><div class="d">期限 12 个月，不得用于任何商业场景。</div></div>
      <div class="price-card sel"><div class="n">商用授权</div><div class="p">商用必须写场景</div><div class="d">买家下单时必须填写投放渠道与载体，期限 12 / 24 个月。</div></div>
      <div class="price-card"><div class="n">买断授权</div><div class="p">不限期 · 可转授</div><div class="d">摄影师保留署名权，平台不再按期限限制。</div></div>
    </div>
  </div>

  <el-dialog v-model="visible" title="调整授权价格" width="560px">
    <div v-if="current" style="display: flex; gap: 14px; margin-bottom: 16px">
      <img :src="current.artwork.previewUrl" style="width: 120px; height: 90px; object-fit: cover; border-radius: 8px" alt="" />
      <div>
        <div class="serif" style="font-size: 17px">{{ current.artwork.title }}</div>
        <div class="muted">{{ current.artwork.artworkNo }} · {{ current.artwork.city }}</div>
      </div>
    </div>
    <el-form label-width="96px">
      <el-form-item v-for="u in [1, 2, 3]" :key="u" :label="USAGE_LABEL[u]">
        <div style="display: flex; gap: 10px; width: 100%; align-items: center">
          <el-input-number v-model="edit[u].price" :min="1" :step="100" :precision="2" style="width: 170px" />
          <el-select v-if="u !== 3" v-model="edit[u].periodMonths" style="width: 120px">
            <el-option label="12 个月" :value="12" />
            <el-option label="24 个月" :value="24" />
            <el-option label="36 个月" :value="36" />
          </el-select>
          <span v-else class="muted">不限期</span>
          <el-switch v-model="edit[u].onSale" active-text="在售" />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { USAGE_LABEL, money0, periodText } from '../../utils/format'

const rows = ref([])
const loading = ref(false)
const keyword = ref('')
const visible = ref(false)
const saving = ref(false)
const current = ref(null)
const edit = reactive({
  1: { id: null, price: 380, periodMonths: 12, onSale: true },
  2: { id: null, price: 1280, periodMonths: 12, onSale: true },
  3: { id: null, price: 4800, periodMonths: null, onSale: true }
})

const licOf = (row, u) => (row.licenses || []).find((l) => l.usageType === u)

async function load() {
  loading.value = true
  try {
    let list = await api.artwork.myLicenses()
    if (keyword.value) {
      const k = keyword.value.trim()
      list = list.filter((r) => r.artwork.title.includes(k) || r.artwork.city.includes(k))
    }
    rows.value = list
  } finally {
    loading.value = false
  }
}

function open(row) {
  current.value = row
  ;[1, 2, 3].forEach((u) => {
    const l = licOf(row, u)
    edit[u].id = l ? l.id : null
    edit[u].price = l ? Number(l.price) : u === 1 ? 380 : u === 2 ? 1280 : 4800
    edit[u].periodMonths = l ? l.periodMonths : u === 3 ? null : 12
    edit[u].onSale = l ? l.status === 1 : true
  })
  visible.value = true
}

async function save() {
  saving.value = true
  try {
    for (const u of [1, 2, 3]) {
      const e = edit[u]
      if (!e.price || e.price <= 0) continue
      const id = await api.license.set({
        artworkId: current.value.artwork.id,
        usageType: u,
        price: e.price,
        periodMonths: u === 3 ? null : e.periodMonths
      })
      await api.license.status(id, { status: e.onSale ? 1 : 0 })
    }
    ElMessage.success('授权价格已更新')
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
