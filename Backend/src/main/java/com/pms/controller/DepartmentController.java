package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.SysDepartment;
import com.pms.service.SysDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private SysDepartmentService departmentService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<SysDepartment>> list() {
        List<SysDepartment> list = departmentService.list(
                new LambdaQueryWrapper<SysDepartment>()
                        .eq(SysDepartment::getStatus, 1)
                        .orderByAsc(SysDepartment::getSort)
                        .orderByAsc(SysDepartment::getId)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<SysDepartment>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), SysDepartment::getName, name);
        wrapper.orderByAsc(SysDepartment::getSort);
        wrapper.orderByAsc(SysDepartment::getId);
        IPage<SysDepartment> pageInfo = departmentService.page(new Page<>(page, size), wrapper);
        return Result.success(new PageResult<SysDepartment>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(departmentService.getById(id));
    }

    @PostMapping
    @RequiresRoles("admin")
    public Result add(@RequestBody SysDepartment department) {
        department.setStatus(1);
        department.setCreateTime(LocalDateTime.now());
        departmentService.save(department);
        return Result.success(department);
    }

    @PutMapping
    @RequiresRoles("admin")
    public Result update(@RequestBody SysDepartment department) {
        department.setUpdateTime(LocalDateTime.now());
        departmentService.updateById(department);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles("admin")
    public Result delete(@PathVariable Integer id) {
        departmentService.removeById(id);
        return Result.success();
    }
}
