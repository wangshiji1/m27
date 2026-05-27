<template>
  <div class="chart-wrapper">
    <div v-if="loading" class="chart-loading">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>
    <div v-else-if="!hasData" class="chart-empty">
      <span>暂无数据</span>
    </div>
    <div v-else class="region-list">
      <div
        v-for="(item, idx) in sortedData"
        :key="item.region"
        class="region-item"
        :style="{ '--bar-width': getBarWidth(item.onTimeDeliveryRate) }"
      >
        <div class="region-info">
          <span class="rank">{{ idx + 1 }}</span>
          <span class="name">{{ item.region }}</span>
        </div>
        <div class="region-metrics">
          <div class="metric">
            <span class="metric-label">准时率</span>
            <span class="metric-value" :class="getRateClass(item.onTimeDeliveryRate)">
              {{ item.onTimeDeliveryRate }}%
            </span>
          </div>
          <div class="metric">
            <span class="metric-label">订单量</span>
            <span class="metric-value">{{ formatOrders(item.orderCount) }}</span>
          </div>
          <div class="metric">
            <span class="metric-label">时效</span>
            <span class="metric-value">{{ item.avgFulfillHours }}h</span>
          </div>
        </div>
        <div class="rate-bar">
          <div class="rate-bar-fill"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  loading: Boolean,
  data: Array
})

const hasData = computed(() => props.data && props.data.length > 0)

const sortedData = computed(() => {
  if (!hasData.value) return []
  return [...props.data].sort((a, b) => b.onTimeDeliveryRate - a.onTimeDeliveryRate)
})

function getBarWidth(rate) {
  return Math.min(100, Math.max(0, rate || 0)) + '%'
}

function getRateClass(rate) {
  if (rate >= 95) return 'excellent'
  if (rate >= 90) return 'good'
  if (rate >= 85) return 'normal'
  return 'warning'
}

function formatOrders(n) {
  if (n >= 10000) return (n / 10000).toFixed(1) + '万'
  return n.toLocaleString()
}
</script>

<style scoped>
.chart-wrapper {
  flex: 1;
  position: relative;
  min-height: 0;
  overflow-y: auto;
}

.region-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 4px;
}

.region-item {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(64, 158, 255, 0.1);
  border-radius: 6px;
  padding: 10px 14px;
  position: relative;
  overflow: hidden;
}

.region-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.rank {
  width: 20px;
  height: 20px;
  background: linear-gradient(135deg, #409eff, #67c23a);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  color: #fff;
}

.name {
  font-size: 14px;
  color: #e6edf3;
  font-weight: 500;
}

.region-metrics {
  display: flex;
  gap: 20px;
  margin-bottom: 8px;
}

.metric {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.metric-label {
  font-size: 11px;
  color: #8ab4d8;
}

.metric-value {
  font-size: 13px;
  color: #e6edf3;
  font-family: 'Consolas', monospace;
}

.metric-value.excellent { color: #67c23a; }
.metric-value.good { color: #409eff; }
.metric-value.normal { color: #e6a23c; }
.metric-value.warning { color: #f56c6c; }

.rate-bar {
  height: 4px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 2px;
  overflow: hidden;
}

.rate-bar-fill {
  height: 100%;
  width: var(--bar-width);
  background: linear-gradient(90deg, #409eff, #67c23a);
  border-radius: 2px;
  transition: width 0.5s ease;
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
