<template>
  <div>
    <div class="card">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="作品标题 / 编号 / 摄影师" clearable style="width: 260px" @keyup.enter="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="query.city" placeholder="全部取景地" clearable style="width: 170px" @change="search">
          <el-option v-for="c in cities" :key="c.value" :label="c.label" :value="c.value" />
        </el-select>
        <el-select v-model="query.style" placeholder="全部风格" clearable style="width: 130px" @change="search">
          <el-option v-for="s in styles" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-model="query.usageType" placeholder="全部授权档位" clearable style="width: 150px" @change="search">
          <el-option label="个人授权" :value="1" />
          <el-option label="商用授权" :value="2" />
          <el-option label="买断授权" :value="3" />
        </el-select>
        <el-button type="primary" @click="search">检索</el-button>
        <el-button text @click="reset">重置</el-button>
        <div class="spacer"></div>
        <span class="pill line">共 {{ total }} 件已登记作品</span>
      </div>
    </div>

    <div class="card" style="margin-top: 16px" v-loading="loading">
      <div class="masonry">
        <div v-for="a in rows" :key="a.id" class="shot" @click="router.push('/cl/artworks/' + a.id)">
          <div class="ph">
            <img :src="a.previewUrl" :alt="a.title" loading="lazy" />
            <span class="lic">{{ a.style }}</span>
            <span class="price">{{ a.minPrice ? money0(a.minPrice) + ' 起' : '待定价' }}</span>
          </div>
          <div class="meta">
            <div class="t">{{ a.title }}</div>
            <div class="s">
              <span>{{ a.city }}</span>
              <span>{{ a.licenseCount || 0 }} 档授权</span>
            </div>
            <div class="s" style="margin-top: 4px">
              <span style="color: var(--ink-3)">{{ a.photographerName || '—' }}</span>
              <span style="color: var(--ink-3)">{{ a.viewCount || 0 }} 次浏览</span>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && !rows.length" description="没有匹配的作品，换个关键词试试" :image-size="80" />

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          layout="total, sizes, prev, pager, next"
          :page-sizes="[8, 16, 32]"
          background
          @current-change="load"
          @size-change="search"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { api } from '../../api'
import { money0 } from '../../utils/format'

const router = useRouter()
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const cities = ref([])
const styles = ref([])
const query = reactive({ page: 1, size: 16, keyword: '', city: '', style: '', usageType: null })

async function load() {
  loading.value = true
  try {
    const d = await api.artwork.search({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      city: query.city || undefined,
      style: query.style || undefined,
      usageType: query.usageType || undefined
    })
    rows.value = d.records || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  query.keyword = ''
  query.city = ''
  query.style = ''
  query.usageType = null
  search()
}

onMounted(async () => {
  load()
  try {
    const [c, s] = await Promise.all([api.dict('city'), api.dict('style')])
    cities.value = c || []
    styles.value = s || []
  } catch (e) {
    /* 字典失败不影响主流程 */
  }
})
</script>
