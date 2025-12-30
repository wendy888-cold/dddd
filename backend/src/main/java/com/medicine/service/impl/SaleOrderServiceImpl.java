package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.*;
import com.medicine.mapper.*;
import com.medicine.service.SaleOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 销售单服务实现
 */
@Service
public class SaleOrderServiceImpl implements SaleOrderService {

    @Autowired
    private SaleOrderMapper saleOrderMapper;

    @Autowired
    private SaleOrderItemMapper saleOrderItemMapper;

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private MedicineTraceMapper medicineTraceMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Override
    public PageResult<SaleOrder> getSaleOrderList(Integer page, Integer size, String orderNo, Long customerId, String status) {
        Page<SaleOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SaleOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleOrder::getDeleted, 0);
        
        if (StringUtils.hasText(orderNo)) {
            wrapper.like(SaleOrder::getOrderNo, orderNo);
        }
        if (customerId != null) {
            wrapper.eq(SaleOrder::getCustomerId, customerId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(SaleOrder::getStatus, status);
        }
        
        wrapper.orderByDesc(SaleOrder::getCreateTime);
        Page<SaleOrder> orderPage = saleOrderMapper.selectPage(pageParam, wrapper);
        
        // 填充关联数据
        orderPage.getRecords().forEach(order -> {
            List<SaleOrderItem> items = saleOrderItemMapper.selectByOrderId(order.getId());
            order.setItems(items);
        });
        
        return new PageResult<>(orderPage.getTotal(), orderPage.getRecords());
    }

    @Override
    public SaleOrder getSaleOrderById(Long id) {
        SaleOrder order = saleOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("销售单不存在");
        }
        List<SaleOrderItem> items = saleOrderItemMapper.selectByOrderId(id);
        order.setItems(items);
        return order;
    }

    @Override
    @Transactional
    public void saveSaleOrder(SaleOrder order) {
        // 生成销售单号
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            order.setOrderNo("SO" + System.currentTimeMillis());
        }
        order.setStatus("PENDING");
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (SaleOrderItem item : order.getItems()) {
                // 根据价格类型计算单价
                Medicine medicine = medicineMapper.selectById(item.getMedicineId());
                if (medicine == null) {
                    throw new RuntimeException("药品不存在");
                }
                
                Customer customer = customerMapper.selectById(order.getCustomerId());
                BigDecimal unitPrice = medicine.getSalePrice();
                
                // 如果是会员，使用会员价
                if ("MEMBER".equals(order.getPriceType()) && customer != null && customer.getIsMember() == 1) {
                    unitPrice = medicine.getSalePrice().multiply(customer.getMemberDiscount());
                }
                
                item.setUnitPrice(unitPrice);
                item.setTotalPrice(unitPrice.multiply(new BigDecimal(item.getQuantity())));
                totalAmount = totalAmount.add(item.getTotalPrice());
            }
        }
        
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setActualAmount(totalAmount);
        
        saleOrderMapper.insert(order);
        
        // 保存明细
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (SaleOrderItem item : order.getItems()) {
                item.setOrderId(order.getId());
                saleOrderItemMapper.insert(item);
            }
        }
        
        // 处方关联校验
        if (order.getPrescriptionId() != null) {
            Prescription prescription = prescriptionMapper.selectById(order.getPrescriptionId());
            if (prescription == null || !"APPROVED".equals(prescription.getStatus())) {
                throw new RuntimeException("处方不存在或未审核通过");
            }
        }
    }

    @Override
    @Transactional
    public void updateSaleOrder(SaleOrder order) {
        SaleOrder existOrder = saleOrderMapper.selectById(order.getId());
        if (existOrder == null) {
            throw new RuntimeException("销售单不存在");
        }
        
        // 只有待出库状态才能修改
        if (!"PENDING".equals(existOrder.getStatus())) {
            throw new RuntimeException("只有待出库状态的销售单才能修改");
        }
        
        saleOrderMapper.updateById(order);
    }

    @Override
    public void deleteSaleOrder(Long id) {
        SaleOrder order = saleOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("销售单不存在");
        }
        // 只有待出库状态才能删除
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("只有待出库状态的销售单才能删除");
        }
        saleOrderMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void outboundSaleOrder(Long id, Long outboundUserId) {
        SaleOrder order = saleOrderMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("销售单不存在");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("只能出库待出库状态的销售单");
        }
        
        // 获取销售单明细
        List<SaleOrderItem> items = saleOrderItemMapper.selectByOrderId(id);
        
        // 出库操作：减少库存并记录溯源
        for (SaleOrderItem item : items) {
            Stock stock = stockMapper.selectById(item.getStockId());
            if (stock == null) {
                throw new RuntimeException("库存不存在");
            }
            
            if (stock.getAvailableQuantity() < item.getQuantity()) {
                throw new RuntimeException("库存不足：" + item.getMedicineName());
            }
            
            // 检查是否过期
            if (stock.getIsExpired() == 1) {
                throw new RuntimeException("药品已过期，禁止销售：" + item.getMedicineName());
            }
            
            // 减少库存
            stock.setQuantity(stock.getQuantity() - item.getQuantity());
            stock.setAvailableQuantity(stock.getAvailableQuantity() - item.getQuantity());
            stockMapper.updateById(stock);
            
            // 生成电子监管码（如果为空）
            if (item.getElectronicCode() == null || item.getElectronicCode().isEmpty()) {
                item.setElectronicCode("EC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8));
                saleOrderItemMapper.updateById(item);
            }
            
            // 记录溯源信息
            MedicineTrace trace = new MedicineTrace();
            trace.setElectronicCode(item.getElectronicCode());
            trace.setMedicineId(item.getMedicineId());
            trace.setTraceType("SALE_OUT");
            trace.setFromNode("仓库");
            trace.setToNode("客户");
            trace.setWarehouseId(order.getWarehouseId());
            trace.setBatchNumber(item.getBatchNumber());
            trace.setQuantity(item.getQuantity());
            trace.setOperatorId(outboundUserId);
            trace.setOperationTime(LocalDateTime.now());
            trace.setRemark("销售出库");
            medicineTraceMapper.insert(trace);
        }
        
        // 更新销售单状态
        order.setStatus("OUTBOUND");
        order.setOutboundUserId(outboundUserId);
        order.setOutboundTime(LocalDateTime.now());
        saleOrderMapper.updateById(order);
    }
}

