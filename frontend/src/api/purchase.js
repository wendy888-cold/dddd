import request from './request'

export const getPurchaseOrderList = (params) => {
  return request({
    url: '/purchase/order/list',
    method: 'get',
    params
  })
}

export const getPurchaseOrderById = (id) => {
  return request({
    url: `/purchase/order/${id}`,
    method: 'get'
  })
}

export const savePurchaseOrder = (data) => {
  return request({
    url: '/purchase/order',
    method: 'post',
    data
  })
}

export const updatePurchaseOrder = (data) => {
  return request({
    url: '/purchase/order',
    method: 'put',
    data
  })
}

export const deletePurchaseOrder = (id) => {
  return request({
    url: `/purchase/order/${id}`,
    method: 'delete'
  })
}

export const auditPurchaseOrder = (id, auditorId, auditRemark, approved) => {
  return request({
    url: `/purchase/order/${id}/audit`,
    method: 'post',
    params: { auditorId, auditRemark, approved }
  })
}

export const receivePurchaseOrder = (id) => {
  return request({
    url: `/purchase/order/${id}/receive`,
    method: 'post'
  })
}


