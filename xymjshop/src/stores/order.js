import { defineStore } from 'pinia'

export const useOrderStore = defineStore('order', {
  state: () => ({
    currentOrder: null
  }),
  actions: {
    createOrder(orderData) {
      this.currentOrder = {
        ...orderData,
        // 后端订单使用 id，前端展示时补一个友好的订单号字段
        orderId: orderData.orderId || `ORD${orderData.id || Date.now()}`,
        date: orderData.createdAt ? new Date(orderData.createdAt).toLocaleString() : new Date().toLocaleString()
      }
    },
    clearOrder() {
      this.currentOrder = null
    }
  }
})
