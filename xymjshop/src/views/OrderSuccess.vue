<template>
  <div class="success-container">
    <div class="card">
      <div class="success-icon">✅</div>
      <h1>支付成功！</h1>
      <div class="order-info" v-if="orderStore.currentOrder">
        <p>订单号：{{ orderStore.currentOrder.orderId }}</p>
        <p>支付金额：¥{{ orderStore.currentOrder.totalAmount.toFixed(2) }}</p>
        <div class="address-box">
          <h3>收货地址</h3>
          <p>{{ orderStore.currentOrder.recipient }} {{ orderStore.currentOrder.phone }}</p>
          <p>{{ orderStore.currentOrder.address }}</p>
        </div>
      </div>
      <button @click="$router.push('/home')">返回首页</button>
    </div>
  </div>
</template>

<script setup>
import { useOrderStore } from '../stores/order'
const orderStore = useOrderStore()
</script>

<style scoped>
.success-container {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  justify-content: center;
  align-items: center;
}
.card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  text-align: center;
  width: 500px;
}
.success-icon {
  font-size: 64px;
  margin-bottom: 20px;
}
.order-info {
  text-align: left;
  margin: 30px 0;
  background: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
}
.address-box {
  margin-top: 20px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}
button {
  background: #42b983;
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 8px;
  cursor: pointer;
}
</style>
