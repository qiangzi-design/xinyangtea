<template>
  <div class="register-container">
    <div class="register-box">
      <h2>🍵 会员注册</h2>
      <p class="subtitle">免费注册，立享 <strong>9折</strong> 优惠！</p>
      
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" type="text" placeholder="请输入用户名" required />
        </div>
        
        <div class="form-group">
          <label>手机号</label>
          <input v-model="phone" type="tel" placeholder="请输入手机号" required />
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" placeholder="请输入密码" required />
        </div>

        <div class="form-group">
          <label>
            <input type="checkbox" v-model="isVip" />
            申请成为会员 (免费)
          </label>
        </div>
        
        <button type="submit" class="submit-btn">立即注册</button>
      </form>
      
      <p class="login-link">
        已有账号？<router-link to="/login">去登录</router-link>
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
const phone = ref('')
const password = ref('')
const isVip = ref(true) // 注册后默认成为会员，后端会统一确认

const handleRegister = async () => {
  try {
    // 调用后端注册接口，后端负责密码哈希和用户名唯一校验
    const auth = await userApi.register({
      username: username.value,
      phone: phone.value,
      password: password.value
    })
    userStore.setAuth(auth)
    alert('注册成功！')
    router.push('/home')
  } catch (error) {
    alert(error.message)
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f5f5;
}

.register-box {
  background: white;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  width: 400px;
  text-align: center;
}

.register-box h2 {
  color: #42b983;
  margin-bottom: 10px;
}

.subtitle {
  color: #666;
  margin-bottom: 30px;
}

.subtitle strong {
  color: #ff5000;
  font-size: 18px;
}

.form-group {
  margin-bottom: 20px;
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-size: 14px;
}

.form-group input[type="text"],
.form-group input[type="tel"],
.form-group input[type="password"] {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group input[type="checkbox"] {
  margin-right: 8px;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
  font-weight: bold;
}

.submit-btn:hover {
  background-color: #3aa876;
}

.login-link {
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.login-link a {
  color: #42b983;
  text-decoration: none;
}
</style>
