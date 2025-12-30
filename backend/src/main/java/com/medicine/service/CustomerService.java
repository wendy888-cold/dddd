package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.Customer;

/**
 * 客户服务接口
 */
public interface CustomerService {
    PageResult<Customer> getCustomerList(Integer page, Integer size, String customerName, String customerType);
    Customer getCustomerById(Long id);
    void saveCustomer(Customer customer);
    void updateCustomer(Customer customer);
    void deleteCustomer(Long id);
}

