import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Home from '../views/Home.vue'
import ProductDetail from '../views/ProductDetail.vue'
import Cart from '../views/Cart.vue'
import Checkout from '../views/Checkout.vue'
import Register from '../views/Register.vue'
import Admin from '../views/Admin.vue'
import Order from '../views/Order.vue'
import UserProfile from '../views/UserProfile.vue'
import AdminProducts from '../views/AdminProducts.vue'
import Marketing from '../views/Marketing.vue'
import Address from '../views/Address.vue'
import OrderSuccess from '../views/OrderSuccess.vue'   // 新增导入
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/home', component: Home },
  { path: '/product/:id', component: ProductDetail },
  { path: '/cart', component: Cart },
  { path: '/checkout', component: Checkout },
  { path: '/order-success', component: OrderSuccess },  // 新增路由
  { path: '/order', component: Order, name: 'Order' },
  { path: '/profile', component: UserProfile, name: 'UserProfile' },
  { path: '/address', component: Address, name: 'Address' },
  {
    path: '/admin',
    component: Admin,
    redirect: '/admin/products',
    children: [
      { path: 'products', component: AdminProducts },
      { path: 'marketing', component: Marketing },
      { path: 'orders', component: Order },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  const publicPages = ['/login', '/register']
  // 未登录用户只能进入登录和注册页
  if (!publicPages.includes(to.path) && !userStore.isLoggedIn) {
    return '/login'
  }
  // 已登录用户不需要重复进入登录页
  if (publicPages.includes(to.path) && userStore.isLoggedIn) {
    return '/home'
  }
  // 后台页面必须是管理员才能进入
  if (to.path.startsWith('/admin') && !userStore.isAdmin) {
    return '/home'
  }
  return true
})

export default router
