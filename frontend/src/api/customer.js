import request from './request'

export function openCustomer(data) {
  return request.post('/customer/open', null, { params: data })
}

export function getCustomer(custCode) {
  return request.get('/customer/get', { params: { custCode } })
}
