import request from './request'

export function getStockInfo(stkCode) {
  return request.get('/stock/info', { params: { stkCode } })
}

export function getMarketQuote(stkCode) {
  return request.get('/stock/quote', { params: { stkCode } })
}
