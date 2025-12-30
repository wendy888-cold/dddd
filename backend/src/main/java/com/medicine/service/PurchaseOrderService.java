package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.PurchaseOrder;

/**
 * 采购单服务接口
 */
public interface PurchaseOrderService {
    PageResult<PurchaseOrder> getPurchaseOrderList(Integer page, Integer size, String orderNo, Long supplierId, String status);
    PurchaseOrder getPurchaseOrderById(Long id);
    void savePurchaseOrder(PurchaseOrder order);
    void updatePurchaseOrder(PurchaseOrder order);
    void deletePurchaseOrder(Long id);
    void auditPurchaseOrder(Long id, Long auditorId, String auditRemark, Boolean approved);
    void receivePurchaseOrder(Long id);
}

