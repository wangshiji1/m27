<template>
  <div class="screen">
    <header class="header">
      <h1 class="title">履约全链路数据可视化大屏</h1>
      <div class="header-right">
        <span class="time">{{ currentTime }}</span>
        <span class="status" :class="{ online: connected }">
          <i class="dot"></i>
          {{ connected ? '数据正常' : '连接异常' }}
        </span>
      </div>
    </header>

    <FilterBar />

    <div class="kpi-row">
      <KPICard
        v-for="(kpi, idx) in kpiList"
        :key="idx"
        :label="kpi.label"
        :value="kpi.value"
        :unit="kpi.unit"
        :color="kpi.color"
        :loading="loading"
      />
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <div class="card-title">履约时效趋势</div>
        <TrendChart :loading="loading" :data="trendData" />
      </div>
      <div class="chart-card">
        <div class="card-title">异常工单归因分析</div>
        <ExceptionChart :loading="loading" :data="exceptionData" />
      </div>
      <div class="chart-card">
        <div class="card-title">仓库维度分析</div>
        <WarehouseBar :loading="loading" :data="warehouseData" />
      </div>
      <div class="chart-card">
        <div class="card-title">未来7天单量预测</div>
        <ForecastChart :loading="loading" :data="forecastData" />
      </div>
      <div class="chart-card">
        <div class="card-title">承运商占比</div>
        <CarrierPie :loading="loading" :data="carrierData" />
      </div>
      <div class="chart-card">
        <div class="card-title">区域配送效率</div>
        <RegionMap :loading="loading" :data="regionData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useFilterStore } from '@/store/filter'
import { getOverview, getTrend, getWarehouse, getRegion, getCarrier,
  getExceptionOverview, getForecastOrders } from '@/api'
import dayjs from 'dayjs'
import FilterBar from '@/components/FilterBar.vue'
import KPICard from '@/components/KPICard.vue'
import TrendChart from '@/components/TrendChart.vue'
import WarehouseBar from '@/components/WarehouseBar.vue'
import CarrierPie from '@/components/CarrierPie.vue'
import RegionMap from '@/components/RegionMap.vue'
import ExceptionChart from '@/components/ExceptionChart.vue'
import ForecastChart from '@/components/ForecastChart.vue'

const store = useFilterStore()
const loading = ref(false)
const connected = ref(true)
const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'))
const overview = ref({})
const trendData = ref([])
const warehouseData = ref([])
const regionData = ref([])
const carrierData = ref([])
const exceptionData = ref({})
const forecastData = ref({})

let timer = null
let refreshTimer = null

const kpiList = computed(() => [
  { label: '订单总量', value: overview.value.orderCount || 0, unit: '单', color: '#409eff' },
  { label: '平均履约时效', value: overview.value.avgFulfillHours || 0, unit: '小时', color: '#67c23a' },
  { label: '分拣错误率', value: overview.value.sortingErrorRate || 0, unit: '%', color: '#e6a23c' },
  { label: '准时送达率', value: overview.value.onTimeDeliveryRate || 0, unit: '%', color: '#f56c6c' },
  { label: '仓储周转率', value: overview.value.warehouseTurnover || 0, unit: '次', color: '#c0c4cc' }
])

async function fetchData() {
  loading.value = true
  try {
    const params = store.params
    const results = await Promise.all([
      getOverview(params),
      getTrend(params),
      getWarehouse(params),
      getRegion(params),
      getCarrier(params),
      getExceptionOverview(params),
      getForecastOrders(params, 7)
    ])
    const [ov, trend, wh, region, carrier, exception, forecast] = results
    if (ov === null || trend === null || wh === null || region === null || carrier === null) {
      connected.value = false
      return
    }
    connected.value = true
    overview.value = ov || {}
    trendData.value = trend || []
    warehouseData.value = wh || []
    regionData.value = region || []
    carrierData.value = carrier || []
    exceptionData.value = exception || {}
    forecastData.value = forecast || {}
  } catch (e) {
    console.error('fetchData error', e)
    connected.value = false
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
  timer = setInterval(() => {
    currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
  }, 1000)
  refreshTimer = setInterval(fetchData, 60000)
})

onUnmounted(() => {
  clearInterval(timer)
  clearInterval(refreshTimer)
})

watch(() => store.params, () => fetchData(), { deep: true })
</script>

<style scoped>
.screen {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #0a1628 0%, #0d1f3c 100%);
  padding: 16px 24px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0 16px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.2);
}

.title {
  font-size: 28px;
  font-weight: bold;
  background: linear-gradient(90deg, #409eff, #67c23a);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  letter-spacing: 4px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.time {
  font-size: 14px;
  color: #8ab4d8;
  font-family: 'Consolas', monospace;
}

.status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #e6a23c;
}

.status.online {
  color: #67c23a;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

.kpi-row {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin: 16px 0;
}

.charts-grid {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: repeat(3, 1fr);
  gap: 16px;
  min-height: 0;
}

.chart-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(64, 158, 255, 0.2);
  border-radius: 8px;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.card-title {
  font-size: 14px;
  color: #8ab4d8;
  margin-bottom: 8px;
  padding-left: 8px;
  border-left: 3px solid #409eff;
}
</style>
