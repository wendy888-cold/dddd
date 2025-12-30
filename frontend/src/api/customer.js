import request from './request'

export const getCustomerList = (params) => {
  return request({
    url: '/customer/list',
    method: 'get',
    params
  })
}

export const getCustomerById = (id) => {
  return request({
    url: `/customer/${id}`,
    method: 'get'
  })
}

export const saveCustomer = (data) => {
  return request({
    url: '/customer',
    method: 'post',
    data
  })
}

export const updateCustomer = (data) => {
  return request({
    url: '/customer',
    method: 'put',
    data
  })
}

export const deleteCustomer = (id) => {
  return request({
    url: `/customer/${id}`,
    method: 'delete'
  })
}

