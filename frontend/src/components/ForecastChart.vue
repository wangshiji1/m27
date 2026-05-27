<template>
  <div class="forecast-wrap">
    <div v-if="loading" class="chart-loading">
      <div class="spinner"></div>
      <span>预测计算中...</span>
    </div>
    <div v-else-if="!hasData" class="chart-empty">
      <span>历史数据不足，无法预测</span>
    </div>
    <div v-else ref="chartEl" class="chart-canvas"></div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  loading: Boolean,
  data: Object
})

const chartEl = ref(null)
let chartInstance = null

const hasData = computed(() => {
  return props.data && props.data.forecast && props.data.forecast.length > 0
})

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
  const forecast = props.data.forecast
  const dates = forecast.map(f => f.date)
  const values = forecast.map(f => f.forecast)
  const lower = forecast.map(f => f.lowerBound)
  const upper = forecast.map(f => f.upperBound)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(13, 31, 60, 0.95)',
      borderColor: '#67c23a',
      textStyle: { color: '#e6edf3' },
      formatter: (params) => {
        const p = params[0]
        if (!p) return ''
        const d = forecast[p.dataIndex]
        return `<div>${d.date}</div>
          <div>预测值: <b>${d.forecast}</b></div>
          <div>置信区间: [${d.lowerBound}, ${d.upperBound}]</div>`
      }
    },
    grid: {
      left: 50,
      right: 30,
      top: 30,
      bottom: 30
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
      axisLabel: { color: '#8ab4d8', fontSize: 11 },
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      name: '单量',
      axisLine: { lineStyle: { color: 'rgba(64,158,255,0.3)' } },
      axisLabel: { color: '#8ab4d8' },
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
    },
    series: [
      {
        name: '置信上界',
        type: 'line',
        data: upper,
        stack: 'confidence',
        lineStyle: { opacity: 0 },
        itemStyle: { opacity: 0 },
        areaStyle: { opacity: 0 },
        silent: true
      },
      {
        name: '置信区间',
        type: 'line',
        data: lower.map((v, i) => upper[i] - v),
        stack: 'confidence',
        lineStyle: { opacity: 0 },
        itemStyle: { opacity: 0 },
        areaStyle: {
          color: 'rgba(103,194,58,0.15)',
          origin: 'start'
        },
        silent: true
      },
      {
        name: '预测单量',
        type: 'line',
        data: values,
        smooth: true,
        lineStyle: { color: '#67c23a', width: 3 },
        itemStyle: { color: '#67c23a' },
        symbol: 'circle',
        symbolSize: 8,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103,194,58,0.4)' },
            { offset: 1, color: 'rgba(103,194,58,0.05)' }
          ])
        }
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
.forecast-wrap {
  flex: 1;
  position: relative;
  min-height: 0;
}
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
