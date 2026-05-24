package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.CustomerDemand;
import com.pms.service.CustomerDemandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/demand")
public class CustomerDemandController {

    @Autowired
    private CustomerDemandService customerDemandService;

    @GetMapping("/list")
    public Result<List<CustomerDemand>> list(@RequestParam(required = false) Long customerId) {
        List<CustomerDemand> list = customerDemandService.list(
                new LambdaQueryWrapper<CustomerDemand>()
                        .eq(customerId != null, CustomerDemand::getCustomerId, customerId)
                        .orderByDesc(CustomerDemand::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<CustomerDemand>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Long customerId,
                      @RequestParam(required = false) String status) {
        IPage<CustomerDemand> pageInfo = customerDemandService.page(new Page<>(page, size),
                new LambdaQueryWrapper<CustomerDemand>()
                        .eq(customerId != null, CustomerDemand::getCustomerId, customerId)
                        .eq(status != null, CustomerDemand::getStatus, status));

        return Result.success(new PageResult<CustomerDemand>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    public Result add(@RequestBody CustomerDemand demand) {
        customerDemandService.save(demand);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody CustomerDemand demand) {
        customerDemandService.updateById(demand);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        customerDemandService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(customerDemandService.getById(id));
    }
}
