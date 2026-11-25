<template>
  <div v-loading="loading">
    <div class="detail-grid">
      <div>
        <div class="detail-img">
          <img :src="artwork.previewUrl" :alt="artwork.title" />
        </div>

        <div class="card" style="margin-top: 16px">
          <div class="card-title">作品信息</div>
          <div class="grid2">
            <div class="meta-list">
              <div class="row"><span>作品编号</span><b class="hash">{{ artwork.artworkNo }}</b></div>
              <div class="row"><span>取景地</span><b>{{ artwork.city || '—' }}</b></div>
              <div class="row"><span>拍摄日期</span><b>{{ fmtDate(artwork.shotDate) }}</b></div>
              <div class="row"><span>风格</span><b>{{ artwork.style || '—' }}</b></div>
            </div>
            <div class="meta-list">
              <div class="row"><span>摄影师</span><b>{{ artwork.photographerName || '—' }}</b></div>
              <div class="row"><span>机身</span><b>{{ artwork.cameraModel || '—' }}</b></div>
              <div class="row"><span>登记时间</span><b>{{ fmtTime(artwork.createTime) }}</b></div>
              <div class="row"><span>浏览</span><b>{{ artwork.viewCount || 0 }}</b></div>
            </div>
          </div>
          <div style="margin-top: 14px; font-size: 12px; line-height: 2; color: #3a4a4f; white-space: pre-wrap">{{ artwork.description || '摄影师暂未填写作品说明。' }}</div>
        </div>

        <div class="card" style="margin-top: 16px">
          <div class="card-title">作品哈希与登记凭证</div>
          <div class="rowline">
            <span>原图 SHA-256</span>
            <b class="hash" style="max-width: 60%; overflow: hidden; text-overflow: ellipsis">{{ artwork.fileHash }}</b>
          </div>
          <div class="rowline"><span>登记状态</span><b>已登记（平台审核通过）</b></div>
          <div class="rowline"><span>凭证用途</span><b>可作为素材来源核验依据</b></div>
          <div class="muted" style="font-size: 11px; margin-top: 10px; line-height: 1.9">
            同一原图哈希仅允许登记一次，平台据此排除重复登记与冒名登记。若发现他人在其他渠道使用同一哈希的原图且未获授权，
            可由摄影师发起侵权投诉。
          </div>
        </div>
      </div>

      <div>
        <div class="card">
          <div class="card-title">{{ artwork.title }}</div>
          <div class="muted" style="font-size: 11px; margin-bottom: 12px">{{ artwork.city }} · {{ artwork.style }}</div>

          <div style="display: flex; flex-direction: column; gap: 10px">
            <div
              v-for="l in licenses"
              :key="l.id"
              class="price-card"
              :class="{ sel: selected === l.id, off: l.status === 0 }"
              @click="pick(l)"
            >
              <div style="display: flex; justify-content: space-between; align-items: baseline">
                <span class="n">{{ USAGE_LABEL[l.usageType] }}</span>
                <span class="p">{{ money0(l.price) }}</span>
              </div>
              <div class="d">
                授权期限 {{ periodText(l.usageType, l.periodMonths) }}
                <span v-if="l.status === 0"> · 已下架</span>
              </div>
              <div class="d">{{ DESC[l.usageType] }}</div>
            </div>
            <el-empty v-if="!licenses.length" description="该作品尚未设置授权价格" :image-size="60" />
          </div>

          <el-button
            type="primary"
            style="width: 100%; margin-top: 14px"
            :disabled="!selected"
            @click="openOrder"
          >
            立即授权
          </el-button>

          <div class="muted" style="font-size: 10px; line-height: 1.8; margin-top: 10px">
            下单即表示同意平台授权规则：授权范围以授权书载明内容为准，超出范围使用需另行授权。
          </div>
        </div>

        <div class="card" style="margin-top: 16px">
          <div class="card-title">授权须知</div>
          <div class="timeline" style="margin-top: 4px">
            <div class="tl-item">
              <div class="tl-dot"></div>
              <div class="tl-body">
                <div>个人授权仅限非商业用途</div>
                <div class="t">个人学习、作品集、非盈利分享</div>
              </div>
            </div>
            <div class="tl-item">
              <div class="tl-dot"></div>
              <div class="tl-body">
                <div>商用授权须写明投放渠道</div>
                <div class="t">使用场景不少于 10 个字，便于留痕核验</div>
              </div>
            </div>
            <div class="tl-item">
              <div class="tl-dot"></div>
              <div class="tl-body">
                <div>买断授权不设期限</div>
                <div class="t">同一作品同一档位仅可成交一次</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="orderVisible" title="提交授权订单" width="520px">
      <div v-if="currentLicense" style="margin-bottom: 14px">
        <div class="rowline"><span>作品</span><b>{{ artwork.title }}</b></div>
        <div class="rowline"><span>授权档位</span><b>{{ USAGE_LABEL[currentLicense.usageType] }}</b></div>
        <div class="rowline"><span>授权期限</span><b>{{ periodText(currentLicense.usageType, currentLicense.periodMonths) }}</b></div>
        <div class="rowline"><span>应付金额</span><b style="color: #8f6616">{{ money(currentLicense.price) }}</b></div>
      </div>

      <el-form label-position="top">
        <el-form-item :label="currentLicense && currentLicense.usageType === 2 ? '使用场景（必填，不少于 10 个字）' : '使用场景（必填，不少于 6 个字）'">
          <el-input
            v-model="usageDesc"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            placeholder="例如：用于品牌 2027 春季新品发布的小红书与抖音主图，投放周期 3 个月"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="orderVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">提交订单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="payVisible" title="订单已创建" width="440px">
      <div style="text-align: center; padding: 6px 0 14px">
        <div class="muted" style="font-size: 12px">订单号</div>
        <div class="serif hash" style="font-size: 20px; margin: 4px 0 10px">{{ created.orderNo }}</div>
        <div class="muted" style="font-size: 12px">应付金额</div>
        <div class="serif" style="font-size: 26px; color: #8f6616">{{ money(created.amount) }}</div>
      </div>
      <div class="muted" style="font-size: 11px; line-height: 1.9; text-align: center">
        订单创建后状态为「待付款」，完成支付后系统即时签发电子授权书。
      </div>
      <template #footer>
        <el-button @click="goOrders">稍后支付</el-button>
        <el-button type="primary" :loading="paying" @click="payNow">立即支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../../api'
