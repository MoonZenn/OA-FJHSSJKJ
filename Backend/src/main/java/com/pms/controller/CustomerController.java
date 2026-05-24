package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Customer;
import com.pms.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Customer>> list() {
        List<Customer> list = customerService.list(
                new LambdaQueryWrapper<Customer>()
                        .eq(Customer::getStatus, 1)
                        .orderByDesc(Customer::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Customer>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String level) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), Customer::getName, name);
        wrapper.eq(level != null && !level.isEmpty(), Customer::getLevel, level);
        wrapper.orderByDesc(Customer::getCreateTime);
        IPage<Customer> pageInfo = customerService.page(new Page<>(page, size), wrapper);
        return Result.success(new PageResult<Customer>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(customerService.getById(id));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result add(@RequestBody Customer customer) {
        Integer userId = getUserId();
        logger.info("Adding customer, userId from token: {}", userId);
        
        Customer newCustomer = new Customer();
        newCustomer.setCode(generateCode());
        newCustomer.setName(customer.getName());
        newCustomer.setLevel(customer.getLevel());
        newCustomer.setIndustry(customer.getIndustry());
        newCustomer.setContact(customer.getContact());
        newCustomer.setPhone(customer.getPhone());
        newCustomer.setEmail(customer.getEmail());
        newCustomer.setAddress(customer.getAddress());
        newCustomer.setStatus(1);
        newCustomer.setCreateBy(userId);
        newCustomer.setCreateTime(LocalDateTime.now());
        
        logger.info("Customer before save: name={}, code={}, createBy={}", newCustomer.getName(), newCustomer.getCode(), newCustomer.getCreateBy());
        customerService.save(newCustomer);
        logger.info("Customer after save: id={}, createBy={}", newCustomer.getId(), newCustomer.getCreateBy());
        return Result.success(newCustomer);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result update(@RequestBody Customer customer) {
        customer.setUpdateTime(LocalDateTime.now());
        customerService.updateById(customer);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result delete(@PathVariable Integer id) {
        customerService.removeById(id);
        return Result.success();
    }

    private String generateCode() {
        long count = customerService.count();
        String seq = String.format("%03d", count + 1);
        return "CUS-" + seq;
    }

    private Integer getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object credentials = authentication.getCredentials();
            if (credentials instanceof Integer) {
                return (Integer) credentials;
            }
        }
        return null;
    }
}
