<template>
  <div ref="el" class="chart-box" :style="{ height: height }"></div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

/**
 * 图表容器：统一色序与字体，跟随容器尺寸自适应。
 * 看板里所有图都用它，保证多图并排时配色与字号一致（design/design-system.md 图表色序）。
 */
const props = defineProps({
  option: { type: Object, required: true },
  height: { type: String, default: '200px' }
})

const el = ref(null)
let chart = null
let ro = null

const PALETTE = ['#2E6B7E', '#C9922E', '#D9714B', '#6B7C9B', '#3E8A6B', '#8A968E']

function render() {
  if (!chart) return
  chart.setOption(
    {
      color: PALETTE,
      textStyle: { fontFamily: 'PingFang SC, Microsoft YaHei, sans-serif', color: '#4C5C63', fontSize: 11 },
      tooltip: {
        confine: true,
        backgroundColor: '#fff',
        borderColor: '#E5E0D6',
        textStyle: { fontSize: 12, color: '#1A2428' }
      },
      grid: { left: 6, right: 10, top: 26, bottom: 2, containLabel: true },
      ...props.option
    },
    true
  )
}

onMounted(() => {
  chart = echarts.init(el.value)
  render()
  ro = new ResizeObserver(() => chart && chart.resize())
  ro.observe(el.value)
})

watch(() => props.option, render, { deep: true })

onBeforeUnmount(() => {
  ro && ro.disconnect()
  chart && chart.dispose()
  chart = null
})
</script>

<style scoped>
.chart-box { width: 100%; min-height: 110px; }
</style>
