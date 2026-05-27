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
  const pieData = props.data.map(d => ({
    name: d.carrier,
    value: d.orderCount
  }))

  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#c0c4cc', '#909399']

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(13, 31, 60, 0.95)',
      borderColor: '#409eff',
      textStyle: { color: '#e6edf3' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      textStyle: { color: '#8ab4d8', fontSize: 12 }
    },
    color: colors,
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: {
          borderColor: '#0d1f3c',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold',
            color: '#e6edf3'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(64,158,255,0.5)'
          }
        },
        data: pieData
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
