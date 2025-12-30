import request from './request'

export const getPrescriptionList = (params) => {
  return request({
    url: '/prescription/list',
    method: 'get',
    params
  })
}

export const getPrescriptionById = (id) => {
  return request({
    url: `/prescription/${id}`,
    method: 'get'
  })
}

