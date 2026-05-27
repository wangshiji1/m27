import { defineStore } from 'pinia'

export const useFilterStore = defineStore('filter', {
  state: () => ({
    startDate: '',
    endDate: '',
    warehouse: '',
    line: '',
    carrier: '',
    region: '',
    granularity: 'DAY'
  }),
  getters: {
    params(state) {
      const p = {}
      if (state.startDate) p.startDate = state.startDate
      if (state.endDate) p.endDate = state.endDate
      if (state.warehouse) p.warehouse = state.warehouse
      if (state.line) p.line = state.line
      if (state.carrier) p.carrier = state.carrier
      if (state.region) p.region = state.region
      if (state.granularity) p.granularity = state.granularity
      return p
    }
  },
  actions: {
    setFilter(key, value) {
      this[key] = value
    },
    reset() {
      this.startDate = ''
      this.endDate = ''
      this.warehouse = ''
      this.line = ''
      this.carrier = ''
      this.region = ''
      this.granularity = 'DAY'
    }
  }
})
