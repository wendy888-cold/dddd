import request from './request'

// 获取仪表盘统计数据
export const getDashboardStatistics = () => {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}

// 获取销售统计（按日期）
export const getSaleDailyStatistics = (params) => {
  return request({
    url: '/statistics/sale/daily',
    method: 'get',
    params
  })
}

// 获取销售统计（按月）
export const getSaleMonthlyStatistics = (params) => {
  return request({
    url: '/statistics/sale/monthly',
    method: 'get',
    params
  })
}

// 获取药品销售排行
export const getTopMedicineStatistics = (limit = 10) => {
  return request({
    url: '/statistics/sale/top-medicines',
    method: 'get',
    params: { limit }
  })
}

// 获取库存统计
export const getStockStatistics = () => {
  return request({
    url: '/statistics/stock',
    method: 'get'
  })
}

