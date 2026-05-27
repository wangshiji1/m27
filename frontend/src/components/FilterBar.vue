<template>
  <div class="filter-bar">
    <div class="filter-item">
      <label>时间范围</label>
      <input type="date" v-model="startDate" @change="onDateChange" />
      <span class="sep">至</span>
      <input type="date" v-model="endDate" @change="onDateChange" />
    </div>
    <div class="filter-item">
      <label>仓库</label>
      <select v-model="warehouse" @change="onChange('warehouse', $event)">
        <option value="">全部</option>
        <option v-for="w in warehouses" :key="w" :value="w">{{ w }}</option>
      </select>
    </div>
    <div class="filter-item">
      <label>线路</label>
      <select v-model="line" @change="onChange('line', $event)">
        <option value="">全部</option>
        <option v-for="l in lines" :key="l" :value="l">{{ l }}</option>
      </select>
    </div>
    <div class="filter-item">
      <label>承运商</label>
      <select v-model="carrier" @change="onChange('carrier', $event)">
        <option value="">全部</option>
        <option v-for="c in carriers" :key="c" :value="c">{{ c }}</option>
      </select>
    </div>
    <div class="filter-item">
      <label>粒度</label>
      <select v-model="granularity" @change="onChange('granularity', $event)">
        <option value="DAY">日</option>
        <option value="WEEK">周</option>
        <option value="MONTH">月</option>
      </select>
    </div>
    <button class="btn-refresh" @click="onRefresh">
      <i>⟳</i> 刷新
    </button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useFilterStore } from '@/store/filter'
import dayjs from 'dayjs'

const store = useFilterStore()
const startDate = ref(dayjs().subtract(7, 'day').format('YYYY-MM-DD'))
const endDate = ref(dayjs().format('YYYY-MM-DD'))
const warehouse = ref('')
const line = ref('')
const carrier = ref('')
const granularity = ref('DAY')

const warehouses = ['北京仓', '上海仓', '广州仓', '成都仓', '武汉仓']
const lines = ['华北干线', '华东干线', '华南干线', '西部专线']
const carriers = ['顺丰', '京东', '中通', '圆通', '韵达']

function onDateChange() {
  store.setFilter('startDate', startDate.value)
  store.setFilter('endDate', endDate.value)
}

function onChange(key, e) {
  store.setFilter(key, e.target.value)
}

function onRefresh() {
  store.setFilter('startDate', startDate.value)
  store.setFilter('endDate', endDate.value)
}

onMounted(() => {
  store.setFilter('startDate', startDate.value)
  store.setFilter('endDate', endDate.value)
})
</script>

<style scoped>
.filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
  flex-wrap: wrap;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-item label {
  font-size: 13px;
  color: #8ab4d8;
  white-space: nowrap;
}

.filter-item input,
.filter-item select {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(64, 158, 255, 0.3);
  color: #e6edf3;
  padding: 6px 10px;
  border-radius: 4px;
  font-size: 13px;
  outline: none;
}

.filter-item input:focus,
.filter-item select:focus {
  border-color: #409eff;
}

.filter-item input[type="date"]::-webkit-calendar-picker-indicator {
  filter: invert(1);
}

.sep {
  color: #8ab4d8;
  font-size: 12px;
}

.btn-refresh {
  margin-left: auto;
  background: linear-gradient(135deg, #409eff, #67c23a);
  border: none;
  color: #fff;
  padding: 8px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: opacity 0.2s;
}

.btn-refresh:hover {
  opacity: 0.85;
}

.btn-refresh i {
  font-style: normal;
  margin-right: 4px;
}
</style>
