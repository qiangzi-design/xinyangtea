<template>
  <div class="admin-container">
    <!-- 1. 侧边栏 -->
    <aside class="sidebar">
      <div class="logo">
        <i class="logo-icon">🍵</i> 
        <span class="logo-text">商城后台</span>
      </div>

      <nav class="menu">
        <router-link 
          to="/admin/products" 
          :class="{ active: $route.path.includes('/admin/products') }"
        >
          <i class="menu-icon">📦</i> 商品管理
        </router-link>
        
        <router-link 
          to="/admin/marketing" 
          :class="{ active: $route.path.includes('/admin/marketing') }"
        >
          <i class="menu-icon">📣</i> 营销管理
        </router-link>
        
        <router-link to="/admin/orders" :class="{ active: $route.path.includes('/admin/orders') }">
          <i class="menu-icon">📝</i> 订单管理
        </router-link>
        
        <div class="logout" @click="logout">
          <i class="menu-icon">🚪</i> 退出登录
        </div>
      </nav>

      <!-- 新增：返回商城按钮，放在侧边栏底部 -->
      <div class="back-to-mall" @click="goBack">
        <i class="menu-icon">↩️</i> 返回商城
      </div>
    </aside>

    <!-- 2. 主内容区 -->
    <main class="main-content">
      <!-- 路由内容会在这里显示 -->
      <router-view></router-view>
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const logout = () => {
  userStore.logout()
  router.push('/login')
}

// 新增：返回商城的方法
const goBack = () => {
  window.location.href = '/' // 直接跳转到前台首页
}
</script>

<style scoped>
/* 整体布局 */
.admin-container { 
  display: flex; 
  min-height: 100vh; 
  background-color: #f0f2f5; 
}

/* --- 左侧侧边栏样式 --- */
.sidebar { 
  width: 240px; 
  background: #001529; 
  color: white; 
  display: flex; 
  flex-direction: column; 
  position: relative; /* 为了绝对定位底部的按钮做准备 */
  box-shadow: 2px 0 8px rgba(0,0,0,0.15);
}

/* Logo 区域美化 */
.logo { 
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px; 
  font-weight: 600; 
  border-bottom: 1px solid #002140; 
  background: #002140;
  letter-spacing: 1px;
}
.logo-icon { margin-right: 8px; }

/* 菜单区域 */
.menu { 
  flex: 1; 
  padding: 24px 0; 
  display: flex;
  flex-direction: column;
  gap: 4px; /* 菜单项之间的间距 */
}

.menu a, .logout { 
  display: flex;
  align-items: center;
  padding: 12px 24px; 
  color: rgba(255,255,255,0.65); 
  text-decoration: none; 
  transition: all 0.3s; 
  font-size: 15px;
  cursor: pointer;
  border-right: 3px solid transparent; /* 用于高亮时的指示条 */
}

.menu a:hover, .logout:hover { 
  color: white; 
  background: rgba(255,255,255,0.04); 
  padding-left: 28px; /* 悬停时微微右移 */
}

/* 激活状态样式 */
.menu a.active { 
  color: #fff; 
  background: #1890ff; 
  font-weight: 500;
  border-right-color: #fff;
}

/* 图标统一间距 */
.menu-icon { margin-right: 10px; }

/* 退出登录分割线 */
.logout { 
  margin-top: 20px;
  border-top: 1px solid #002140; 
  padding-top: 20px;
}

/* --- 新增：返回商城按钮样式 --- */
.back-to-mall {
  position: absolute;
  bottom: 0;
  width: 80%;
  padding: 15px 24px;
  background: #000c17; /* 比侧边栏更深一点的颜色 */
  color: rgba(255,255,255,0.85);
  cursor: pointer;
  text-align: center;
  font-size: 14px;
  border-top: 1px solid #002140;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-to-mall:hover {
  background: #1890ff;
  color: white;
}

/* --- 右侧主内容区美化 --- */
.main-content { 
  flex: 1; 
  padding: 32px; 
  overflow-y: auto; 
  /* 增加一点背景色，让卡片浮起来的感觉更明显 */
  background-color: #f0f2f5;
}
</style>
