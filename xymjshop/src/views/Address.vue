<template>
  <div class="address-container">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="logo" @click="$router.push('/home')">🍵 信阳毛尖商城</div>
      <div class="back-btn" @click="$router.push('/profile')">← 返回</div>
    </header>

    <main class="address-main">
      <!-- 1. 地址列表区域 -->
      <div v-if="!isEditing" class="address-list">
        <div v-if="addressList.length > 0">
          <div 
            v-for="(addr, index) in addressList" 
            :key="index" 
            class="address-card"
          >
            <div class="card-header">
              <span class="name">{{ addr.name }}</span>
              <span class="phone">{{ addr.phone }}</span>
            </div>
            <div class="card-body">
              <p>{{ addr.address }}</p>
            </div>
            <div class="card-actions">
              <button @click="editAddress(index)" class="btn-edit">修改</button>
              <button @click="deleteAddress(index)" class="btn-delete">删除</button>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state">
          <p>暂无收货地址</p>
        </div>

        <!-- 底部添加按钮 -->
        <button class="add-btn" @click="startAdd">
          + 新增收货地址
        </button>
      </div>

      <!-- 2. 新增/编辑 表单区域 -->
      <div v-else class="address-form">
        <div class="form-item">
          <label>收货人</label>
          <input v-model="formData.name" type="text" placeholder="请输入姓名" />
        </div>
        <div class="form-item">
          <label>手机号</label>
          <input v-model="formData.phone" type="text" placeholder="请输入手机号" />
        </div>
        <div class="form-item">
          <label>详细地址</label>
          <textarea v-model="formData.address" placeholder="请输入详细地址" rows="4"></textarea>
        </div>
        
        <div class="form-actions">
          <button @click="saveAddress" class="btn-save">保存</button>
          <button @click="cancelEdit" class="btn-cancel">取消</button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'

// 模拟数据：实际项目中应从 Pinia Store 或 API 获取
const addressList = ref([
  { name: '张三', phone: '138****1234', address: '河南省信阳市浉河区某某路1号' }
])

// 编辑状态控制
const isEditing = ref(false)
const editingIndex = ref(-1) // -1 表示新增

// 表单数据
const formData = ref({
  name: '',
  phone: '',
  address: ''
})

// 开始新增
const startAdd = () => {
  formData.value = { name: '', phone: '', address: '' }
  editingIndex.value = -1
  isEditing.value = true
}

// 开始编辑
const editAddress = (index) => {
  // 复制数据到表单
  formData.value = { ...addressList.value[index] }
  editingIndex.value = index
  isEditing.value = true
}

// 保存地址
const saveAddress = () => {
  // 简单校验
  if (!formData.value.name || !formData.value.phone || !formData.value.address) {
    alert('请填写完整信息')
    return
  }

  if (editingIndex.value === -1) {
    // 新增
    addressList.value.push({ ...formData.value })
  } else {
    // 修改
    addressList.value[editingIndex.value] = { ...formData.value }
  }
  
  // 返回列表
  isEditing.value = false
}

// 删除地址
const deleteAddress = (index) => {
  if (confirm('确定要删除这个地址吗？')) {
    addressList.value.splice(index, 1)
  }
}

// 取消编辑
const cancelEdit = () => {
  isEditing.value = false
}
</script>

<style scoped>
.address-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  font-family: sans-serif;
}

/* 顶部导航 */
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

/* 主体 */
.address-main {
  max-width: 600px;
  margin: 0 auto;
  padding-bottom: 80px; /* 为底部按钮留空间 */
}

/* 地址列表 */
.address-list {
  padding: 20px;
}

.address-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 15px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  position: relative;
}

.card-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.name {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.phone {
  color: #666;
  font-size: 14px;
}

.card-body p {
  margin: 0;
  color: #333;
  line-height: 1.6;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.btn-edit, .btn-delete {
  background: none;
  border: none;
  font-size: 14px;
  cursor: pointer;
  padding: 5px 10px;
}

.btn-edit {
  color: #42b983;
}

.btn-delete {
  color: #ff4d4f;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: #999;
}

/* 底部悬浮添加按钮 */
.add-btn {
  position: fixed;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  width: 90%;
  max-width: 560px;
  background-color: #42b983;
  color: white;
  border: none;
  padding: 15px;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(66, 185, 131, 0.3);
}

/* 表单样式 */
.address-form {
  background: white;
  padding: 30px;
  margin: 20px;
  border-radius: 8px;
}

.form-item {
  margin-bottom: 20px;
}

.form-item label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: bold;
}

.form-item input,
.form-item textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box; /* 关键：防止padding撑破宽度 */
  outline: none;
}

.form-item input:focus,
.form-item textarea:focus {
  border-color: #42b983;
}

.form-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.btn-save, .btn-cancel {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  cursor: pointer;
}

.btn-save {
  background-color: #42b983;
  color: white;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #666;
}
</style>