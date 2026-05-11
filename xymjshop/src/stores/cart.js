import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useUserStore } from './user'

export const useCartStore = defineStore('cart', () => {
  const cartItems = ref([])
  const userStore = useUserStore()

  const cartCount = computed(() => cartItems.value.length)

  const totalPrice = computed(() => {
    const sum = cartItems.value.reduce((total, item) => total + item.price * item.quantity, 0)
    // 折扣展示以当前登录用户会员状态为准，最终金额仍以后端订单计算为准
    return userStore.isVip ? sum * 0.9 : sum
  })

  function addToCart(product) {
    if (product.stock <= 0) {
      alert('库存不足，无法添加')
      return false
    }
    const existingItem = cartItems.value.find(item => item.id === product.id)
    if (existingItem) {
      if (existingItem.quantity + 1 > existingItem.stock) {
        alert(`库存不足，最多购买 ${existingItem.stock} 件`)
        return false
      }
      existingItem.quantity++
    } else {
      cartItems.value.push({
        ...product,
        quantity: 1,
        stock: product.stock   // 保存库存快照
      })
    }
    return true
  }

  function updateQuantity(productId, delta) {
    const item = cartItems.value.find(item => item.id === productId)
    if (!item) return
    const newQuantity = item.quantity + delta
    if (newQuantity < 1) {
      removeFromCart(productId)
    } else if (newQuantity > item.stock) {
      alert(`库存不足，最多购买 ${item.stock} 件`)
    } else {
      item.quantity = newQuantity
    }
  }

  function removeFromCart(productId) {
    const index = cartItems.value.findIndex(item => item.id === productId)
    if (index > -1) cartItems.value.splice(index, 1)
  }

  function clearCart() {
    cartItems.value = []
  }

  return {
    cartItems,
    cartCount,
    totalPrice,
    addToCart,
    updateQuantity,
    removeFromCart,
    clearCart
  }
})
