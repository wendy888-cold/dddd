import request from './request'

export const getTraceByElectronicCode = (electronicCode) => {
  return request({
    url: `/medicine/trace/code/${electronicCode}`,
    method: 'get'
  })
}

export const getTraceList = (params) => {
  return request({
    url: '/medicine/trace/list',
    method: 'get',
    params
  })
}

