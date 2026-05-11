<template>
  <!-- 1. 移除顶部 Header -->
  <!-- 原来的 <header class="header"> ... </header> 已被删除 -->

  <main class="main-content">
    
    <!-- 2. 优化后的标题栏：卡片悬浮效果 -->
    <div class="admin-header-card">
      <div class="header-left">
        <h2 class="page-title">商品管理</h2>
        <div class="page-desc">管理您的商品库存与信息</div>
      </div>
      <button class="add-btn" @click="openModal()">
        <i class="btn-icon">+</i> 新增商品
      </button>
    </div>

    <!-- 🔍 筛选分类栏：增加间距和圆角 -->
    <div class="filter-bar">
      <div class="filter-item">
        <span>等级筛选：</span>
        <select v-model="filterGrade">
          <option value="">全部等级</option>
          <option value="特级">特级</option>
          <option value="一级">一级</option>
          <option value="二级">二级</option>
          <option value="珍品">珍品</option>
        </select>
      </div>
      <div class="filter-item">
        <span>季节筛选：</span>
        <select v-model="filterSeason">
          <option value="">全部季节</option>
          <option value="明前">明前</option>
          <option value="雨前">雨前</option>
          <option value="春尾">春尾</option>
        </select>
      </div>
    </div>

    <!-- 商品表格 -->
    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>图片</th>
            <th>名称</th>
            <th>等级</th>
            <th>季节</th>
            <th>价格</th>
            <th>库存</th>
            <th>描述</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="product in filteredProducts" :key="product.id">
            <td><img :src="product.image || '/images/test1.jpg'" class="product-img" /></td>
            <td class="name-cell">{{ product.name }}</td>
            <td>
              <span class="tag grade-tag">{{ product.grade }}</span>
            </td>
            <td>{{ product.season }}</td>
            <td class="price">¥{{ product.price }}</td>
            <td>{{ product.stock }}</td>
            <td class="desc">{{ product.description }}</td>
            <td class="actions">
              <button class="edit-btn" @click="openModal(product)">编辑</button>
              <button class="delete-btn" @click="deleteProduct(product.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="filteredProducts.length === 0" class="empty-tip"> 
        暂无商品数据
      </div>
    </div>
  </main>

  <!-- 弹窗 -->
  <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
    <div class="modal">
      <h3>{{ isEdit ? '编辑商品' : '新增商品' }}</h3>
      <div class="form-group">
        <label>商品名称</label>
        <input v-model="form.name" type="text" placeholder="请输入名称" />
      </div>
      <div class="form-row">
        <div class="form-group">
          <label>价格</label>
          <input v-model.number="form.price" type="number" placeholder="0" />
        </div>
        <div class="form-group">
          <label>库存</label>
          <input v-model.number="form.stock" type="number" placeholder="0" />
        </div>
        <div class="form-group">
          <label>等级</label>
          <select v-model="form.grade">
            <option value="特级">特级</option>
            <option value="一级">一级</option>
            <option value="二级">二级</option>
            <option value="珍品">珍品</option>
          </select>
        </div>
        <div class="form-group">
          <label>季节</label>
          <select v-model="form.season">
            <option value="明前">明前</option>
            <option value="雨前">雨前</option>
            <option value="春尾">春尾</option>
          </select>
        </div>
      </div>
      <div class="form-group">
        <label>商品描述</label>
        <textarea v-model="form.description" rows="3" placeholder="请输入描述"></textarea>
      </div>
      <div class="form-group">
        <label>商品图片</label>
        <input type="file" @change="onFileChange" accept="image/*" />
        <div v-if="selectedFile" style="font-size: 12px; color: #42b983; margin-top: 5px;"> 
          已选择: {{ selectedFile.name }} 
        </div>
      </div>
      <div class="modal-actions">
        <button class="cancel-btn" @click="showModal = false">取消</button>
        <button class="save-btn" @click="saveProduct">保存</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { productApi } from '../api/product'

const products = ref([])

const showModal = ref(false)
const isEdit = ref(false)
const selectedFile = ref(null)

// 🔍 1. 定义筛选变量
const filterGrade = ref('')
const filterSeason = ref('')

// 表单数据
const form = reactive({
  id: null,
  name: '',
  price: 0,
  stock: 0,
  grade: '特级',
  season: '明前',
  description: '',
  image: ''
})

// 🔍 2. 核心逻辑：计算属性，根据下拉框的值自动过滤列表
const filteredProducts = computed(() => {
  return products.value.filter(item => {
    // 如果筛选框没选（为空），则返回 true（显示所有）
    // 如果选了，则判断是否相等
    const matchGrade = filterGrade.value ? item.grade === filterGrade.value : true
    const matchSeason = filterSeason.value ? item.season === filterSeason.value : true
    return matchGrade && matchSeason
  })
})

const onFileChange = (event) => {
  selectedFile.value = event.target.files[0]
}

const fetchProducts = async () => {
  try {
    // 后台商品列表直接读取后端真实数据
    products.value = await productApi.list()
  } catch (error) {
    alert(error.message)
  }
}

