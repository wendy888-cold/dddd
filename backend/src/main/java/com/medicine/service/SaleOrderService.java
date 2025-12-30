package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.SaleOrder;

/**
 * 销售单服务接口
 */
public interface SaleOrderService {
    PageResult<SaleOrder> getSaleOrderList(Integer page, Integer size, String orderNo, Long customerId, String status);
    SaleOrder getSaleOrderById(Long id);
    void saveSaleOrder(SaleOrder order);
    void updateSaleOrder(SaleOrder order);
    void deleteSaleOrder(Long id);
    void outboundSaleOrder(Long id, Long outboundUserId);
}

