package com.medicine.controller;

import com.medicine.common.Result;
import com.medicine.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 统计管理控制器
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStatistics() {
        Map<String, Object> data = statisticsService.getDashboardStatistics();
        return Result.success(data);
    }

    /**
     * 获取销售统计（按日期）
     */
    @GetMapping("/sale/daily")
    public Result<Map<String, Object>> getSaleDailyStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> data = statisticsService.getSaleDailyStatistics(startDate, endDate);
        return Result.success(data);
    }

    /**
     * 获取销售统计（按月）
     */
    @GetMapping("/sale/monthly")
    public Result<Map<String, Object>> getSaleMonthlyStatistics(
            @RequestParam(required = false) String startMonth,
            @RequestParam(required = false) String endMonth) {
        Map<String, Object> data = statisticsService.getSaleMonthlyStatistics(startMonth, endMonth);
        return Result.success(data);
    }

    /**
     * 获取药品销售排行
     */
    @GetMapping("/sale/top-medicines")
    public Result<Map<String, Object>> getTopMedicineStatistics(
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> data = statisticsService.getTopMedicineStatistics(limit);
        return Result.success(data);
    }

    /**
     * 获取库存统计
     */
    @GetMapping("/stock")
    public Result<Map<String, Object>> getStockStatistics() {
        Map<String, Object> data = statisticsService.getStockStatistics();
        return Result.success(data);
    }
}

