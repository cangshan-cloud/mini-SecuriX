import request from './request'

export function queryCustomerProfile(custCode) {
  return request.get('/query/customer-profile', { params: { custCode } })
}

export function queryFundAndPosition(custCode) {
  return request.get('/query/fund-position', { params: { custCode } })
}

export function queryOrderHistory({ custCode, fundAcct, stkexAcct, startDate, endDate }) {
  return request.get('/query/order-history', { params: { custCode, fundAcct, stkexAcct, startDate, endDate } })
}

export function queryMatchHistory({ custCode, fundAcct, stkexAcct, matchDate }) {
  return request.get('/query/match-history', { params: { custCode, fundAcct, stkexAcct, matchDate } })
}

export function queryMarketQuote(stkCode) {
  return request.get('/query/market-quote', { params: { stkCode } })
}
