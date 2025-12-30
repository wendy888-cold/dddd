package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.PurchaseOrder;
import com.medicine.entity.PurchaseOrderItem;
import com.medicine.entity.Stock;
import com.medicine.mapper.PurchaseOrderItemMapper;
import com.medicine.mapper.PurchaseOrderMapper;
import com.medicine.mapper.StockMapper;
import com.medicine.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购单服务实现
 */
@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private PurchaseOrderItemMapper purchaseOrderItemMapper;

    @Autowired
    private StockMapper stockMapper;

    @Override
    public PageResult<PurchaseOrder> getPurchaseOrderList(Integer page, Integer size, String orderNo, Long supplierId, String status) {
        Page<PurchaseOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PurchaseOrder::getDeleted, 0);
        
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(PurchaseOrder::getOrderNo, orderNo);
        }
        if (supplierId != null) {
            wrapper.eq(PurchaseOrder::getSupplierId, supplierId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(PurchaseOrder::getStatus, status);
        }
        
        wrapper.orderByDesc(PurchaseOrder::getCreateTime);
        Page<PurchaseOrder> orderPage = purchaseOrderMapper.selectPage(pageParam, wrapper);
        
        // 填充关联数据
        orderPage.getRecords().forEach(order -> {
            List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectByOrderId(order.getId());
            order.setItems(items);
        });
        
        return new PageResult<>(orderPage.getTotal(), orderPage.getRecords());
    }

    @Override
    public PurchaseOrder getPurchaseOrderById(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("采购单不存在");
        }
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectByOrderId(id);
        order.setItems(items);
        return order;
    }

    @Override
    @Transactional
    public void savePurchaseOrder(PurchaseOrder order) {
        // 生成采购单号
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            order.setOrderNo("PO" + System.currentTimeMillis());
        }
        order.setStatus("PENDING");
        purchaseOrderMapper.insert(order);
        
        // 保存明细
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (PurchaseOrderItem item : order.getItems()) {
                item.setOrderId(order.getId());
                purchaseOrderItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void updatePurchaseOrder(PurchaseOrder order) {
        PurchaseOrder existOrder = purchaseOrderMapper.selectById(order.getId());
        if (existOrder == null) {
            throw new RuntimeException("采购单不存在");
        }
        
        // 只有待审核状态才能修改
        if (!"PENDING".equals(existOrder.getStatus())) {
            throw new RuntimeException("只有待审核状态的采购单才能修改");
        }
        
        purchaseOrderMapper.updateById(order);
        
        // 更新明细
        if (order.getItems() != null) {
            // 删除旧明细
            purchaseOrderItemMapper.delete(
                    new LambdaQueryWrapper<PurchaseOrderItem>()
                            .eq(PurchaseOrderItem::getOrderId, order.getId())
            );
            // 插入新明细
            for (PurchaseOrderItem item : order.getItems()) {
                item.setOrderId(order.getId());
                purchaseOrderItemMapper.insert(item);
            }
        }
    }

    @Override
    public void deletePurchaseOrder(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("采购单不存在");
        }
        // 只有待审核状态才能删除
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("只有待审核状态的采购单才能删除");
        }
        purchaseOrderMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void auditPurchaseOrder(Long id, Long auditorId, String auditRemark, Boolean approved) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("采购单不存在");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("只能审核待审核状态的采购单");
        }
        
        order.setAuditorId(auditorId);
        order.setAuditTime(LocalDateTime.now());
        order.setAuditRemark(auditRemark);
        order.setStatus(approved ? "APPROVED" : "REJECTED");
        
        purchaseOrderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void receivePurchaseOrder(Long id) {
        PurchaseOrder order = purchaseOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("采购单不存在");
        }
        
        if (!"APPROVED".equals(order.getStatus())) {
            throw new RuntimeException("只能入库已审核的采购单");
        }
        
        // 获取采购单明细
        List<PurchaseOrderItem> items = purchaseOrderItemMapper.selectByOrderId(id);
        
        // 入库操作：创建或更新库存
        for (PurchaseOrderItem item : items) {
            Stock stock = new Stock();
            stock.setWarehouseId(order.getWarehouseId());
            stock.setMedicineId(item.getMedicineId());
            stock.setBatchNumber(item.getBatchNumber());
            stock.setProductionDate(item.getProductionDate());
            stock.setExpiryDate(item.getExpiryDate());
            stock.setQuantity(item.getQuantity());
            stock.setAvailableQuantity(item.getQuantity());
            stock.setLockedQuantity(0);
            
            // 检查是否过期或临期
            LocalDate now = LocalDate.now();
            if (item.getExpiryDate() != null) {
                if (item.getExpiryDate().isBefore(now)) {
                    stock.setIsExpired(1);
                } else if (item.getExpiryDate().isBefore(now.plusDays(90))) {
                    stock.setIsNearExpiry(1);
                }
            }
            
            // 检查是否已存在相同批次
            Stock existStock = stockMapper.selectOne(
                    new LambdaQueryWrapper<Stock>()
                            .eq(Stock::getWarehouseId, order.getWarehouseId())
                            .eq(Stock::getMedicineId, item.getMedicineId())
                            .eq(Stock::getBatchNumber, item.getBatchNumber())
            );
            
            if (existStock != null) {
                // 更新库存数量
                existStock.setQuantity(existStock.getQuantity() + item.getQuantity());
                existStock.setAvailableQuantity(existStock.getAvailableQuantity() + item.getQuantity());
                stockMapper.updateById(existStock);
            } else {
                // 新增库存
                stockMapper.insert(stock);
            }
        }
        
        // 更新采购单状态
        order.setStatus("RECEIVED");
        order.setReceiveTime(LocalDateTime.now());
        purchaseOrderMapper.updateById(order);
    }
}


