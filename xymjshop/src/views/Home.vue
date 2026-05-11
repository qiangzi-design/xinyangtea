<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="logo">🍵 信阳毛尖商城</div>

      <div class="user-actions">
        <span class="welcome-text">欢迎光临</span>
        <button @click="goToOrder" class="order-btn">我的订单</button>
        <div class="cart-icon" @click="$router.push('/cart')">
          🛒
          <span class="cart-badge">{{ cartStore.cartCount }}</span>
        </div>
        <button @click="handleLogout" class="logout-btn">退出</button>
        <button @click="$router.push('/profile')" class="profile-btn">个人中心</button>
        <div v-if="userStore.userInfo" class="user-avatar" @click="$router.push('/profile')">
          <img :src="userStore.userInfo.avatar" alt="Avatar" class="avatar-img" />
          <span class="avatar-name">{{ userStore.userInfo.username }}</span>
        </div>
      </div>
    </header>

    <div class="main-content">
      <aside class="sidebar">
        <div class="filter-section">
          <h3>茶叶等级</h3>
          <ul>
            <li v-for="grade in grades" :key="grade" :class="{ active: selectedGrade === grade }" @click="filterByGrade(grade)">{{ grade }}</li>
            <li :class="{ active: selectedGrade === '全部' }" @click="filterByGrade('全部')">全部等级</li>
          </ul>
        </div>
        <div class="filter-section">
          <h3>采摘季节</h3>
          <ul>
            <li v-for="season in seasons" :key="season" :class="{ active: selectedSeason === season }" @click="filterBySeason(season)">{{ season }}</li>
            <li :class="{ active: selectedSeason === '全部' }" @click="filterBySeason('全部')">全部季节</li>
          </ul>
        </div>
      </aside>

      <main class="product-area">
        <div class="search-bar">
          <input v-model="searchQuery" type="text" placeholder="搜索茶叶名称..." class="search-input" />
          <button @click="clearSearch" class="clear-btn">清空</button>
        </div>
        <div class="sort-bar">
          <span>共找到 {{ filteredProducts.length }} 款好茶</span>
          <select v-model="sortOrder" @change="sortProducts">
            <option value="default">综合排序</option>
            <option value="priceAsc">价格从低到高</option>
            <option value="priceDesc">价格从高到低</option>
          </select>
        </div>
        <div class="product-grid">
          <div v-for="product in filteredProducts" :key="product.id" class="product-card" @click="$router.push('/product/' + product.id)">
            <div class="card-image">
              <img :src="product.image" :alt="product.name" />
              <div class="tags">
                <span class="tag-grade">{{ product.grade }}</span>
                <span class="tag-season">{{ product.season }}</span>
              </div>
            </div>
            <div class="card-info">
              <h3 class="product-title">{{ product.name }}</h3>
              <p class="product-desc">{{ product.description }}</p>
              <div class="product-meta">
                <div class="price-box">
                  <span class="symbol">¥</span>
                  <span class="price">{{ product.price }}</span>
                </div>
                <button class="add-cart-btn" @click.stop="addToCart(product)">加入购物车</button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'
import { productApi } from '../api/product'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const products = ref([])

const grades = ['特级', '一级', '二级', '珍品']
const seasons = ['明前', '雨前', '春尾']
const selectedGrade = ref('全部')
const selectedSeason = ref('全部')
const searchQuery = ref('')
const sortOrder = ref('default')

const filteredProducts = computed(() => {
  let result = products.value
  if (searchQuery.value) {
    result = result.filter(p => p.name.toLowerCase().includes(searchQuery.value.toLowerCase()))
  }
  if (selectedGrade.value !== '全部') {
    result = result.filter(p => p.grade === selectedGrade.value)
  }
  if (selectedSeason.value !== '全部') {
    result = result.filter(p => p.season === selectedSeason.value)
  }
  const sortedResult = [...result]
  if (sortOrder.value === 'priceAsc') {
    sortedResult.sort((a, b) => a.price - b.price)
  } else if (sortOrder.value === 'priceDesc') {
    sortedResult.sort((a, b) => b.price - a.price)
  }
  return sortedResult
})

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
const clearSearch = () => {
  searchQuery.value = ''
}
const filterByGrade = (grade) => {
  selectedGrade.value = grade
}
const filterBySeason = (season) => {
  selectedSeason.value = season
}
const sortProducts = () => {}
const addToCart = (product) => {
  // 商品数据来自后端，加入购物车时保留库存快照
  cartStore.addToCart(product)
}
const goToOrder = () => {
  router.push('/order')
}

