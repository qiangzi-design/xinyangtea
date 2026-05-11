import http from './http'

export const orderApi = {
  create(order) {
    return http.post('/orders', order)
  },
  listByUser(userId) {
    return http.get(`/orders/user/${userId}`)
  },
  listAll() {
    return http.get('/orders')
  },
  updateStatus(id, status) {
    return http.put(`/orders/${id}/status`, null, { params: { status } })
  }
}
