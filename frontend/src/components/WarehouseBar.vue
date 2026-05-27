<template>
  <div class="chart-wrapper">
    <div v-if="loading" class="chart-loading">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>
    <div v-else-if="!hasData" class="chart-empty">
      <span>暂无数据</span>
    </div>
    <div v-else ref="chartEl" class="chart-canvas"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  loading: Boolean,
  data: Array
})

const chartEl = ref(null)
let chartInstance = null

const hasData = computed(() => props.data && props.data.length > 0)

function initChart() {
  if (!chartEl.value) return
  chartInstance = echarts.init(chartEl.value)
  window.addEventListener('resize', handleResize)
}

function handleResize() {
  chartInstance && chartInstance.resize()
}

function updateChart() {
  if (!chartInstance || !hasData.value) return
  const names = props.data.map(d => d.warehouse)
  const orders = props.data.map(d => d.orderCount)
  const errRate = props.data.map(d => d.sortingErrorRate)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 31, 60, 0.95)',
      borderColor: '#409eff',
      textStyle: { color: '#e6edf3' }
    },
    legend: {
      data: ['订单量', '分拣错误率(%)'],
      textStyle: { color: '#8ab4d8' },
      top: 0
    },
    grid: {
      left: 60,
      right: 50,
      top: 40,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: names,
      axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
      axisLabel: { color: '#8ab4d8', rotate: 30 }
    },
    yAxis: [
      {
        type: 'value',
        name: '订单量',
        axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
        axisLabel: { color: '#8ab4d8' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
      },
      {
        type: 'value',
        name: '错误率(%)',
        axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
        axisLabel: { color: '#8ab4d8' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '订单量',
        type: 'bar',
        data: orders,
        barWidth: '40%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: 'rgba(64,158,255,0.15)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '分拣错误率(%)',
        type: 'line',
        yAxisIndex: 1,
        data: errRate,
        smooth: true,
        lineStyle: { color: '#e6a23c', width: 2 },
        itemStyle: { color: '#e6a23c' }
      }
    ]
  }

  chartInstance.setOption(option, true)
}

onMounted(() => {
  nextTick(() => {
    initChart()
    if (hasData.value) updateChart()
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance && chartInstance.dispose()
})

watch(() => props.data, () => {
  nextTick(() => {
    if (hasData.value) {
      if (!chartInstance) initChart()
      updateChart()
    }
  })
}, { deep: true })
</script>

<style scoped>
.chart-wrapper { flex: 1; position: relative; min-height: 0; }
.chart-canvas { width: 100%; height: 100%; }
.chart-loading, .chart-empty {
  position: absolute; inset: 0;
  display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  color: #8ab4d8; font-size: 13px;
}
.chart-loading { gap: 12px; }
.spinner {
  width: 32px; height: 32px;
  border: 3px solid rgba(64,158,255,0.2);
  border-top-color: #409eff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
</style>
