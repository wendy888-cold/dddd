package com.medicine.controller;

import com.medicine.common.PageResult;
import com.medicine.common.Result;
import com.medicine.entity.Customer;
import com.medicine.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 客户管理控制器
 */
@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/list")
    public Result<PageResult<Customer>> getCustomerList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String customerType) {
        PageResult<Customer> result = customerService.getCustomerList(page, size, customerName, customerType);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Customer> getCustomerById(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        return Result.success(customer);
    }

    @PostMapping
    public Result<Void> saveCustomer(@RequestBody Customer customer) {
        customerService.saveCustomer(customer);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateCustomer(@RequestBody Customer customer) {
        customerService.updateCustomer(customer);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return Result.success();
    }
}