import { USAGE_LABEL, fmtDate, fmtTime, money, money0, periodText } from '../../utils/format'

const DESC = {
  1: '非商业用途，可用于个人作品集、学习交流与社交平台分享',
  2: '商业用途，需写明投放渠道与载体，平台留痕核验',
  3: '独占使用，不设授权期限，摄影师不再向第三方授权'
}

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const artwork = ref({})
const licenses = ref([])
const selected = ref(null)
const currentLicense = ref(null)
const orderVisible = ref(false)
const payVisible = ref(false)
const usageDesc = ref('')
const submitting = ref(false)
const paying = ref(false)
const created = ref({})

async function load() {
  loading.value = true
  try {
    const d = await api.artwork.detail(route.params.id)
    artwork.value = d.artwork || {}
    licenses.value = d.licenses || []
    const usable = licenses.value.filter((l) => l.status !== 0)
    selected.value = usable.length ? usable[0].id : null
  } finally {
    loading.value = false
  }
}

function pick(l) {
  if (l.status === 0) {
    ElMessage.warning('该授权档位已下架')
    return
  }
  selected.value = l.id
}

function openOrder() {
  currentLicense.value = licenses.value.find((l) => l.id === selected.value) || null
  if (!currentLicense.value) {
    ElMessage.warning('请先选择授权档位')
    return
  }
  usageDesc.value = ''
  orderVisible.value = true
}

async function submit() {
  const text = (usageDesc.value || '').trim()
  const min = currentLicense.value.usageType === 2 ? 10 : 6
  if (text.length < min) {
    ElMessage.warning(`请填写具体使用场景（不少于 ${min} 个字）`)
    return
  }
  submitting.value = true
  try {
    created.value = await api.license.order({ licenseId: currentLicense.value.id, usageDesc: text })
    orderVisible.value = false
    payVisible.value = true
  } finally {
    submitting.value = false
  }
}

async function payNow() {
  paying.value = true
  try {
    await api.order.pay(created.value.orderNo)
    ElMessage.success('支付成功，授权书已签发')
    payVisible.value = false
    router.push('/cl/orders')
  } finally {
    paying.value = false
  }
}

function goOrders() {
  payVisible.value = false
  router.push('/cl/orders')
}

onMounted(load)
</script>
