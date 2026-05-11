<template>
  <div class="detail-container">
    <header class="header">
      <div class="logo" @click="$router.push('/home')">🍵 信阳毛尖商城</div>
      <div class="back-btn" @click="$router.push('/home')">← 返回列表</div>
    </header>

    <main class="product-detail" v-if="product">
      <div class="detail-image">
        <img :src="product.image" :alt="product.name" />
      </div>
      <div class="detail-info">
        <h1 class="product-name">{{ product.name }}</h1>
        <div class="product-price">¥{{ product.price }}</div>
        <!-- 新增：库存显示 -->
        <div class="product-stock">
          库存：<span :class="{ 'low-stock': product.stock < 10 }">{{ product.stock }}</span> 件
        </div>
        <div class="product-specs">
          <div class="spec-row"><span class="label">等级：</span><span class="value">{{ product.grade }}</span></div>
          <div class="spec-row"><span class="label">采摘季节：</span><span class="value">{{ product.season }}</span></div>
          <div class="spec-row"><span class="label">库存：</span><span class="value">{{ product.stock }} 件</span></div>
        </div>
        <div class="product-desc">
          <h3>商品介绍</h3>
          <p>{{ product.description }}</p>
        </div>
        <div class="action-buttons">
          <button class="add-cart-btn" @click="addToCart(product)">加入购物车</button>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import { useCartStore } from '../stores/cart'
import { productApi } from '../api/product'

export default {
  data() {
    return {
      product: null,
      cartStore: useCartStore()
    }
  },
  async created() {
    try {
      // 商品详情从后端读取，避免和首页商品数据不一致
      const id = parseInt(this.$route.params.id)
      this.product = await productApi.detail(id)
    } catch (error) {
      alert(error.message)
      this.$router.push('/home')
    }
  },
  methods: {
    addToCart(product) {
      if (product.stock <= 0) {
        alert('库存不足，无法添加')
        return
      }
      this.cartStore.addToCart(product)
      alert(`已将 "${product.name}" 加入购物车！`)
    }
  }
}
</script>

<style scoped>
.detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}
.header {
  background-color: #2E8B57;
  color: white;
  padding: 15px 30px;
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
.product-detail {
  max-width: 1000px;
  margin: 40px auto;
  background: white;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.05);
  display: flex;
  gap: 50px;
}
.detail-image {
  flex: 1;
}
.detail-image img {
  width: 100%;
  border-radius: 8px;
}
.detail-info {
  flex: 1;
}
.product-name {
  font-size: 28px;
  color: #333;
  margin: 0 0 20px 0;
}
.product-price {
  font-size: 32px;
  color: #ff6b6b;
  font-weight: bold;
  margin-bottom: 20px;
}
.product-stock {
  font-size: 16px;
  margin-bottom: 20px;
  color: #666;
}
.low-stock {
  color: #ff6b6b;
  font-weight: bold;
}
.product-specs {
  margin-bottom: 30px;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
}
.spec-row {
  display: flex;
  margin-bottom: 10px;
  font-size: 16px;
}
.label {
  color: #666;
  width: 100px;
}
.value {
  color: #333;
  font-weight: 500;
}
.product-desc {
  margin-bottom: 40px;
  line-height: 1.8;
  color: #666;
}
.product-desc h3 {
  color: #333;
  margin-bottom: 15px;
}
.action-buttons {
  display: flex;
  gap: 20px;
}
.add-cart-btn {
  flex: 1;
  padding: 15px;
  font-size: 16px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  background-color: #2E8B57;
  color: white;
}
.add-cart-btn:hover {
  background-color: #257046;
}
</style>
