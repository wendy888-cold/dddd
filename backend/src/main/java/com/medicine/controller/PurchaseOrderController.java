package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.PurchaseOrder;
import com.medicine.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 采购单管理控制器
 */
@RestController
@RequestMapping("/purchase/order")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @GetMapping("/list")
    public Result<PageResult<PurchaseOrder>> getPurchaseOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String status) {
        PageResult<PurchaseOrder> result = purchaseOrderService.getPurchaseOrderList(page, size, orderNo, supplierId, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<PurchaseOrder> getPurchaseOrderById(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getPurchaseOrderById(id);
        return Result.success(order);
    }

    @PostMapping
    public Result<Void> savePurchaseOrder(@RequestBody PurchaseOrder order) {
        purchaseOrderService.savePurchaseOrder(order);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updatePurchaseOrder(@RequestBody PurchaseOrder order) {
        purchaseOrderService.updatePurchaseOrder(order);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deletePurchaseOrder(@PathVariable Long id) {
        purchaseOrderService.deletePurchaseOrder(id);
        return Result.success();
    }

    @PostMapping("/{id}/audit")
    public Result<Void> auditPurchaseOrder(
            @PathVariable Long id,
            @RequestParam Long auditorId,
            @RequestParam(required = false) String auditRemark,
            @RequestParam Boolean approved) {
        purchaseOrderService.auditPurchaseOrder(id, auditorId, auditRemark, approved);
        return Result.success();
    }

    @PostMapping("/{id}/receive")
    public Result<Void> receivePurchaseOrder(@PathVariable Long id) {
        purchaseOrderService.receivePurchaseOrder(id);
        return Result.success();
    }
}


