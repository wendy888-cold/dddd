import request from './request'

export const getSaleOrderList = (params) => {
  return request({
    url: '/sale/order/list',
    method: 'get',
    params
  })
}

export const getSaleOrderById = (id) => {
  return request({
    url: `/sale/order/${id}`,
    method: 'get'
  })
}

