package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.SaleOrder;
import com.medicine.service.SaleOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 销售单管理控制器
 */
@RestController
@RequestMapping("/sale/order")
public class SaleOrderController {

    @Autowired
    private SaleOrderService saleOrderService;

    @GetMapping("/list")
    public Result<PageResult<SaleOrder>> getSaleOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String status) {
        PageResult<SaleOrder> result = saleOrderService.getSaleOrderList(page, size, orderNo, customerId, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<SaleOrder> getSaleOrderById(@PathVariable Long id) {
        SaleOrder order = saleOrderService.getSaleOrderById(id);
        return Result.success(order);
    }

    @PostMapping
    public Result<Void> saveSaleOrder(@RequestBody SaleOrder order) {
        saleOrderService.saveSaleOrder(order);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateSaleOrder(@RequestBody SaleOrder order) {
        saleOrderService.updateSaleOrder(order);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteSaleOrder(@PathVariable Long id) {
        saleOrderService.deleteSaleOrder(id);
        return Result.success();
    }

    @PostMapping("/{id}/outbound")
    public Result<Void> outboundSaleOrder(@PathVariable Long id, @RequestParam Long outboundUserId) {
        saleOrderService.outboundSaleOrder(id, outboundUserId);
        return Result.success();
    }
}

