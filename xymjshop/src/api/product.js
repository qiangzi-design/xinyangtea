import http from './http'

export const productApi = {
  list() {
    return http.get('/products')
  },
  detail(id) {
    return http.get(`/products/${id}`)
  },
  create(product) {
    return http.post('/products', product)
  },
  update(id, product) {
    return http.put(`/products/${id}`, product)
  },
  remove(id) {
    return http.delete(`/products/${id}`)
  },
  upload(file) {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/products/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
