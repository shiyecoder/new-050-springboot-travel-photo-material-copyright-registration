<template>
  <div class="grid-13">
    <div class="card">
      <div class="card-title">角色列表</div>
      <div v-for="r in roles" :key="r.id" class="rowline" style="cursor: pointer" @click="pick(r)">
        <div>
          <div class="cell-title">{{ r.name }}</div>
          <div class="cell-sub">{{ r.code }}</div>
        </div>
        <span class="tag" :class="current && current.id === r.id ? 'gold' : 'info'">
          {{ permissionCount(r) }} 项权限
        </span>
      </div>
      <div class="muted" style="margin-top: 12px; line-height: 1.9">
        菜单按角色动态下发（需求 3 / 8）；平台运营角色的菜单不可裁剪，避免把自己锁在外面。
      </div>
    </div>

    <div class="card">
      <div class="card-title">
        为「{{ current ? current.name : '' }}」分配菜单
        <span class="sub">勾选后该角色登录只见这些菜单</span>
      </div>
      <el-tree
        :key="'tree-' + (current ? current.id : 0)"
        ref="treeRef"
        :data="tree"
        :default-checked-keys="defaultChecked"
        show-checkbox
        node-key="id"
        default-expand-all
        :props="{ label: 'name', children: 'children' }"
        style="margin-bottom: 12px"
      />
      <div style="display: flex; align-items: center; gap: 10px">
        <span class="muted">共 {{ checkedCount }} 个菜单</span>
        <div class="spacer"></div>
        <el-button @click="load">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存分配</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../../api'

const roles = ref([])
const allMenus = ref([])
const current = ref(null)
const treeRef = ref(null)
const checked = ref([])
const saving = ref(false)

/** 菜单管理自身不作为可分配项（需求 12：隐藏「菜单管理」和「分配菜单」里的菜单管理选项） */
const tree = computed(() => {
  const byId = {}
  allMenus.value
    .filter((m) => m.id !== 53 && m.name !== '菜单管理')
    .forEach((m) => {
      byId[m.id] = { ...m, children: [] }
    })
  const roots = []
  Object.values(byId).forEach((m) => {
    const p = byId[m.parentId]
    if (p) p.children.push(m)
    else roots.push(m)
  })
  // 顶级菜单若是被过滤掉的容器，则把子节点提上来
  return roots
})

const checkedCount = computed(() => checked.value.length)

/** 默认勾选：只保留树里真实存在的 id（菜单管理已被排除），由 el-tree 首次渲染时套用 */
const defaultChecked = computed(() => {
  const ids = new Set()
  const walk = (list) =>
    list.forEach((m) => {
      ids.add(m.id)
      if (m.children && m.children.length) walk(m.children)
    })
  walk(tree.value)
  return checked.value.filter((id) => ids.has(id))
})

function permissionCount(r) {
  try {
    return JSON.parse(r.permissions || '[]').length
  } catch (e) {
    return 0
  }
}

async function load() {
  roles.value = await api.ops.roles()
  if (!current.value && roles.value.length) current.value = roles.value[1] || roles.value[0]
  if (current.value) {
    const data = await api.ops.roleMenus(current.value.id)
    allMenus.value = data.all
    checked.value = data.checked || []
    // 勾选状态交给 :default-checked-keys + :key 重挂载，避免节点复用导致勾选丢失
  }
}

async function pick(r) {
  current.value = r
  await load()
}

async function save() {
  saving.value = true
  try {
    const keys = treeRef.value.getCheckedKeys().concat(treeRef.value.getHalfCheckedKeys())
    await api.ops.saveRoleMenus(current.value.id, { menuIds: keys })
    ElMessage.success('菜单分配已保存')
    checked.value = keys
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
