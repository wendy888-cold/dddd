package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.Stock;
import com.medicine.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 库存管理控制器
 */
@RestController
@RequestMapping("/stock")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping("/list")
    public Result<PageResult<Stock>> getStockList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long medicineId) {
        PageResult<Stock> result = stockService.getStockList(page, size, warehouseId, medicineId);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Stock> getStockById(@PathVariable Long id) {
        Stock stock = stockService.getStockById(id);
        return Result.success(stock);
    }

    @GetMapping("/near-expiry")
    public Result<PageResult<Stock>> getNearExpiryStocks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer days) {
        PageResult<Stock> result = stockService.getNearExpiryStocks(page, size, days);
        return Result.success(result);
    }

    @GetMapping("/expired")
    public Result<PageResult<Stock>> getExpiredStocks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<Stock> result = stockService.getExpiredStocks(page, size);
        return Result.success(result);
    }

    @PostMapping("/update-expiry-status")
    public Result<Void> updateStockExpiryStatus() {
        stockService.updateStockExpiryStatus();
        return Result.success();
    }
}


