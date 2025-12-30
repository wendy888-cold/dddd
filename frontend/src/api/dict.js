import request from './request'

// 获取字典列表
export const getDictList = (params) => {
  return request({
    url: '/system/dict/list',
    method: 'get',
    params
  })
}

// 根据类型获取字典
export const getDictByType = (dictType) => {
  return request({
    url: `/system/dict/type/${dictType}`,
    method: 'get'
  })
}

// 新增字典
export const saveDict = (data) => {
  return request({
    url: '/system/dict',
    method: 'post',
    data
  })
}

// 更新字典
export const updateDict = (data) => {
  return request({
    url: '/system/dict',
    method: 'put',
    data
  })
}

// 删除字典
export const deleteDict = (id) => {
  return request({
    url: `/system/dict/${id}`,
    method: 'delete'
  })
}

