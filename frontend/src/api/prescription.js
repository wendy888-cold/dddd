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

export const savePrescription = (data) => {
  return request({
    url: '/prescription',
    method: 'post',
    data
  })
}

export const updatePrescription = (data) => {
  return request({
    url: '/prescription',
    method: 'put',
    data
  })
}

export const deletePrescription = (id) => {
  return request({
    url: `/prescription/${id}`,
    method: 'delete'
  })
}

export const auditPrescription = (id, auditorId, auditRemark, approved) => {
  return request({
    url: `/prescription/${id}/audit`,
    method: 'post',
    params: { auditorId, auditRemark, approved }
  })
}

