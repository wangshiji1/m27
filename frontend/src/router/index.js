import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'BigScreen',
    component: () => import('@/views/BigScreen.vue')
  },
  {
    path: '/metric',
    name: 'CustomMetric',
    component: () => import('@/views/CustomMetric.vue')
  }
]

export default createRouter({
  history: createWebHashHistory(),
  routes
})
