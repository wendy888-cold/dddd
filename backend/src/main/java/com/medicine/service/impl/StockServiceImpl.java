package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.Stock;
import com.medicine.mapper.StockMapper;
import com.medicine.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 库存服务实现
 */
@Service
public class StockServiceImpl implements StockService {

    @Autowired
    private StockMapper stockMapper;

    @Value("${system.expiry-warning-days:90}")
    private Integer expiryWarningDays;

    @Override
    public PageResult<Stock> getStockList(Integer page, Integer size, Long warehouseId, Long medicineId) {
        Page<Stock> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Stock> wrapper = new LambdaQueryWrapper<>();
        
        if (warehouseId != null) {
            wrapper.eq(Stock::getWarehouseId, warehouseId);
        }
        if (medicineId != null) {
            wrapper.eq(Stock::getMedicineId, medicineId);
        }
        
        wrapper.orderByDesc(Stock::getCreateTime);
        Page<Stock> stockPage = stockMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(stockPage.getTotal(), stockPage.getRecords());
    }

    @Override
    public Stock getStockById(Long id) {
        Stock stock = stockMapper.selectById(id);
        if (stock == null) {
            throw new RuntimeException("库存不存在");
        }
        return stock;
    }

    @Override
    @Scheduled(cron = "0 0 1 * * ?") // 每天凌晨1点执行
    public void updateStockExpiryStatus() {
        LocalDate now = LocalDate.now();
        LocalDate warningDate = now.plusDays(expiryWarningDays);
        
        // 查询所有库存
        List<Stock> stocks = stockMapper.selectList(null);
        
        for (Stock stock : stocks) {
            if (stock.getExpiryDate() == null) {
                continue;
            }
            
            boolean isExpired = stock.getExpiryDate().isBefore(now);
            boolean isNearExpiry = !isExpired && stock.getExpiryDate().isBefore(warningDate);
            
            stock.setIsExpired(isExpired ? 1 : 0);
            stock.setIsNearExpiry(isNearExpiry ? 1 : 0);
            
            stockMapper.updateById(stock);
        }
    }

    @Override
    public PageResult<Stock> getNearExpiryStocks(Integer page, Integer size, Integer days) {
        if (days == null) {
            days = expiryWarningDays;
        }
        List<Stock> stocks = stockMapper.selectNearExpiryStocks(days);
        
        // 手动分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, stocks.size());
        List<Stock> pageList = stocks.subList(start, end);
        
        return new PageResult<>((long) stocks.size(), pageList);
    }

    @Override
    public PageResult<Stock> getExpiredStocks(Integer page, Integer size) {
        List<Stock> stocks = stockMapper.selectExpiredStocks();
        
        // 手动分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, stocks.size());
        List<Stock> pageList = stocks.subList(start, end);
        
        return new PageResult<>((long) stocks.size(), pageList);
    }
}


