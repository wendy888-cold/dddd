import request from './request'

// 获取仓库列表（不分页，用于下拉选择）
// 注意：需要后端提供仓库列表接口，这里暂时使用占位符
export const getWarehouseList = (params) => {
  // TODO: 实现仓库列表接口
  return Promise.resolve({
    data: {
      records: []
    }
  })
}