onMounted(async () => {
  try {
    products.value = await productApi.list()
  } catch (error) {
    alert(error.message)
  }
})
</script>

<style scoped>
/* 原有样式保持不变（此处省略重复样式，实际使用时请保留原有样式） */
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}
.header {
  background-color: #42b983;
  color: white;
  padding: 15px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}
.logo {
  font-size: 24px;
  font-weight: bold;
}
.user-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}
.order-btn {
  background-color: #389e0d;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}
.order-btn:hover {
  background-color: #237804;
}
.cart-icon {
  position: relative;
  font-size: 24px;
  margin-right: 15px;
  cursor: pointer;
}
.cart-badge {
  position: absolute;
  top: -8px;
  right: -10px;
  background-color: #ff5000;
  color: white;
  font-size: 12px;
  font-weight: bold;
  border-radius: 50%;
  padding: 2px 6px;
  min-width: 18px;
  text-align: center;
  border: 1px solid white;
}
.logout-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 5px 15px;
  border-radius: 4px;
  cursor: pointer;
}
.logout-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}
.profile-btn {
  background-color: #ff9800;
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  margin-left: 10px;
}
.main-content {
  display: flex;
  max-width: 1200px;
  margin: 20px auto;
  gap: 20px;
  padding: 0 20px;
}
.sidebar {
  width: 220px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  height: fit-content;
}
.filter-section {
  margin-bottom: 25px;
}
.filter-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
  border-bottom: 2px solid #42b983;
  padding-bottom: 5px;
  display: inline-block;
}
.filter-section ul {
  list-style: none;
  padding: 0;
}
.filter-section ul li {
  padding: 6px 0;
  cursor: pointer;
  color: #666;
  font-size: 14px;
  transition: color 0.2s;
}
.filter-section ul li:hover {
  color: #42b983;
}
.filter-section ul li.active {
  color: #42b983;
  font-weight: bold;
}
.product-area {
  flex: 1;
}
.search-bar {
  background: white;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.search-input {
  flex: 1;
  padding: 12px 15px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
}
.search-input:focus {
  border-color: #42b983;
  box-shadow: 0 0 5px rgba(66, 185, 131, 0.3);
}
.clear-btn {
  padding: 12px 20px;
  background: #f5f5f5;
  color: #666;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}
.clear-btn:hover {
  background: #e0e0e0;
}
.sort-bar {
  background: white;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.sort-bar select {
  padding: 5px 10px;
  border-radius: 4px;
  border: 1px solid #ddd;
}
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}
.product-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  cursor: pointer;
}
.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}
.card-image {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
}
.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}
.product-card:hover .card-image img {
  transform: scale(1.1);
}
.tags {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  gap: 5px;
}
.tag-grade,
.tag-season {
  background: rgba(66, 185, 131, 0.9);
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
}
.card-info {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}
.product-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #333;
}
.product-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 15px;
  line-height: 1.5;
  flex: 1;
}
.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}
.price-box {
  color: #ff5000;
  font-weight: bold;
  font-size: 18px;
}
.price-box .symbol {
  font-size: 12px;
}
.add-cart-btn {
  background-color: #42b983;
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}
.add-cart-btn:hover {
  background-color: #3aa876;
}
.user-avatar {
  display: flex;
  align-items: center;
  cursor: pointer;
  border-left: 1px solid rgba(255, 255, 255, 0.3);
  padding-left: 15px;
  margin-left: 10px;
}
.avatar-img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid white;
}
.avatar-name {
  color: white;
  font-size: 14px;
  margin-left: 6px;
  font-weight: 500;
}
</style>
