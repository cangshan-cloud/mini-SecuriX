import request from './request'

export function placeOrder(data) {
  return request.post('/order/place', null, { params: data })
}

export function cancelOrder(orderId) {
  return request.post('/order/cancel', null, { params: { orderId } })
}

export function getAvailableForCancel(custCode) {
  return request.get('/order/available-cancel', { params: { custCode } })
}

export function getAvailableForMatch(custCode) {
  return request.get('/order/available-match', { params: { custCode } })
}
