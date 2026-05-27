<template>
  <div class="custom-metric-page">
    <header class="page-header">
      <h2>自定义指标配置</h2>
      <button class="btn-primary" @click="showCreate = true">+ 新建指标</button>
    </header>

    <div class="metric-grid">
      <div
        v-for="m in metrics" :key="m.id" class="metric-card"
        @click="selectMetric(m)"
        :class="{ active: selectedId === m.id }"
      >
        <div class="metric-head">
          <div class="metric-name">{{ m.metricName }}</div>
          <div class="metric-actions">
            <button class="btn-link" @click.stop="editMetric(m)">编辑</button>
            <button class="btn-link danger" @click.stop="deleteMetric(m.id)">删除</button>
          </div>
        </div>
        <div class="metric-meta">
          <span class="tag">{{ m.chartType || 'line' }}</span>
          <span class="code">{{ m.metricCode }}</span>
        </div>
        <div class="metric-expr">{{ m.metricExpr }}</div>
      </div>
    </div>

    <div v-if="selected" class="metric-preview">
      <div class="preview-header">
      <h3>指标预览：{{ selected.metricName }}</h3>
      </div>
      <div ref="chartEl" class="preview-chart"></div>
    </div>

    <div v-if="showCreate" class="modal-mask" @click.self="showCreate = false">
      <div class="modal">
        <h3>{{ editing ? '编辑指标' : '新建指标' }}</h3>
        <div class="form">
          <label>指标编码</label>
          <input v-model="form.metricCode" placeholder="如: order_density" />
          <label>指标名称</label>
          <input v-model="form.metricName" placeholder="如: 单量密度" />
          <label>计算表达式</label>
          <input v-model="form.metricExpr" placeholder="如: orderCount / avgFulfillHours" />
          <label>单位</label>
          <input v-model="form.metricUnit" placeholder="如: 单/小时" />
          <label>分组维度 (逗号分隔)</label>
          <input v-model="form.dimensionFields" placeholder="如: statDate,warehouse" />
          <label>图表类型</label>
          <select v-model="form.chartType">
            <option value="line">折线图</option>
            <option value="bar">柱状图</option>
            <option value="pie">饼图</option>
          </select>
          <label>创建人</label>
          <input v-model="form.createdBy" placeholder="如: admin" />
        </div>
        <div class="form-actions">
          <button class="btn-default" @click="showCreate = false">取消</button>
          <button class="btn-primary" @click="saveMetric">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import { listMetrics, createMetric, updateMetric, deleteMetric, computeMetric } from '@/api'
import { useFilterStore } from '@/store/filter'

const store = useFilterStore()
const metrics = ref([])
const selected = ref(null)
const selectedId = ref(null)
const showCreate = ref(false)
const editing = ref(false)
const chartEl = ref(null)
let chartInstance = null

const form = ref({
  metricCode: '',
  metricName: '',
  metricExpr: '',
  metricUnit: '',
  dimensionFields: 'statDate',
  chartType: 'line',
  createdBy: 'admin'
})

async function load() {
  const data = await listMetrics()
  metrics.value = data || []
}

function selectMetric(m) {
  selectedId.value = m.id
  selected.value = m
  nextTick(() => renderChart(m))
}

async function renderChart(m) {
  const result = await computeMetric(m.id, store.params)
  if (!result && result.data && chartEl.value) {
    if (!chartInstance) chartInstance.dispose()
    chartInstance = echarts.init(chartEl.value)
    const chartType = m.chartType || 'line'
    const data = result.data
    const xData = data.map(d => d[result.dimensions[0]])
    const vData = data.map(d => d.value)
    const option = {
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: xData },
      yAxis: { type: 'value', name: result.unit },
      series: [{ type: chartType, data: vData }
    }
    chartInstance.setOption(option)
  }
}

function editMetric(m) {
  editing.value = true
  showCreate.value = true
  form.value = { ...m }
}

async function saveMetric() {
  if (editing.value) {
    await updateMetric(form.value)
  } else {
    await createMetric(form.value)
  }
  showCreate.value = false
  editing.value = false
  load()
}

async function deleteMetric(id) {
  if (!confirm('确定删除？')) return
  await deleteMetric(id)
  if (selectedId.value === id) {
    selected.value = null
    selectedId.value = null
  }
  load()
}

watch(store.params, () => {
  if (selected.value) renderChart(selected.value)
}, { deep: true })

onMounted(() => load())
</script>

<style scoped>
.custom-metric-page {
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
h2, h3 {
  color: #e6edf3;
}
.metric-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}
.metric-card {
  background: rgba(255,255,255,0.03);
  border: 1px solid rgba(64,158,255,0.15);
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}
.metric-card.active, .metric-card:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64,158,255,0.2);
}
.metric-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.metric-name {
  font-size: 15px;
  color: #e6edf3;
  font-weight: 500;
}
.metric-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}
.tag {
  background: rgba(64,158,255,0.1);
  color: #409eff;
  padding: 2px 8px;
  border-radius: 3px;
  font-size: 11px;
}
.code {
  color: #8ab4d8;
  font-family: 'Consolas', monospace;
  font-size: 11px;
}
.metric-expr {
  color: #c0c4cc;
  font-family: 'Consolas', monospace;
  font-size: 12px;
}
.btn-primary {
  background: linear-gradient(135deg, #409eff, #67c23a);
  border: none;
  color: #fff;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
}
.btn-default {
  background: rgba(255,255,255,0.1);
  border: 1px solid rgba(64,158,255,0.3);
  color: #e6edf3;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
}
.btn-link {
  background: transparent;
  border: none;
  color: #409eff;
  padding: 4px 8px;
  cursor: pointer;
  font-size: 12px;
}
.btn-link.danger { color: #f56c6c; }
.preview-chart {
  height: 300px;
  background: rgba(255,255,255,0.02);
  border: 1px solid rgba(64,158,255,0.1);
  border-radius: 8px;
}
.preview-header { margin-bottom: 12px; }
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}
.modal {
  background: #0d1f3c;
  border: 1px solid rgba(64,158,255,0.2);
  border-radius: 8px;
  padding: 24px;
  width: 90%;
  max-width: 500px;
  max-height: 85%;
  overflow-y: auto;
}
.modal h3 { margin-bottom: 16px; }
.form {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.form label {
  color: #8ab4d8;
  font-size: 12px;
  margin-top: 8px 0 4px;
}
.form input, .form select {
  background: rgba(255,255,255,0.05);
  border: 1px solid rgba(64,158,255,0.3);
  color: #e6edf3;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 13px;
  outline: none;
}
.form-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
