<template>
  <div class="grid-13">
    <div class="card">
      <div class="card-title">上传作品并登记<span class="sub">原图 + 拍摄信息</span></div>
      <div class="steps" style="margin-bottom: 16px">
        <span :class="{ on: true }"><i>1</i> 上传原图</span><span class="sp"></span>
        <span :class="{ on: !!previewUrl }"><i>2</i> 填写拍摄信息</span><span class="sp"></span>
        <span :class="{ on: !!hash }"><i>3</i> 哈希存证</span><span class="sp"></span>
        <span :class="{ on: submitted }"><i>4</i> 提交审核</span>
      </div>

      <el-upload
        drag
        :show-file-list="false"
        :http-request="handleFile"
        accept="image/jpeg,image/png,image/webp"
        style="margin-bottom: 16px"
      >
        <div v-if="!previewUrl" style="padding: 26px 0; text-align: center">
          <el-icon style="font-size: 26px; color: var(--primary-2)"><UploadFilled /></el-icon>
          <div style="margin-top: 8px; font-size: 13px; color: var(--primary)">点击或拖拽上传原图</div>
          <div class="hint">支持 JPG / PNG / WebP，单张 ≤ 20MB，建议长边 ≥ 3000px</div>
        </div>
        <div v-else style="display: flex; gap: 14px; align-items: center; padding: 8px">
          <img :src="previewUrl" style="width: 132px; height: 100px; object-fit: cover; border-radius: 8px" alt="" />
          <div style="text-align: left">
            <div style="font-size: 13px">{{ fileName }}</div>
            <div class="hint">{{ (fileSize / 1024 / 1024).toFixed(2) }} MB · 点击可重新选择</div>
            <div class="hint" style="color: var(--ok)">已上传，哈希已计算</div>
          </div>
        </div>
      </el-upload>

      <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 14px 22px">
        <div>
          <div class="muted" style="margin-bottom: 4px">作品名称</div>
          <el-input v-model="form.title" placeholder="例：洱海晨雾" />
        </div>
        <div>
          <div class="muted" style="margin-bottom: 4px">拍摄地</div>
          <el-input v-model="form.city" placeholder="例：云南 · 大理" />
        </div>
        <div>
          <div class="muted" style="margin-bottom: 4px">拍摄日期</div>
          <el-date-picker v-model="form.shotDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </div>
        <div>
          <div class="muted" style="margin-bottom: 4px">风格题材</div>
          <el-select v-model="form.style" style="width: 100%">
            <el-option v-for="s in ['风光', '人文', '街拍', '建筑']" :key="s" :label="s" :value="s" />
          </el-select>
        </div>
        <div>
          <div class="muted" style="margin-bottom: 4px">机身 / 镜头</div>
          <el-input v-model="form.cameraModel" placeholder="例：Sony A7R V · 24-70mm F2.8" />
        </div>
        <div>
          <div class="muted" style="margin-bottom: 4px">是否含可识别人像</div>
          <el-select v-model="hasPortrait" style="width: 100%">
            <el-option label="否" :value="false" />
            <el-option label="是（需上传肖像授权）" :value="true" />
          </el-select>
        </div>
        <div style="grid-column: 1 / -1">
          <div class="muted" style="margin-bottom: 4px">作品说明</div>
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="例：清晨六点的洱海，雾未散，渔船刚出港。" />
        </div>
      </div>

      <div style="margin-top: 18px; display: flex; gap: 10px; align-items: center">
        <el-button type="primary" :loading="saving" :disabled="!hash" @click="submit">计算哈希并提交审核</el-button>
        <el-button @click="reset">清空</el-button>
        <div class="spacer"></div>
        <span class="hint">提交时后端会再次校验哈希唯一性</span>
      </div>
    </div>

    <div>
      <div class="card">
        <div class="card-title">存证说明</div>
        <div class="muted" style="line-height: 2">
          · 哈希基于原图二进制计算（SHA-256），浏览器本地完成，不上传明文；<br />
          · 同一原图哈希不可重复登记（需求 3.4-1），防止他人抢注；<br />
          · 登记通过后生成登记证书（含登记号与时间戳）；<br />
          · 原图不对外公开，前台只展示预览图。
        </div>
      </div>
      <div class="card" style="margin-top: 16px">
        <div class="card-title">当前计算</div>
        <div class="rowline"><span>文件大小</span><b>{{ fileSize ? (fileSize / 1024 / 1024).toFixed(2) + ' MB' : '—' }}</b></div>
        <div class="rowline"><span>SHA-256</span></div>
        <div class="hash" style="margin: 6px 0 10px">{{ hash || '选择原图后自动计算' }}</div>
        <div class="rowline">
          <span>查重</span>
          <b :style="{ color: hash ? 'var(--ok)' : 'var(--ink-3)' }">{{ hash ? '提交时校验' : '待计算' }}</b>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { api } from '../../api'

const router = useRouter()
const previewUrl = ref('')
const fileName = ref('')
const fileSize = ref(0)
const hash = ref('')
const saving = ref(false)
const submitted = ref(false)
const hasPortrait = ref(false)
const form = reactive({
  title: '',
  city: '',
  shotDate: '',
  style: '人文',
  cameraModel: '',
  description: ''
})

/** 浏览器本地计算 SHA-256（crypto.subtle），作为原图哈希 */
async function sha256(file) {
  const buf = await file.arrayBuffer()
  const digest = await crypto.subtle.digest('SHA-256', buf)
  return Array.from(new Uint8Array(digest))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('')
}

async function handleFile({ file }) {
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.warning('单张图片不能超过 20MB')
    return
  }
  fileName.value = file.name
  fileSize.value = file.size
  hash.value = ''
  const res = await api.upload(file, 'artwork')
  previewUrl.value = res.url
  hash.value = await sha256(file)
  if (!form.title) {
    form.title = file.name.replace(/\.[^.]+$/, '')
  }
  ElMessage.success('原图已上传，哈希已计算')
}

async function submit() {
  if (!form.title || !form.city) {
    ElMessage.warning('请填写作品名称与拍摄地')
    return
  }
  if (!hash.value || !previewUrl.value) {
    ElMessage.warning('请先上传原图')
    return
  }
  saving.value = true
  try {
    await api.artwork.create({
      ...form,
      previewUrl: previewUrl.value,
      originalUrl: previewUrl.value,
      fileHash: hash.value
    })
    submitted.value = true
    ElMessage.success('已提交，等待平台审核')
    router.push('/ph/artworks')
  } finally {
    saving.value = false
  }
}

function reset() {
  previewUrl.value = ''
  fileName.value = ''
  fileSize.value = 0
  hash.value = ''
  Object.assign(form, { title: '', city: '', shotDate: '', style: '人文', cameraModel: '', description: '' })
}
</script>
