<template>
  <div class="kpi-card" :style="{ '--accent': color }">
    <div class="kpi-label">{{ label }}</div>
    <div class="kpi-value" v-if="!loading && value !== null">
      <span class="num">{{ formatValue(value) }}</span>
      <span class="unit">{{ unit }}</span>
    </div>
    <div class="kpi-value placeholder" v-else>
      <span class="skeleton"></span>
    </div>
    <div class="kpi-bar"></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: String,
  value: [Number, String],
  unit: String,
  color: String,
  loading: Boolean
})

function formatValue(v) {
  if (typeof v === 'number') {
    if (v >= 10000) return (v / 10000).toFixed(1) + '万'
    return v.toLocaleString()
  }
  return v || '--'
}
</script>

<style scoped>
.kpi-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(64, 158, 255, 0.15);
  border-radius: 8px;
  padding: 16px 20px;
  position: relative;
  overflow: hidden;
  transition: transform 0.3s, border-color 0.3s;
}

.kpi-card:hover {
  transform: translateY(-2px);
  border-color: var(--accent);
}

.kpi-label {
  font-size: 13px;
  color: #8ab4d8;
  margin-bottom: 10px;
}

.kpi-value {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.num {
  font-size: 32px;
  font-weight: bold;
  color: var(--accent);
  font-family: 'Consolas', monospace;
  text-shadow: 0 0 20px var(--accent);
}

.unit {
  font-size: 13px;
  color: #8ab4d8;
}

.skeleton {
  display: inline-block;
  width: 120px;
  height: 36px;
  background: linear-gradient(90deg, rgba(255,255,255,0.05), rgba(255,255,255,0.1), rgba(255,255,255,0.05));
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.kpi-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--accent);
  opacity: 0.6;
}
</style>
