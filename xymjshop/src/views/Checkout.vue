<template>
  <div class="checkout-container">
    <header class="header">
      <div class="logo" @click="$router.push('/home')">🍵 信阳毛尖商城</div>
      <div class="back-btn" @click="$router.push('/cart')">← 返回购物车</div>
    </header>

    <main class="checkout-main">
      <h1>确认订单</h1>

      <div class="checkout-content">
        <div class="order-section">
          <!-- 收货地址（可填写/修改） -->
          <div class="address-card">
            <h3>收货地址</h3>
            <div class="address-form">
              <input type="text" v-model="address.recipient" placeholder="收货人姓名" />
              <input type="tel" v-model="address.phone" placeholder="手机号码" />
              <textarea v-model="address.detail" placeholder="详细地址" rows="2"></textarea>
            </div>
          </div>

          <!-- 商品列表 -->
          <div class="goods-list">
            <h3>商品信息</h3>
            <div v-for="item in cartStore.cartItems" :key="item.id" class="goods-item">
              <div class="goods-info">
                <span class="name">{{ item.name }}</span>
                <span class="spec">x{{ item.quantity }}</span>
              </div>
              <span class="price">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>
          </div>
        </div>

        <!-- 右侧结算栏 -->
        <div class="summary-section">
          <div class="summary-row">
            <span>商品总额</span>
            <span>¥{{ originalPrice.toFixed(2) }}</span>
          </div>
          <div v-if="isVip" class="vip-discount">
            <span>会员优惠 (9折)</span>
            <span class="discount-text">-¥{{ (originalPrice * 0.1).toFixed(2) }}</span>
          </div>
          <div class="summary-row">
            <span>运费</span>
            <span>¥0.00</span>
          </div>
          <div class="summary-total">
            <span>实付款</span>
            <span class="price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <button class="pay-btn" @click="showPayment = true">立即支付</button>
        </div>
      </div>
    </main>

    <!-- 支付密码弹窗 -->
    <div v-if="showPayment" class="payment-modal">
      <div class="modal-content">
        <h2>支付宝支付</h2>
        <p class="pay-amount">需支付：¥{{ totalPrice.toFixed(2) }}</p>
        <div class="password-input">
          <input type="password" placeholder="请输入支付密码" v-model="password" />
        </div>
        <div class="modal-actions">
          <button class="cancel-btn" @click="showPayment = false">取消</button>
          <button class="confirm-btn" @click="handlePay">确认支付</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { useOrderStore } from '../stores/order'
import { orderApi } from '../api/order'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const orderStore = useOrderStore()

const showPayment = ref(false)
const password = ref('')

// 收货地址表单，初始值可以取自用户已保存的信息（如果有）
const address = ref({
  recipient: userStore.userInfo?.realName || '',
  phone: userStore.userInfo?.phone || '',
  detail: userStore.userInfo?.address || ''
})

const originalPrice = computed(() => {
  return cartStore.cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0)
})
const totalPrice = computed(() => cartStore.totalPrice)
const isVip = computed(() => userStore.isVip)

const handlePay = async () => {
  // 验证支付密码
  if (!password.value) {
    alert('请输入支付密码')
    return
  }
  // 验证收货地址
  if (!address.value.recipient || !address.value.phone || !address.value.detail) {
    alert('请填写完整的收货地址')
    return
  }

  try {
    // 后端只接收商品ID和数量，价格、会员折扣和库存扣减都在后端完成
    const createdOrder = await orderApi.create({
      recipient: address.value.recipient,
      phone: address.value.phone,
      address: address.value.detail,
      items: cartStore.cartItems.map(item => ({
        productId: item.id,
        quantity: item.quantity
      }))
    })

    orderStore.createOrder(createdOrder)
    cartStore.clearCart()

    // 跳转到订单成功页（显示后端订单结果）
    router.push('/order-success')
  } catch (error) {
    alert(error.message)
  }
}
</script>

<style scoped>
.checkout-container {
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
.checkout-main {
  max-width: 1000px;
  margin: 40px auto;
  padding: 0 20px;
}
.checkout-main h1 {
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
}
.checkout-content {
  display: flex;
  gap: 30px;
}
.order-section {
  flex: 2;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.address-card, .goods-list {
  background: white;
  padding: 20px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.address-card h3, .goods-list h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 15px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}
.address-form input,
.address-form textarea {
  width: 100%;
  padding: 8px 12px;
  margin-bottom: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}
.goods-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.goods-item:last-child {
  border-bottom: none;
}
.goods-info {
  display: flex;
  gap: 10px;
  font-size: 14px;
  color: #333;
}
.goods-info .spec {
  color: #999;
}
.price {
  font-weight: bold;
  color: #333;
}
.summary-section {
  flex: 1;
  background: white;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  height: fit-content;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 14px;
  color: #666;
}
.vip-discount {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 14px;
  color: #42b983;
  font-weight: bold;
}
.discount-text {
  color: #ff5000;
}
.summary-total {
  display: flex;
  justify-content: space-between;
  margin: 20px 0;
  padding-top: 20px;
  border-top: 1px solid #eee;
  font-size: 18px;
  color: #333;
  font-weight: bold;
}
.summary-total .price {
  color: #ff5000;
  font-size: 24px;
}
.pay-btn {
  width: 100%;
  background-color: #ff5000;
  color: white;
  border: none;
  padding: 15px;
  border-radius: 8px;
  font-size: 18px;
  cursor: pointer;
  font-weight: bold;
}
.pay-btn:hover {
  background-color: #e04800;
}
.payment-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}
.modal-content {
  background: white;
  padding: 40px;
  border-radius: 12px;
  text-align: center;
  width: 360px;
}
.modal-content h2 {
  margin: 0 0 20px 0;
  color: #333;
}
.pay-amount {
  font-size: 20px;
  color: #ff5000;
  font-weight: bold;
  margin-bottom: 30px;
}
.password-input input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 16px;
  box-sizing: border-box;
  margin-bottom: 30px;
}
.modal-actions {
  display: flex;
  gap: 15px;
}
.cancel-btn, .confirm-btn {
  flex: 1;
  padding: 12px;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  border: none;
}
.cancel-btn {
  background: #f5f5f5;
  color: #666;
}
.confirm-btn {
  background: #42b983;
  color: white;
}
</style>
