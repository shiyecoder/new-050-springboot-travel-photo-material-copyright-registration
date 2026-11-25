<template>
  <div class="card">
    <div class="toolbar">
      <el-button type="primary" :icon="Warning" @click="openDialog">提交侵权投诉</el-button>
      <div class="spacer"></div>
      <span class="pill line">需提供可访问的侵权链接</span>
    </div>

    <el-table v-loading="loading" :data="rows" stripe style="width: 100%">
      <el-table-column label="投诉号" min-width="150">
        <template #default="{ row }"><span class="hash">{{ row.reportNo }}</span></template>
      </el-table-column>
      <el-table-column label="作品" min-width="190">
        <template #default="{ row }">
          <div style="display: flex; gap: 9px; align-items: center">
            <img :src="row.previewUrl" class="thumb" alt="" />
            <div>
              <div class="cell-title">{{ row.artworkTitle }}</div>
              <div class="cell-sub">{{ row.artworkNo }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="侵权链接" min-width="240" show-overflow-tooltip>
        <template #default="{ row }">
          <div style="overflow: hidden; text-overflow: ellipsis; white-space: nowrap">
            <a :href="row.url" target="_blank" style="color: var(--primary-2)">{{ row.url }}</a>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="哈希比对" width="110">
        <template #default="{ row }">
          <span class="tag" :class="row.hashMatch === 1 ? 'bad' : ''">{{ row.hashMatch === 1 ? '一致' : '不一致' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="REPORT_TAG[row.status]">{{ REPORT_STATUS[row.status] }}</span>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" min-width="130">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        layout="total, sizes, prev, pager, next"
        background
        @current-change="load"
      />
    </div>
  </div>

  <div class="grid2">
    <div class="card">
      <div class="card-title">举证链路</div>
      <div class="timeline">
        <div class="tl-item"><div class="tl-dot"></div><div class="tl-body"><div>提交投诉，附侵权链接与疑似哈希</div><div class="t">你填写后立即生效</div></div></div>
        <div class="tl-item"><div class="tl-dot"></div><div class="tl-body"><div>系统比对哈希：与登记哈希一致则标记「可作为初步举证」</div><div class="t">自动</div></div></div>
        <div class="tl-item"><div class="tl-dot"></div><div class="tl-body"><div>平台运营受理，48 小时内初核</div><div class="t">工作日</div></div></div>
        <div class="tl-item"><div class="tl-dot" style="border-color: #c9922e"></div><div class="tl-body"><div>核实成立 → 暂停该作品在售授权，出具处理结论</div><div class="t">闭环</div></div></div>
      </div>
    </div>
    <div class="card">
      <div class="card-title">受理规则<span class="sub">需求 3.4-3</span></div>
      <div class="muted" style="line-height: 2">
        · 必须提供可访问的侵权链接（http / https 开头），否则不予受理；<br />
        · 能提供对方文件哈希时，系统自动与登记哈希比对，作为初步认定依据；<br />
        · 链接失效、需要登录才能查看的页面，请截图后在证据说明中补充；<br />
        · 恶意投诉经核实不成立的，平台有权限制投诉权限。
      </div>
    </div>
  </div>

  <el-dialog v-model="visible" title="提交侵权投诉" width="600px">
    <el-form label-width="110px">
      <el-form-item label="被侵权作品">
        <el-select v-model="form.artworkId" style="width: 100%" placeholder="选择已登记的作品">
          <el-option v-for="a in myArtworks" :key="a.id" :label="`${a.title}（${a.artworkNo}）`" :value="a.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="侵权链接">
        <el-input v-model="form.url" placeholder="https://..." />
      </el-form-item>
      <el-form-item label="疑似文件哈希">
        <el-input v-model="form.suspectHash" placeholder="选填，粘贴对方文件 SHA-256 可辅助比对" />
      </el-form-item>
      <el-form-item label="证据说明">
        <el-input v-model="form.evidence" type="textarea" :rows="3" placeholder="发布时间、使用场景、是否署名等" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">提交投诉</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Warning } from '@element-plus/icons-vue'
import { api } from '../../api'
import { REPORT_STATUS, REPORT_TAG, fmtTime } from '../../utils/format'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const myArtworks = ref([])
const query = reactive({ page: 1, size: 10 })
const form = reactive({ artworkId: null, url: '', suspectHash: '', evidence: '' })

async function load() {
  loading.value = true
  try {
    const data = await api.infringe.my({ ...query })
    rows.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function openDialog() {
  if (!myArtworks.value.length) {
    const d = await api.artwork.my({ page: 1, size: 100, status: 1 })
    myArtworks.value = d.records || []
  }
  form.artworkId = myArtworks.value[0] ? myArtworks.value[0].id : null
  form.url = ''
  form.suspectHash = ''
  form.evidence = ''
  visible.value = true
}

async function submit() {
  if (!form.artworkId) {
    ElMessage.warning('请选择被侵权作品')
    return
  }
  if (!/^https?:\/\/.+/.test(form.url)) {
    ElMessage.warning('请填写以 http:// 或 https:// 开头的可访问链接')
    return
  }
  saving.value = true
  try {
    const res = await api.infringe.submit({ ...form })
    ElMessage.success(
      res.hashMatch === 1 ? '投诉已提交，哈希与登记一致，可作为初步举证' : '投诉已提交，等待平台核实'
    )
    visible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
