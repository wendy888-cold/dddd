package com.medicine.service;

import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    /**
     * 获取仪表盘统计数据
     */
    Map<String, Object> getDashboardStatistics();

    /**
     * 获取销售统计（按日期）
     */
    Map<String, Object> getSaleDailyStatistics(String startDate, String endDate);

    /**
     * 获取销售统计（按月）
     */
    Map<String, Object> getSaleMonthlyStatistics(String startMonth, String endMonth);

    /**
     * 获取药品销售排行
     */
    Map<String, Object> getTopMedicineStatistics(Integer limit);

    /**
     * 获取库存统计
     */
    Map<String, Object> getStockStatistics();
}

