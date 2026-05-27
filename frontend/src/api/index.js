import request from './request'

export const getOverview = (params) => request.get('/kpi/overview', { params })
export const getTrend = (params) => request.get('/kpi/trend', { params })
export const getWarehouse = (params) => request.get('/kpi/warehouse', { params })
export const getRegion = (params) => request.get('/kpi/region', { params })
export const getCarrier = (params) => request.get('/kpi/carrier', { params })
export const getLine = (params) => request.get('/kpi/line', { params })

export const getExceptionOverview = (params) => request.get('/exception/overview', { params })
export const getExceptionTrend = (params) => request.get('/exception/trend', { params })
export const getExceptionByWarehouse = (params) => request.get('/exception/warehouse', { params })
export const getExceptionByCarrier = (params) => request.get('/exception/carrier', { params })

export const getForecastOrders = (params, days) => request.get('/forecast/orders', { params: { ...params, days } })

export const listMetrics = () => request.get('/metric')
export const getMetric = (id) => request.get('/metric/' + id)
export const createMetric = (data) => request.post('/metric', data)
export const updateMetric = (data) => request.put('/metric', data)
export const deleteMetric = (id) => request.delete('/metric/' + id)
export const computeMetric = (id, params) => request.get('/metric/' + id + '/compute', { params })
