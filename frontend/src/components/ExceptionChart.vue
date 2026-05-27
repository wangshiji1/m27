<template>
  <div class="exception-wrap">
    <div v-if="loading" class="chart-loading">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>
    <div v-else-if="!hasData" class="chart-empty">
      <span>暂无异常数据</span>
    </div>
    <div v-else class="exception-content">
      <div class="exception-pie" ref="pieEl"></div>
      <div class="exception-list">
        <div
          v-for="(item, idx) in typeList"
          :key="item.exceptionType"
          class="ex-item"
          :style="{ '--rank-color': getRankColor(idx) }"
        >
          <span class="ex-rank">{{ idx + 1 }}</span>
          <span class="ex-name">{{ item.exceptionType }}</span>
          <span class="ex-count">{{ item.count }} 单</span>
          <div class="ex-bar"><div class="ex-bar-fill" :style="{ width: item.ratio + '%' }"></div></div>
          <span class="ex-ratio">{{ item.ratio }}%</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  loading: Boolean,
  data: Object
})

const pieEl = ref(null)
let chartInstance = null

const hasData = computed(() => {
  return props.data && props.data.typeDistribution && props.data.typeDistribution.length > 0
})

const typeList = computed(() => {
  if (!hasData.value) return []
  return props.data.typeDistribution.slice(0, 8)
})

function getRankColor(idx) {
  const colors = ['#f56c6c', '#e6a23c', '#409eff', '#67c23a', '#c0c4cc', '#909399', '#8ab4d8', '#606266']
  return colors[idx % colors.length]
}

function initChart() {
  if (!pieEl.value) return
  chartInstance = echarts.init(pieEl.value)
  window.addEventListener('resize', handleResize)
}

function handleResize() {
  chartInstance && chartInstance.resize()
}

function updateChart() {
  if (!chartInstance || !hasData.value) return
  const data = props.data.typeDistribution.map(t => ({
    name: t.exceptionType,
    value: t.count
  }))

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(13, 31, 60, 0.95)',
      borderColor: '#f56c6c',
      textStyle: { color: '#e6edf3' },
      formatter: '{b}: {c} ({d}%)'
    },
    color: ['#f56c6c', '#e6a23c', '#409eff', '#67c23a', '#c0c4cc', '#909399', '#8ab4d8', '#606266'],
    series: [{
      type: 'pie',
      radius: ['40%', '72%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderColor: '#0d1f3c',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(245,108,108,0.5)'
        }
      },
      data
    }]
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
.exception-wrap {
  flex: 1;
  position: relative;
  min-height: 0;
  display: flex;
}

.exception-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  width: 100%;
}

.exception-pie {
  width: 100%;
  height: 100%;
}

.exception-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  overflow-y: auto;
  padding-right: 4px;
}

.ex-item {
  display: grid;
  grid-template-columns: 24px 1fr 70px 1fr 50px;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  background: rgba(255,255,255,0.02);
  border-left: 3px solid var(--rank-color);
  border-radius: 4px;
}

.ex-rank {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--rank-color);
  color: #fff;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

.ex-name {
  font-size: 12px;
  color: #e6edf3;
}

.ex-count {
  font-size: 12px;
  color: #8ab4d8;
  font-family: 'Consolas', monospace;
}

.ex-bar {
  height: 6px;
  background: rgba(255,255,255,0.05);
  border-radius: 3px;
  overflow: hidden;
}

.ex-bar-fill {
  height: 100%;
  background: var(--rank-color);
  border-radius: 3px;
  transition: width 0.5s;
}

.ex-ratio {
  font-size: 12px;
  color: var(--rank-color);
  font-family: 'Consolas', monospace;
  text-align: right;
}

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
