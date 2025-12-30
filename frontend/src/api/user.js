import request from './request'

export const getUserList = (params) => {
  return request({
    url: '/system/user/list',
    method: 'get',
    params
  })
}

export const getUserById = (id) => {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

export const saveUser = (data) => {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

export const updateUser = (data) => {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

export const deleteUser = (id) => {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

export const resetPassword = (id, newPassword) => {
  return request({
    url: `/system/user/${id}/reset-password`,
    method: 'post',
    params: { newPassword }
  })
}


