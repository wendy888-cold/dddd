import request from './request'

export const getStockList = (params) => {
  return request({
    url: '/stock/list',
    method: 'get',
    params
  })
}

export const getStockById = (id) => {
  return request({
    url: `/stock/${id}`,
    method: 'get'
  })
}

export const getNearExpiryStocks = (params) => {
  return request({
    url: '/stock/near-expiry',
    method: 'get',
    params
  })
}

export const getExpiredStocks = (params) => {
  return request({
    url: '/stock/expired',
    method: 'get',
    params
  })
}


