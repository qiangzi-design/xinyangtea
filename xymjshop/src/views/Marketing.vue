<template>
  <div class="marketing-page">
    <!-- 1. 顶部：滚动图片展示 -->
    <div class="banner-section">
      <div class="banner-track">
        <!-- 这里放了三张信阳毛尖的图片，利用CSS实现无缝滚动 -->
        <div class="slide">
          <img src="/images/test5.jpg" alt="信阳毛尖1" />
        </div>
        <div class="slide">
   <img src="/images/test6.jpg" alt="信阳毛尖1" />        </div>
        <div class="slide">
   <img src="/images/test7.jpg" alt="信阳毛尖1" />        </div>
        <!-- 复制一份用于无缝滚动 -->
        <div class="slide">
   <img src="/images/test5.jpg" alt="信阳毛尖1" />        </div>
        <div class="slide">
   <img src="/images/test6.jpg" alt="信阳毛尖1" />        </div>
        <div class="slide">
   <img src="/images/test7.jpg" alt="信阳毛尖1" />        </div>
      </div>
    </div>

    <!-- 2. 底部：优惠券与库存显示 -->
    <div class="coupon-section">
      <h3>🔥 限时优惠券领取</h3>
      
      <div class="coupon-list">
        <!-- 优惠券 1：库存紧张 -->
        <div class="coupon-card warning">
          <div class="coupon-info">
            <div class="price">¥50</div>
            <div class="desc">
              <h4>特级毛尖满减券</h4>
              <p>满500元可用</p>
            </div>
          </div>
          <div class="coupon-stock">
            <span class="stock-num">仅剩 3 张</span>
            <button class="get-btn" disabled>已抢光</button>
          </div>
        </div>

        <!-- 优惠券 2：库存充足 -->
        <div class="coupon-card success">
          <div class="coupon-info">
            <div class="price">¥20</div>
            <div class="desc">
              <h4>新品尝鲜券</h4>
              <p>全场通用</p>
            </div>
          </div>
          <div class="coupon-stock">
            <span class="stock-num">库存充足</span>
            <button class="get-btn">立即领取</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
// 这里将来会放营销相关的逻辑
</script>

<style scoped>
.marketing-page {
  padding: 0; /* 去掉默认padding，让内容撑开 */
  background: #f5f7fa;
  min-height: 100vh;
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

/* --- 1. 滚动图片样式 --- */
.banner-section {
  width: 100%;
  height: 300px;
  overflow: hidden; /* 隐藏超出部分 */
  background: #000;
  position: relative;
}

.banner-track {
  display: flex;
  width: max-content; /* 让内容不自动换行 */
  animation: scroll 15s linear infinite; /* 15秒滚动一次 */
}

.slide {
  width: 800px; /* 图片宽度 */
  height: 300px;
  flex-shrink: 0;
}

.slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.8;
}

/* 滚动动画关键帧 */
@keyframes scroll {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); } /* 移动一半距离（因为我们复制了一份） */
}

/* --- 2. 优惠券区域样式 --- */
.coupon-section {
  padding: 40px;
  max-width: 1000px;
  margin: 0 auto;
}

.coupon-section h3 {
  color: #333;
  margin-bottom: 30px;
  font-size: 24px;
  border-left: 5px solid #ff5000;
  padding-left: 15px;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 优惠券卡片基础样式 */
.coupon-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  border-radius: 12px;
  background: white;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  border: 2px solid #eee;
  transition: all 0.3s;
}

.coupon-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.1);
}

/* 优惠券左侧信息 */
.coupon-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.price {
  color: #ff5000;
  font-size: 36px;
  font-weight: bold;
  font-family: 'Arial', sans-serif;
}
.price::before {
  content: '¥';
  font-size: 20px;
}

.desc h4 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 18px;
}
.desc p {
  margin: 0;
  color: #999;
  font-size: 14px;
}

/* 优惠券右侧操作区 */
.coupon-stock {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.stock-num {
  font-size: 14px;
  font-weight: bold;
  padding: 4px 10px;
  border-radius: 4px;
  background: #f5f5f5;
  color: #666;
}

.get-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

/* --- 状态样式：库存紧张 (红色) --- */
.coupon-card.warning {
  border-color: #ffccc7;
  background: #fff9f9;
}
.coupon-card.warning .stock-num {
  color: #ff4d4f;
  background: #fff1f0;
}
.coupon-card.warning .get-btn {
  background: #d9d9d9;
  color: #fff;
  cursor: not-allowed;
}

/* --- 状态样式：库存充足 (绿色) --- */
.coupon-card.success {
  border-color: #b7eb8f;
  background: #fcffe6;
}
.coupon-card.success .stock-num {
  color: #52c41a;
  background: #f6ffed;
}
.coupon-card.success .get-btn {
  background: #52c41a;
  color: white;
}
.coupon-card.success .get-btn:hover {
  background: #73d13d;
}

/* 手机端适配 */
@media (max-width: 768px) {
  .coupon-card {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  .coupon-info {
    flex-direction: column;
  }
  .coupon-stock {
    align-items: center;
  }
}
</style>