<template>
  <component :is="layout">
    <router-view />
  </component>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import OpsLayout from './layouts/OpsLayout.vue'
import StudioLayout from './layouts/StudioLayout.vue'
import PortalLayout from './layouts/PortalLayout.vue'
import { state } from './store/user'

const route = useRoute()

/**
 * 布局选择：
 *   ops     → 平台运营后台（深色侧栏 + 顶栏）
 *   studio  → 摄影师工作室（浅色原木侧栏）
 *   portal  → 商用客户门户（顶部导航 + 大图）
 *   auto    → 个人中心，按当前角色自动选择
 */
const layout = computed(() => {
  const meta = route.meta.layout
  if (meta === 'ops') return OpsLayout
  if (meta === 'studio') return StudioLayout
  if (meta === 'portal') return PortalLayout
  if (meta === 'auto') {
    const role = state.user && state.user.roleCode
    if (role === 'PHOTOGRAPHER') return StudioLayout
    if (role === 'CLIENT') return PortalLayout
    return OpsLayout
  }
  return 'div'
})
</script>
