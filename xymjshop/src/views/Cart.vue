<template>
  <div class="cart-container">
    <header class="header">
      <div class="logo" @click="$router.push('/home')">🍵 信阳毛尖商城</div>
      <div class="back-btn" @click="$router.push('/home')">← 继续购物</div>
    </header>

    <main class="cart-main">
      <h1>我的购物车</h1>

      <div v-if="cartStore.cartItems.length === 0" class="empty-cart">
        <div class="empty-icon">🛒</div>
        <p>购物车还是空的</p>
        <button @click="$router.push('/home')">去逛逛</button>
      </div>

      <div v-else class="cart-list">
        <div v-for="item in cartStore.cartItems" :key="item.id" class="cart-item">
          <div class="item-image">
            <img :src="item.image" :alt="item.name" />
          </div>
          <div class="item-info">
            <h3>{{ item.name }}</h3>
            <p class="item-spec">等级：{{ item.grade }} / {{ item.time }}</p>
            <p class="item-price">¥{{ item.price }}</p>
          </div>
          <!-- 数量控制区域（含库存显示） -->
          <div class="item-quantity">
            <button class="qty-btn" @click="cartStore.updateQuantity(item.id, -1)">-</button>
            <span class="qty-num">{{ item.quantity }}</span>
            <button class="qty-btn" @click="cartStore.updateQuantity(item.id, 1)">+</button>
            <span class="stock-info">库存：{{ item.stock }}</span>
          </div>
          <div class="item-total">
            <span>小计：¥{{ (item.price * item.quantity).toFixed(2) }}</span>
          </div>
          <button class="remove-btn" @click="cartStore.removeFromCart(item.id)">删除</button>
        </div>

        <div class="cart-footer">
          <div class="total-section">
            <div class="summary-row">
              <span>商品总额:</span>
              <span>¥{{ originalPrice.toFixed(2) }}</span>
            </div>
            <div v-if="isVip" class="summary-row vip-discount">
              <span>会员优惠 (9折):</span>
              <span>-¥{{ (originalPrice * 0.1).toFixed(2) }}</span>
            </div>
            <div class="total-price">
              <span>合计：</span>
              <span class="price">¥{{ totalPrice.toFixed(2) }}</span>
            </div>
          </div>
          <button class="checkout-btn" @click="checkout">去结算</button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const originalPrice = computed(() => {
  return cartStore.cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0)
})
const totalPrice = computed(() => cartStore.totalPrice)
const isVip = computed(() => userStore.isVip)

const checkout = () => {
  if (cartStore.cartItems.length === 0) {
    alert('购物车是空的！')
    return
  }
  // 真实订单在结算页提交给后端，这里只负责进入确认订单流程
  router.push('/checkout')
}
</script>

<style scoped>
.cart-container {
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
.cart-main {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 20px;
}
.cart-main h1 {
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
}
.empty-cart {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
}
.empty-cart p {
  font-size: 18px;
  color: #999;
  margin-bottom: 30px;
}
.empty-cart button {
  background-color: #42b983;
  color: white;
  border: none;
  padding: 12px 30px;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
}
.cart-list {
  background: white;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  overflow: hidden;
}
.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
  gap: 20px;
}
.cart-item:last-child {
  border-bottom: none;
}
.item-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}
.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.item-info {
  flex: 1;
}
.item-info h3 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px 0;
}
.item-spec {
  font-size: 14px;
  color: #999;
  margin: 0 0 10px 0;
}
.item-price {
  font-size: 18px;
  color: #ff5000;
  font-weight: bold;
  margin: 0;
}
.item-quantity {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 140px;
}
.qty-btn {
  width: 28px;
  height: 28px;
  background: #f0f0f0;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 18px;
}
.qty-num {
  min-width: 30px;
  text-align: center;
}
.stock-info {
  font-size: 12px;
  color: #999;
  margin-left: 5px;
}
.item-total {
  font-weight: bold;
  color: #ff5000;
  min-width: 100px;
  text-align: center;
}
.remove-btn {
  background: #ff6b6b;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}
.remove-btn:hover {
  background: #ff5252;
}
.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f9f9f9;
  border-top: 1px solid #eee;
}
.total-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.summary-row {
  display: flex;
  justify-content: flex-end;
  gap: 20px;
  font-size: 16px;
  color: #666;
}
.vip-discount {
  color: #42b983;
  font-weight: bold;
}
.total-price {
  display: flex;
  justify-content: flex-end;
  gap: 20px;
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}
.total-price .price {
  color: #ff5000;
  font-size: 24px;
}
.checkout-btn {
  background-color: #42b983;
  color: white;
  border: none;
  padding: 15px 40px;
  border-radius: 8px;
  font-size: 18px;
  cursor: pointer;
}
.checkout-btn:hover {
  background-color: #3aa876;
}
</style>
