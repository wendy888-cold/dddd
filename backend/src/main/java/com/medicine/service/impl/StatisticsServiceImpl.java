package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medicine.entity.*;
import com.medicine.mapper.*;
import com.medicine.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务实现
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private SaleOrderMapper saleOrderMapper;

    @Autowired
    private SaleOrderItemMapper saleOrderItemMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Override
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 药品总数
        long medicineCount = medicineMapper.selectCount(
                new LambdaQueryWrapper<Medicine>()
                        .eq(Medicine::getDeleted, 0)
                        .eq(Medicine::getStatus, 1)
        );
        result.put("medicineCount", medicineCount);

        // 库存总量
        List<Stock> allStocks = stockMapper.selectList(null);
        int totalStockQuantity = allStocks.stream()
                .mapToInt(stock -> stock.getQuantity() != null ? stock.getQuantity() : 0)
                .sum();
        result.put("totalStockQuantity", totalStockQuantity);

        // 临期药品数量
        long nearExpiryCount = allStocks.stream()
                .filter(stock -> stock.getIsNearExpiry() != null && stock.getIsNearExpiry() == 1)
                .count();
        result.put("nearExpiryCount", nearExpiryCount);

        // 待审核采购单数量
        long pendingPurchaseCount = purchaseOrderMapper.selectCount(
                new LambdaQueryWrapper<PurchaseOrder>()
                        .eq(PurchaseOrder::getStatus, "PENDING")
                        .eq(PurchaseOrder::getDeleted, 0)
        );
        result.put("pendingPurchaseCount", pendingPurchaseCount);

        // 今日销售额
        LocalDate today = LocalDate.now();
        List<SaleOrder> todayOrders = saleOrderMapper.selectList(
                new LambdaQueryWrapper<SaleOrder>()
                        .eq(SaleOrder::getStatus, "OUTBOUND")
                        .ge(SaleOrder::getCreateTime, today.atStartOfDay())
                        .lt(SaleOrder::getCreateTime, today.plusDays(1).atStartOfDay())
                        .eq(SaleOrder::getDeleted, 0)
        );
        BigDecimal todaySales = todayOrders.stream()
                .map(order -> order.getActualAmount() != null ? order.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("todaySales", todaySales);

        // 本月销售额
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        List<SaleOrder> monthOrders = saleOrderMapper.selectList(
                new LambdaQueryWrapper<SaleOrder>()
                        .eq(SaleOrder::getStatus, "OUTBOUND")
                        .ge(SaleOrder::getCreateTime, firstDayOfMonth.atStartOfDay())
                        .lt(SaleOrder::getCreateTime, today.plusDays(1).atStartOfDay())
                        .eq(SaleOrder::getDeleted, 0)
        );
        BigDecimal monthSales = monthOrders.stream()
                .map(order -> order.getActualAmount() != null ? order.getActualAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("monthSales", monthSales);

        return result;
    }

    @Override
    public Map<String, Object> getSaleDailyStatistics(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<BigDecimal> amounts = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusDays(6);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        LocalDate current = start;
        while (!current.isAfter(end)) {
            LocalDateTime startDateTime = current.atStartOfDay();
            LocalDateTime endDateTime = current.plusDays(1).atStartOfDay();

            List<SaleOrder> orders = saleOrderMapper.selectList(
                    new LambdaQueryWrapper<SaleOrder>()
                            .eq(SaleOrder::getStatus, "OUTBOUND")
                            .ge(SaleOrder::getCreateTime, startDateTime)
                            .lt(SaleOrder::getCreateTime, endDateTime)
                            .eq(SaleOrder::getDeleted, 0)
            );

            dates.add(current.format(DateTimeFormatter.ofPattern("MM-dd")));
            BigDecimal totalAmount = orders.stream()
                    .map(order -> order.getActualAmount() != null ? order.getActualAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            amounts.add(totalAmount);
            counts.add(orders.size());

            current = current.plusDays(1);
        }

        result.put("dates", dates);
        result.put("amounts", amounts);
        result.put("counts", counts);
        return result;
    }

    @Override
    public Map<String, Object> getSaleMonthlyStatistics(String startMonth, String endMonth) {
        Map<String, Object> result = new HashMap<>();
        List<String> months = new ArrayList<>();
        List<BigDecimal> amounts = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();

        LocalDate start = startMonth != null ? LocalDate.parse(startMonth + "-01") : LocalDate.now().minusMonths(5).withDayOfMonth(1);
        LocalDate end = endMonth != null ? LocalDate.parse(endMonth + "-01").plusMonths(1).minusDays(1) : LocalDate.now();

        LocalDate current = start;
        while (!current.isAfter(end)) {
            LocalDate monthStart = current.withDayOfMonth(1);
            LocalDate monthEnd = current.withDayOfMonth(current.lengthOfMonth());
            LocalDateTime startDateTime = monthStart.atStartOfDay();
            LocalDateTime endDateTime = monthEnd.plusDays(1).atStartOfDay();

            List<SaleOrder> orders = saleOrderMapper.selectList(
                    new LambdaQueryWrapper<SaleOrder>()
                            .eq(SaleOrder::getStatus, "OUTBOUND")
                            .ge(SaleOrder::getCreateTime, startDateTime)
                            .lt(SaleOrder::getCreateTime, endDateTime)
                            .eq(SaleOrder::getDeleted, 0)
            );

            months.add(current.format(DateTimeFormatter.ofPattern("yyyy-MM")));
            BigDecimal totalAmount = orders.stream()
                    .map(order -> order.getActualAmount() != null ? order.getActualAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            amounts.add(totalAmount);
            counts.add(orders.size());

            current = current.plusMonths(1);
        }

        result.put("months", months);
        result.put("amounts", amounts);
        result.put("counts", counts);
        return result;
    }

    @Override
    public Map<String, Object> getTopMedicineStatistics(Integer limit) {
        Map<String, Object> result = new HashMap<>();

        // 获取已出库的销售单明细
        List<SaleOrder> orders = saleOrderMapper.selectList(
                new LambdaQueryWrapper<SaleOrder>()
                        .eq(SaleOrder::getStatus, "OUTBOUND")
                        .eq(SaleOrder::getDeleted, 0)
        );

        // 统计药品销售数量和金额
        Map<Long, Map<String, Object>> medicineStats = new HashMap<>();
        for (SaleOrder order : orders) {
            List<SaleOrderItem> items = saleOrderItemMapper.selectByOrderId(order.getId());
            for (SaleOrderItem item : items) {
                Long medicineId = item.getMedicineId();
                if (medicineId != null) {
                    medicineStats.putIfAbsent(medicineId, new HashMap<>());
                    Map<String, Object> stats = medicineStats.get(medicineId);
                    stats.put("medicineId", medicineId);
                    stats.put("medicineName", item.getMedicineName() != null ? item.getMedicineName() : "未知药品");
                    stats.put("quantity", (Integer) stats.getOrDefault("quantity", 0) + (item.getQuantity() != null ? item.getQuantity() : 0));
                    stats.put("amount", ((BigDecimal) stats.getOrDefault("amount", BigDecimal.ZERO))
                            .add(item.getTotalPrice() != null ? item.getTotalPrice() : BigDecimal.ZERO));
                }
            }
        }

        // 排序并取前N名
        List<Map<String, Object>> sortedList = medicineStats.values().stream()
                .sorted((a, b) -> {
                    BigDecimal amountA = (BigDecimal) a.get("amount");
                    BigDecimal amountB = (BigDecimal) b.get("amount");
                    return amountB.compareTo(amountA);
                })
                .limit(limit)
                .collect(Collectors.toList());

        result.put("topMedicines", sortedList);
        return result;
    }

    @Override
    public Map<String, Object> getStockStatistics() {
        Map<String, Object> result = new HashMap<>();
        List<Stock> allStocks = stockMapper.selectList(null);

        // 按药品分类统计
        Map<Long, Integer> medicineStockMap = new HashMap<>();
        for (Stock stock : allStocks) {
            Long medicineId = stock.getMedicineId();
            if (medicineId != null) {
                medicineStockMap.put(medicineId,
                        medicineStockMap.getOrDefault(medicineId, 0) + (stock.getQuantity() != null ? stock.getQuantity() : 0));
            }
        }

        // 获取前10个库存最多的药品
        List<Map<String, Object>> topStocks = medicineStockMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(10)
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    Medicine medicine = medicineMapper.selectById(entry.getKey());
                    item.put("medicineId", entry.getKey());
                    item.put("medicineName", medicine != null ? medicine.getMedicineName() : "未知药品");
                    item.put("quantity", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        result.put("topStocks", topStocks);

        // 过期和临期统计
        long expiredCount = allStocks.stream()
                .filter(stock -> stock.getIsExpired() != null && stock.getIsExpired() == 1)
                .count();
        long nearExpiryCount = allStocks.stream()
                .filter(stock -> stock.getIsNearExpiry() != null && stock.getIsNearExpiry() == 1)
                .count();

        result.put("expiredCount", expiredCount);
        result.put("nearExpiryCount", nearExpiryCount);

        return result;
    }
}

