import http from './http'

export const userApi = {
  login(payload) {
    return http.post('/users/login', payload)
  },
  register(payload) {
    return http.post('/users/register', payload)
  },
  current() {
    return http.get('/users/me')
  },
  update(id, payload) {
    return http.put(`/users/${id}`, payload)
  }
}
