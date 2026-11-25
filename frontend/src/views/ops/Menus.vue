<template>
  <div class="card">
    <div class="toolbar">
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增菜单</el-button>
      <div class="spacer"></div>
      <span class="pill line">菜单按角色动态下发</span>
    </div>

    <el-table :data="rows" row-key="id" default-expand-all style="width: 100%">
      <el-table-column label="菜单名称" min-width="200">
        <template #default="{ row }">
          <span :style="{ paddingLeft: (row.parentId === 0 ? 0 : 18) + 'px' }">
            <b v-if="row.parentId === 0">{{ row.name }}</b>
            <span v-else>{{ row.name }}</span>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="路由" min-width="160">
        <template #default="{ row }"><span class="hash">{{ row.path || '—' }}</span></template>
      </el-table-column>
      <el-table-column label="图标" prop="icon" min-width="100" />
      <el-table-column label="排序" prop="sort" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <span class="tag" :class="row.visible === 1 ? 'ok' : ''">{{ row.visible === 1 ? '显示' : '隐藏' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" align="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <el-dialog v-model="visible" :title="form.id ? '编辑菜单' : '新增菜单'" width="520px">
    <el-form :model="form" label-width="88px">
      <el-form-item label="菜单名称">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="父级菜单">
        <el-select v-model="form.parentId" style="width: 100%">
          <el-option label="顶级菜单" :value="0" />
          <!-- 需求 12：父级选择器里不出现「菜单管理」 -->
          <el-option
            v-for="m in parentOptions"
            :key="m.id"
            :label="m.name"
            :value="m.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="前端路由">
        <el-input v-model="form.path" placeholder="例：/ops/audits" />
      </el-form-item>
      <el-form-item label="图标">
        <el-select v-model="form.icon" style="width: 100%">
          <el-option v-for="i in icons" :key="i" :label="i" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sort" :min="0" :max="999" />
      </el-form-item>
      <el-form-item label="是否显示">
        <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { api } from '../../api'

const rows = ref([])
const visible = ref(false)
const form = reactive({ id: null, name: '', parentId: 0, path: '', icon: 'dashboard', sort: 10, visible: 1 })
const icons = ['dashboard', 'stamp', 'image', 'order', 'coin', 'shield', 'users', 'role', 'menu', 'bell', 'log', 'upload', 'tag', 'doc', 'user']

const parentOptions = computed(() => rows.value.filter((m) => m.parentId === 0 && m.id !== 53 && m.id !== form.id))

async function load() {
  rows.value = await api.ops.menus()
}

function openDialog(row) {
  Object.assign(form, {
    id: row ? row.id : null,
    name: row ? row.name : '',
    parentId: row ? row.parentId : 0,
    path: row ? row.path : '',
    icon: row ? row.icon || 'dashboard' : 'dashboard',
    sort: row ? row.sort : 10,
    visible: row ? row.visible : 1
  })
  visible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写菜单名称')
    return
  }
  await api.ops.saveMenu({ ...form })
  ElMessage.success('已保存')
  visible.value = false
  load()
}

onMounted(load)
</script>
