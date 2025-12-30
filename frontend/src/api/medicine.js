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

export const saveMedicine = (data) => {
  return request({
    url: '/medicine',
    method: 'post',
    data
  })
}

export const updateMedicine = (data) => {
  return request({
    url: '/medicine',
    method: 'put',
    data
  })
}

export const deleteMedicine = (id) => {
  return request({
    url: `/medicine/${id}`,
    method: 'delete'
  })
}

// Excel导入
export const importMedicine = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/medicine/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// Excel导出
export const exportMedicine = () => {
  return request({
    url: '/medicine/download/export',
    method: 'get',
    responseType: 'blob'
  })
}

// 下载Excel模板
export const downloadTemplate = () => {
  return request({
    url: '/medicine/download/template',
    method: 'get',
    responseType: 'blob'
  })
}


