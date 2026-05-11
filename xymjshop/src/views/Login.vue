<template>
  <div class="login-container">
    <div class="login-box">
      <h2>🍵 欢迎回来</h2>
      <p class="subtitle">信阳毛尖商城 - 专注高品质绿茶</p>
      
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" type="text" placeholder="请输入用户名" required />
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" placeholder="请输入密码" required />
        </div>
        
        <button type="submit" class="submit-btn">立即登录</button>
      </form>
      
      <!-- ⬇️ 新增：管理员入口 -->
      <div class="admin-entry">
        <router-link to="/admin">管理员入口</router-link>
      </div>

      <p class="register-link">
        还没有账号？<router-link to="/register">免费注册会员</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { userApi } from '../api/user'

const router = useRouter()
const userStore = useUserStore()

const username = ref('')
const password = ref('')

const handleLogin = async () => {
  try {
    // 调用后端登录接口，成功后保存 token 和用户信息
    const auth = await userApi.login({
      username: username.value,
      password: password.value
    })
    userStore.setAuth(auth)
    router.push(auth.user.role === 'ADMIN' ? '/admin/products' : '/home')
  } catch (error) {
    alert(error.message)
  }
}
</script>

<style scoped>
/* 1. 整体容器：加入背景图 */
.login-container {
  min-height: 100vh;
  display: flex;
  /* 关键修改：让内容靠右对齐 */
  justify-content: flex-end; 
  align-items: center;
  /* 背景图片设置 */
  background: url('/images/test8.jpg') no-repeat center center;
  background-size: cover;
  /* 增加一个半透明黑色遮罩，让背景图暗一点，突显登录框 */
  box-shadow: inset 0 0 0 2000px rgba(0, 0, 0, 0.4);
}

/* 2. 登录框：毛玻璃磨砂效果 */
.login-box {
  background: rgba(255, 255, 255, 0.9); /* 半透明白色背景 */
  backdrop-filter: blur(10px); /* 磨砂模糊效果 */
  -webkit-backdrop-filter: blur(10px); /* 兼容 Safari */
  /* 🔽 修改：宽度从 420px 减小到 360px (约缩小15%) */
  width: 360px;
  /* 🔽 修改：内边距从 50px 40px 减小到 40px 30px */
  padding: 40px 30px;
  border-radius: 16px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.3); /* 更柔和的阴影 */
  /* 关键修改：增加左边距，让卡片不要太贴屏幕边缘 */
  margin-right: 10%; 
  text-align: center;
  border: 1px solid rgba(255, 255, 255, 0.5); /* 细微的边框 */
  animation: slideInRight 0.6s ease-out; /* 进场动画：从右边滑入 */
}

/* 进场动画关键帧 */
@keyframes slideInRight {
  from { opacity: 0; transform: translateX(50px); }
  to { opacity: 1; transform: translateX(0); }
}

.login-box h2 {
  color: #333;
  margin-bottom: 10px;
  /* 🔽 修改：标题字号稍微调小 */
  font-size: 24px;
  font-weight: 600;
  letter-spacing: 1px;
}

.subtitle {
  color: #666;
  margin-bottom: 30px;
  font-size: 13px;
  letter-spacing: 0.5px;
}

.form-group {
  margin-bottom: 18px;
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  color: #333;
  font-size: 13px;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  /* 🔽 修改：输入框内边距稍微减小 */
  padding: 12px 14px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fff;
}

/* 输入框聚焦效果 */
.form-group input:focus {
  outline: none;
  border-color: #42b983;
  box-shadow: 0 0 0 3px rgba(66, 185, 131, 0.1);
}

.submit-btn {
  width: 100%;
  /* 🔽 修改：按钮内边距稍微减小 */
  padding: 12px;
  background: linear-gradient(135deg, #42b983 0%, #3aa876 100%); /* 渐变按钮 */
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  cursor: pointer;
  font-weight: bold;
  transition: transform 0.2s, box-shadow 0.2s;
  margin-top: 10px;
}

.submit-btn:hover {
  transform: translateY(-2px); /* 悬停上浮 */
  box-shadow: 0 5px 15px rgba(66, 185, 131, 0.4);
}

.submit-btn:active {
  transform: translateY(0);
}

/* ⬇️ 管理员入口样式优化 */
.admin-entry {
  margin-top: 18px;
  text-align: center;
  height: 20px; /* 占位防止抖动 */
}

.admin-entry a {
  color: #888;
  font-size: 12px;
  text-decoration: none;
  transition: color 0.3s;
}

.admin-entry a:hover {
  color: #42b983;
}

.register-link {
  margin-top: 20px;
  font-size: 13px;
  color: #666;
  text-align: center;
}

.register-link a {
  color: #42b983;
  text-decoration: none;
  font-weight: bold;
}

.register-link a:hover {
  text-decoration: underline;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .login-container {
    justify-content: center; /* 手机上还是居中比较好 */
    background: #f5f5f5; /* 手机上为了清晰，去掉背景图，改用纯色 */
  }
  .login-box {
    width: 90%;
    margin-right: 0; /* 手机上取消右边距 */
    padding: 40px 25px;
  }
}
</style>
