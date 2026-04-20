import request from './request'

export function matchOrder(data) {
  return request.post('/match/execute', null, { params: data })
}