const saveProduct = async () => {
  if (!form.name || !form.price || form.stock < 0) {
    alert('请填写必填项')
    return
  }
  try {
    let imageUrl = form.image
    if (selectedFile.value) {
      imageUrl = await productApi.upload(selectedFile.value)
    }
    const productData = {
      name: form.name,
      price: form.price,
      stock: form.stock,
      grade: form.grade,
      season: form.season,
      description: form.description,
      image: imageUrl
    }
    if (isEdit.value) {
      await productApi.update(form.id, productData)
      alert('更新成功！')
    } else {
      await productApi.create(productData)
      alert('新增成功！')
    }
    showModal.value = false
    selectedFile.value = null
    fetchProducts()
  } catch (error) {
    alert(error.message)
  }
}

const deleteProduct = async (id) => {
  if (!confirm('确定要删除这个商品吗？')) return
  try {
    await productApi.remove(id)
    alert('删除成功！')
    fetchProducts()
  } catch (error) {
    alert(error.message)
  }
}

const openModal = (product = null) => {
  if (product) {
    isEdit.value = true
    Object.assign(form, product)
  } else {
    isEdit.value = false
    Object.assign(form, { id: null, name: '', price: 0, stock: 0, grade: '特级', season: '明前', description: '', image: '' })
  }
  selectedFile.value = null
  showModal.value = true
}

onMounted(() => {
  fetchProducts()
})
</script>

<style scoped>
/* 1. 移除 .admin-container 和 .header 样式 */
/* 原来的 .admin-container 和 .header 样式已删除，由 Admin.vue 统一管理 */

/* 2. 优化主内容区样式 */
.main-content {
  /* 移除了原来的 padding，改用卡片内边距 */
  padding: 20px 0; 
  max-width: 1400px;
  margin: 0 auto;
}

/* 3. 新增：卡片式标题栏 */
.admin-header-card {
  background: white;
  padding: 24px 32px;
  margin: 0 20px 20px 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-left: 4px solid #42b983; /* 左侧装饰条 */
}
.header-left {
  flex: 1;
}
.page-title {
  margin: 0;
  font-size: 22px;
  color: #333;
  font-weight: 600;
}
.page-desc {
  margin-top: 4px;
  font-size: 13px;
  color: #999;
}
.add-btn {
  background: linear-gradient(to right, #42b983, #3aa876);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  box-shadow: 0 2px 6px rgba(66, 185, 131, 0.3);
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
}
.add-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(66,185,131, 0.4);
}
.btn-icon {
  font-weight: bold;
}

/* 筛选栏样式：微调 */
.filter-bar {
  background: white;
  padding: 15px 20px;
  margin: 0 20px 20px 20px;
  border-radius: 10px;
  display: flex;
  gap: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  align-items: center;
  border: 1px solid #f0f0f0;
}
.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #333;
}
.filter-item select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  outline: none;
  cursor: pointer;
  min-width: 120px;
  font-size: 14px;
  transition: all 0.2s;
}
.filter-item select:hover {
  border-color: #42b983;
  box-shadow: 0 0 0 2px rgba(66,185,131,0.1);
}

/* 表格容器：增加圆角和外边距 */
.table-container {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.05);
  margin: 0 20px;
  border: 1px solid #f0f0f0;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th, td {
  padding: 18px 15px;
  text-align: left;
  border-bottom: 1px solid #f5f5f5;
}
th {
  background: #f9fafb;
  color: #333;
  font-weight: 600;
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 图片样式优化 */
.product-img {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #eee;
}

/* 等级标签样式 */
.tag {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}
.grade-tag {
  background: #e6f7ff;
  color: #1890ff;
  border: 1px solid #91d5ff;
}
.price {
  color: #ff5000;
  font-weight: bold;
  font-size: 15px;
}
.desc {
  color: #666;
  font-size: 13px;
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 操作按钮组 */
.actions {
  display: flex;
  gap: 8px;
}
.edit-btn, .delete-btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
}
.edit-btn {
  background: #fff7e6;
  color: #fa8c16;
}
.edit-btn:hover {
  background: #fff1b8;
}
.delete-btn {
  background: #fff1f0;
  color: #ff4d4f;
}
.delete-btn:hover {
  background: #ffd7d9;
}

.empty-tip {
  text-align: center;
  padding: 60px;
  color: #999;
  font-size: 15px;
}

/* 弹窗样式保持不变（或微调） */
.modal-overlay {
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
.modal {
  background: white;
  padding: 30px;
  border-radius: 12px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
}
.modal h3 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #333;
  font-size: 22px;
  border-left: 4px solid #42b983;
  padding-left: 12px;
}
.form-group {
  margin-bottom: 18px;
}
.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
  font-weight: 500;
}
.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  box-sizing: border-box;
  font-size: 14px;
  transition: border 0.2s;
}
.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #42b983;
  box-shadow: 0 0 0 2px rgba(66,185,131,0.1);
}
.form-row {
  display: flex;
  gap: 15px;
}
.form-row .form-group {
  flex: 1;
}
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
.cancel-btn,
.save-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
.cancel-btn {
  background: #f5f5f5;
  color: #666;
}
.cancel-btn:hover {
  background: #e0e0e0;
}
.save-btn {
  background: #42b983;
  color: white;
}
.save-btn:hover {
  background: #3aa876;
}
</style>
