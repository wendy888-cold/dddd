package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.Customer;
import com.medicine.mapper.CustomerMapper;
import com.medicine.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 客户服务实现
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public PageResult<Customer> getCustomerList(Integer page, Integer size, String customerName, String customerType) {
        Page<Customer> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Customer::getDeleted, 0);
        
        if (StringUtils.hasText(customerName)) {
            wrapper.like(Customer::getCustomerName, customerName);
        }
        if (StringUtils.hasText(customerType)) {
            wrapper.eq(Customer::getCustomerType, customerType);
        }
        
        wrapper.orderByDesc(Customer::getCreateTime);
        Page<Customer> customerPage = customerMapper.selectPage(pageParam, wrapper);
        
        return new PageResult<>(customerPage.getTotal(), customerPage.getRecords());
    }

    @Override
    public Customer getCustomerById(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }
        return customer;
    }

    @Override
    public void saveCustomer(Customer customer) {
        Customer existCustomer = customerMapper.selectOne(
                new LambdaQueryWrapper<Customer>()
                        .eq(Customer::getCustomerCode, customer.getCustomerCode())
                        .eq(Customer::getDeleted, 0)
        );
        if (existCustomer != null) {
            throw new RuntimeException("客户编码已存在");
        }
        customerMapper.insert(customer);
    }

    @Override
    public void updateCustomer(Customer customer) {
        Customer existCustomer = customerMapper.selectById(customer.getId());
        if (existCustomer == null) {
            throw new RuntimeException("客户不存在");
        }
        customerMapper.updateById(customer);
    }

    @Override
    public void deleteCustomer(Long id) {
        customerMapper.deleteById(id);
    }
}

