package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.Stock;

/**
 * 库存服务接口
 */
public interface StockService {
    PageResult<Stock> getStockList(Integer page, Integer size, Long warehouseId, Long medicineId);
    Stock getStockById(Long id);
    void updateStockExpiryStatus();
    PageResult<Stock> getNearExpiryStocks(Integer page, Integer size, Integer days);
    PageResult<Stock> getExpiredStocks(Integer page, Integer size);
}

