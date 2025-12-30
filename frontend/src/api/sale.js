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

export const saveSaleOrder = (data) => {
  return request({
    url: '/sale/order',
    method: 'post',
    data
  })
}

export const updateSaleOrder = (data) => {
  return request({
    url: '/sale/order',
    method: 'put',
    data
  })
}

export const deleteSaleOrder = (id) => {
  return request({
    url: `/sale/order/${id}`,
    method: 'delete'
  })
}

export const outboundSaleOrder = (id, outboundUserId) => {
  return request({
    url: `/sale/order/${id}/outbound`,
    method: 'post',
    params: { outboundUserId }
  })
}

