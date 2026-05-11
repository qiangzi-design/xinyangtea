<template>
  <div class="order-container">
    <header class="header">
      <div class="logo" @click="$router.push('/home')">🍵 信阳毛尖商城</div>
      <div class="back-btn" @click="$router.push('/home')">← 返回首页</div>
    </header>

    <main class="order-main">
      <h1>我的订单</h1>

      <!-- 个人信息卡片 -->
      <div class="profile-card">
        <h3>个人信息</h3>
        <div class="profile-info">
          <div class="info-row"><span class="label">用户名：</span><span>{{ userStore.userInfo.username }}</span></div>
          <div class="info-row"><span class="label">真实姓名：</span><span>{{ userStore.userInfo.realName || '未填写' }}</span></div>
          <div class="info-row"><span class="label">联系电话：</span><span>{{ userStore.userInfo.phone || '未填写' }}</span></div>
          <div class="info-row"><span class="label">收货地址：</span><span>{{ userStore.userInfo.address || '未填写' }}</span></div>
          <div class="info-row"><span class="label">会员状态：</span><span>{{ userStore.isVip ? 'VIP会员（享9折）' : '普通用户' }}</span></div>
        </div>
        <button class="edit-btn" @click="$router.push('/profile')">编辑资料</button>
      </div>

      <!-- 订单列表 -->
      <div class="order-list">
        <h3>历史订单</h3>
        <div v-if="orderList.length === 0" class="empty-order">暂无订单，去逛逛吧~</div>
        <div v-else>
          <div v-for="order in orderList" :key="order.id || order.orderId" class="order-item">
            <div class="order-header">
              <span>订单号：{{ order.orderId || ('ORD' + order.id) }}</span>
              <span>下单时间：{{ formatTime(order.createdAt || order.date) }}</span>
              <span class="status">状态：{{ order.status || '已支付' }}</span>
            </div>
            <div class="order-goods">
              <div v-for="item in order.items" :key="item.id" class="order-goods-item">
                <img :src="item.image" class="goods-img" />
                <div class="goods-info">
                  <div>{{ item.productName || item.name }}</div>
                  <div>x{{ item.quantity }}</div>
                  <div>¥{{ item.unitPrice || item.price }}</div>
                </div>
              </div>
            </div>
            <div class="order-footer">
              <div>实付：¥{{ order.totalAmount.toFixed(2) }}</div>
              <div v-if="order.address" class="order-address">
                <span>收货地址：{{ order.recipient }} {{ order.phone }} {{ order.address }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { useOrderStore } from '../stores/order'
import { orderApi } from '../api/order'

const userStore = useUserStore()
const orderStore = useOrderStore()
const orderList = ref([])

const formatTime = (value) => {
  if (!value) return '未知'
  return new Date(value).toLocaleString()
}

onMounted(async () => {
  try {
    // 管理员查看全部订单，普通用户只查看自己的订单
    orderList.value = userStore.isAdmin
      ? await orderApi.listAll()
      : await orderApi.listByUser(userStore.userInfo.id)
  } catch (error) {
    if (orderStore.currentOrder) {
      orderList.value = [orderStore.currentOrder]
    } else {
      alert(error.message)
    }
  }
})
</script>

<style scoped>
.order-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: sans-serif;
}
.header {
  background-color: #42b983;
  color: white;
  padding: 15px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo {
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
}
.back-btn {
  cursor: pointer;
  font-size: 14px;
}
.order-main {
  max-width: 1000px;
  margin: 40px auto;
  padding: 0 20px;
}
.order-main h1 {
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
}
.profile-card {
  background: white;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 30px;
  position: relative;
}
.profile-card h3 {
  margin-top: 0;
  margin-bottom: 15px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}
.profile-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}
.info-row {
  font-size: 14px;
  color: #333;
}
.info-row .label {
  font-weight: bold;
  color: #666;
  margin-right: 10px;
}
.edit-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  background: #42b983;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 6px;
  cursor: pointer;
}
.order-list h3 {
  margin-bottom: 20px;
}
.order-item {
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  margin-bottom: 20px;
  overflow: hidden;
}
.order-header {
  background: #f9f9f9;
  padding: 12px 20px;
  display: flex;
  gap: 30px;
  font-size: 14px;
  color: #666;
  border-bottom: 1px solid #eee;
}
.status {
  color: #42b983;
  font-weight: bold;
}
.order-goods {
  padding: 15px 20px;
}
.order-goods-item {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}
.goods-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
}
.order-footer {
  padding: 12px 20px;
  background: #f9f9f9;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  font-weight: bold;
}
.order-address {
  font-size: 12px;
  color: #666;
  font-weight: normal;
}
.empty-order {
  text-align: center;
  padding: 60px;
  background: white;
  border-radius: 10px;
  color: #999;
}
</style>
