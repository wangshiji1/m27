<template>
  <div class="chart-wrapper" ref="chartRef">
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

const chartRef = ref(null)
const chartEl = ref(null)
let chartInstance = null

const hasData = computed(() => {
  return props.data && props.data.length > 0
})

function initChart() {
  if (!chartEl.value) return
  chartInstance = echarts.init(chartEl.value, null, { renderer: 'canvas' })
  window.addEventListener('resize', handleResize)
}

function handleResize() {
  chartInstance && chartInstance.resize()
}

function updateChart() {
  if (!chartInstance || !hasData.value) return
  const dates = props.data.map(d => d.date)
  const orders = props.data.map(d => d.orderCount)
  const hours = props.data.map(d => d.avgFulfillHours)
  const onTime = props.data.map(d => d.onTimeDeliveryRate)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 31, 60, 0.95)',
      borderColor: '#409eff',
      textStyle: { color: '#e6edf3' }
    },
    legend: {
      data: ['订单量', '履约时效(小时)', '准时送达率(%)'],
      textStyle: { color: '#8ab4d8' },
      top: 0
    },
    grid: {
      left: 50,
      right: 50,
      top: 40,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
      axisLabel: { color: '#8ab4d8' }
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
        name: '小时 / %',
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
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: 'rgba(64,158,255,0.2)' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      },
      {
        name: '履约时效(小时)',
        type: 'line',
        yAxisIndex: 1,
        data: hours,
        smooth: true,
        lineStyle: { color: '#67c23a', width: 2 },
        itemStyle: { color: '#67c23a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103,194,58,0.3)' },
            { offset: 1, color: 'rgba(103,194,58,0)' }
          ])
        }
      },
      {
        name: '准时送达率(%)',
        type: 'line',
        yAxisIndex: 1,
        data: onTime,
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
    if (hasData.value) {
      updateChart()
    }
  })
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance && chartInstance.dispose()
  chartInstance = null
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
.chart-wrapper {
  flex: 1;
  position: relative;
  min-height: 0;
}

.chart-canvas {
  width: 100%;
  height: 100%;
}

.chart-loading,
.chart-empty {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8ab4d8;
  font-size: 13px;
}

.chart-loading {
  gap: 12px;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid rgba(64, 158, 255, 0.2);
  border-top-color: #409eff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
