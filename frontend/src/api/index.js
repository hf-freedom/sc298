import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8003/api',
  timeout: 10000
})

export const residentApi = {
  getAll: () => api.get('/residents'),
  getById: (id) => api.get(`/residents/${id}`),
  create: (data) => api.post('/residents', data),
  update: (id, data) => api.put(`/residents/${id}`, data),
  getRecords: (id) => api.get(`/residents/${id}/records`),
  addPoints: (id, data) => api.post(`/residents/${id}/add-points`, data),
  deductPoints: (id, data) => api.post(`/residents/${id}/deduct-points`, data)
}

export const activityApi = {
  getAll: () => api.get('/activities'),
  create: (data) => api.post('/activities', data),
  participate: (activityId, residentId) => api.post(`/activities/${activityId}/participate`, { residentId }),
  volunteer: (residentId, volunteerType) => api.post('/activities/volunteer', { residentId, volunteerType }),
  payFee: (residentId, feeType) => api.post('/activities/pay-fee', { residentId, feeType }),
  illegalParking: (residentId) => api.post('/activities/illegal-parking', { residentId }),
  complaint: (residentId, reason) => api.post('/activities/complaint', { residentId, reason })
}

export const exchangeApi = {
  getAllProducts: () => api.get('/exchange/products'),
  createProduct: (data) => api.post('/exchange/products', data),
  createOrder: (data) => api.post('/exchange/orders', data),
  completeOrder: (orderId) => api.put(`/exchange/orders/${orderId}/complete`),
  cancelOrder: (orderId) => api.put(`/exchange/orders/${orderId}/cancel`),
  getAllOrders: () => api.get('/exchange/orders'),
  getResidentOrders: (residentId) => api.get(`/exchange/orders/resident/${residentId}`)
}

export const resourceApi = {
  getAll: () => api.get('/resources'),
  create: (data) => api.post('/resources', data),
  getAllBookings: () => api.get('/resources/bookings'),
  createBooking: (data) => api.post('/resources/bookings', data)
}

export const auditApi = {
  getAllAuditItems: () => api.get('/audit'),
  processAudit: (auditId, data) => api.put(`/audit/${auditId}`, data),
  createAppeal: (data) => api.post('/audit/appeals', data),
  processAppeal: (appealId, data) => api.put(`/audit/appeals/${appealId}`, data),
  getAllAppeals: () => api.get('/audit/appeals')
}

export const configApi = {
  getLevels: () => api.get('/config/levels')
}

export default api
