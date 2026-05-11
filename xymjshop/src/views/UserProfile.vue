<template>
  <div class="profile-container">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="logo">🍵 信阳毛尖商城</div>
      
      <!-- ✅ 新增：返回主页按钮 -->
      <button @click="$router.push('/home')" class="back-btn">
        ← 返回商城
      </button>
    </header>

    <!-- 个人中心主体 -->
    <main class="profile-main">
      <div class="user-card">
        <div class="avatar-section">
          <!-- 如果没头像就显示默认图标 -->
          <img 
            v-if="userStore.userInfo?.avatar" 
            :src="userStore.userInfo.avatar" 
            class="avatar"
          />
          <div v-else class="avatar-placeholder">👤</div>
        </div>
        
        <div class="user-info">
     <h2>{{ userStore.userInfo?.username || '游客用户' }}</h2>
          <p class="user-id">ID: {{ userStore.userInfo?.id || '未登录' }}</p>
        </div>
      </div>

      <!-- 功能菜单 -->
      <div class="menu-list">
        <div class="menu-item" @click="$router.push('/order')">
          <span>📦</span>
          <span>我的订单</span>
          <span class="arrow">→</span>
        </div>
        <div class="menu-item" @click="$router.push('/address')">
          <span>📍</span>
          <span>收货地址</span>
          <span class="arrow">→</span>
        </div>
        <div class="menu-item" @click="$router.push('/coupon')">
          <span>🎫</span>
          <span>优惠券</span>
          <span class="arrow">→</span>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航 */
.header {
  background-color: #42b983;
  padding: 15px 40px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: white;
}

.logo {
  font-size: 24px;
  font-weight: bold;
}

/* ✅ 返回按钮样式 */
.back-btn {
  background-color: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.back-btn:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

/* 主体内容 */
.profile-main {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}

/* 用户卡片 */
.user-card {
  background: white;
  border-radius: 8px;
  padding: 30px;
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
}

.user-info h2 {
  margin: 0 0 5px 0;
  color: #333;
}

.user-id {
  margin: 0;
  color: #999;
  font-size: 14px;
}

/* 菜单列表 */
.menu-list {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:hover {
  background-color: #f9f9f9;
}

.menu-item span:first-child {
  font-size: 20px;
  margin-right: 15px;
}

.menu-item span:nth-child(2) {
  flex: 1;
  font-size: 16px;
  color: #333;
}

.arrow {
  color: #ccc;
}
</style>