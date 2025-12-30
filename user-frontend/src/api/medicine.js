import request from './request'

export const getMedicineList = (params) => {
  return request({
    url: '/medicine/list',
    method: 'get',
    params
  })
}

export const getMedicineById = (id) => {
  return request({
    url: `/medicine/${id}`,
    method: 'get'
  })
}

