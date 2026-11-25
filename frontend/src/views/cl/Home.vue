<template>
  <div>
    <div class="hero">
      <img :src="banner" alt="旅拍素材" />
      <div class="mask"></div>
      <div class="txt">
        <span class="pill" style="background: rgba(201,146,46,.92); color: #241d0d; border: none">正版授权 · 全程留痕</span>
        <h1>每一张旅拍，都有出处</h1>
        <p>
          平台收录摄影师原创旅拍作品，登记即生成作品哈希与登记编号。商用客户按个人、商用、买断三档授权下单，
          付款后即时签发带订单编号的电子授权书，可直接打印归档。
        </p>
        <div style="display: flex; gap: 10px; margin-top: 16px">
          <el-button type="primary" @click="router.push('/cl/gallery')">开始检索作品</el-button>
          <el-button plain @click="router.push('/cl/orders')">我的授权</el-button>
        </div>
      </div>
    </div>

    <div class="kpi-row" style="margin-top: 16px">
      <div class="kpi">
        <div class="lbl">累计授权订单</div>
        <div class="num">{{ home.orderCount || 0 }}</div>
        <div class="foot">含待付款与已发证</div>
      </div>
      <div class="kpi">
        <div class="lbl">累计支付金额</div>
        <div class="num g">{{ money0(home.totalAmount || 0) }}</div>
        <div class="foot">已付款与已发证订单合计</div>
      </div>
      <div class="kpi">
        <div class="lbl">待付款订单</div>
        <div class="num o">{{ home.unpaid || 0 }}</div>
        <div class="foot">下单后 24 小时内完成支付</div>
      </div>
      <div class="kpi">
        <div class="lbl">有效授权书</div>
        <div class="num">{{ home.validCerts || 0 }}</div>
        <div class="foot">可在「授权书」中下载打印</div>
      </div>
    </div>

    <div class="card" style="margin-top: 16px">
      <div class="card-title">
        最新登记作品
        <span class="pill line">每日更新</span>
      </div>
      <div class="masonry">
        <div v-for="a in artworks" :key="a.id" class="shot" @click="router.push('/cl/artworks/' + a.id)">
          <div class="ph">
            <img :src="a.previewUrl" :alt="a.title" />
            <span class="lic">{{ a.style }}</span>
            <span class="price">{{ a.minPrice ? money0(a.minPrice) + ' 起' : '待定价' }}</span>
          </div>
          <div class="meta">
            <div class="t">{{ a.title }}</div>
            <div class="s">
              <span>{{ a.city }}</span>
              <span>{{ a.licenseCount || 0 }} 档授权</span>
            </div>
          </div>
        </div>
        <el-empty v-if="!artworks.length" description="暂无已登记作品" :image-size="70" style="grid-column: 1 / -1" />
      </div>
    </div>

    <div class="grid3" style="margin-top: 16px">
      <div class="card">
        <div class="card-title">授权档位</div>
        <div class="rowline"><span>个人授权</span><b>按档位约定 · 非商业用途</b></div>
        <div class="rowline"><span>商用授权</span><b>需写明投放渠道与载体</b></div>
        <div class="rowline"><span>买断授权</span><b>不限期 · 独占使用</b></div>
        <div class="muted" style="font-size: 11px; margin-top: 10px; line-height: 1.9">
          每档价格由摄影师设定，平台审核后生效。授权范围以授权书载明内容为准。
        </div>
      </div>
      <div class="card">
        <div class="card-title">下单到取证</div>
        <div class="timeline" style="margin-top: 6px">
          <div class="tl-item">
            <div class="tl-dot"></div>
            <div class="tl-body">
              <div>选择作品与授权档位</div>
              <div class="t">按用途挑选，价格公开</div>
            </div>
          </div>
          <div class="tl-item">
            <div class="tl-dot"></div>
            <div class="tl-body">
              <div>填写使用场景并提交订单</div>
              <div class="t">商用授权不少于 10 个字</div>
            </div>
          </div>
          <div class="tl-item">
            <div class="tl-dot"></div>
            <div class="tl-body">
              <div>支付并生成授权书</div>
              <div class="t">授权书编号与订单号一一对应</div>
            </div>
          </div>
        </div>
      </div>
      <div class="card">
        <div class="card-title">权益与责任</div>
        <div class="muted" style="font-size: 12px; line-height: 2.05">
          1. 平台对登记的每件作品留存原图哈希，登记后同一原图不可重复登记，可据此判断素材来源。<br />
          2. 授权书载明作品编号、授权档位、使用场景与有效期，可作为商用合规凭证。<br />
          3. 超出授权范围使用、转授权或二次分发，摄影师可发起侵权投诉，平台核实后暂停相关授权。
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../../api'
import { money0 } from '../../utils/format'

const router = useRouter()
// 上传目录由后端静态映射，模板里直接写死路径会被 Vite 当模块解析，这里放到变量里
const banner = '/uploads/seed/banner/01.jpg'
const home = ref({})
const artworks = ref([])

onMounted(async () => {
  try {
    const d = await api.stat.client()
    home.value = d || {}
    artworks.value = d?.artworks || []
  } catch (e) {
    /* 拦截器统一提示 */
  }
})
</script>
