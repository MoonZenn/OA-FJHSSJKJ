package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Supplier;
import com.pms.entity.SysRole;
import com.pms.entity.SysUserRole;
import com.pms.service.NotificationService;
import com.pms.service.SupplierService;
import com.pms.service.SysRoleService;
import com.pms.service.SysUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Supplier>> list() {
        List<Supplier> list = supplierService.list(
                new LambdaQueryWrapper<Supplier>()
                        .eq(Supplier::getStatus, "已通过")
                        .orderByDesc(Supplier::getCreateTime)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Supplier>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), Supplier::getName, name);
        wrapper.eq(status != null && !status.isEmpty(), Supplier::getStatus, status);
        wrapper.orderByDesc(Supplier::getCreateTime);
        IPage<Supplier> pageInfo = supplierService.page(new Page<>(page, size), wrapper);
        return Result.success(new PageResult<Supplier>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result add(@RequestBody Supplier supplier) {
        Integer userId = getUserId();
        supplier.setCode(generateCode());
        supplier.setStatus("待审批");
        supplier.setCreateBy(userId);
        supplier.setCreateTime(LocalDateTime.now());
        supplierService.save(supplier);

        List<SysRole> adminRoles = sysRoleService.list(
                new LambdaQueryWrapper<SysRole>().in(SysRole::getCode, "admin", "departmentmanager"));
        if (!adminRoles.isEmpty()) {
            List<Integer> roleIds = new java.util.ArrayList<>();
            for (SysRole role : adminRoles) {
                roleIds.add(role.getId());
            }
            List<SysUserRole> userRoles = sysUserRoleService.list(
                    new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getRoleId, roleIds));
            for (SysUserRole ur : userRoles) {
                notificationService.sendNotification(
                        ur.getUserId(),
                        "供应商审批申请",
                        "供应商「" + supplier.getName() + "」待审批，请及时处理。",
                        "supplier",
                        supplier.getId(),
                        "warning"
                );
            }
        }

        return Result.success(supplier);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result update(@RequestBody Supplier supplier) {
        supplier.setUpdateTime(LocalDateTime.now());
        supplierService.updateById(supplier);
        return Result.success();
    }

    @PutMapping("/{id}/approve")
    @RequiresRoles({"admin", "departmentmanager"})
    public Result approve(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        Supplier supplier = supplierService.getById(id);
        if (supplier == null) {
            return Result.error("供应商不存在");
        }
        
        Boolean approved = (Boolean) params.get("approved");
        String reason = (String) params.get("reason");
        Integer userId = getUserId();
        
        if (Boolean.TRUE.equals(approved)) {
            supplier.setStatus("已通过");
            supplier.setApproveBy(userId);
            supplier.setApproveTime(LocalDateTime.now());
            
            if (supplier.getCreateBy() != null) {
                notificationService.sendNotification(
                    supplier.getCreateBy(),
                    "供应商审批通过",
                    "您的供应商「" + supplier.getName() + "」已审批通过。",
                    "supplier",
                    id,
                    "success"
                );
            }
            notifyAdminUsers("供应商审批通过", "供应商「" + supplier.getName() + "」已审批通过。", id, "success", supplier.getCreateBy());
        } else {
            supplier.setStatus("已拒绝");
            supplier.setRejectReason(reason);
            supplier.setApproveBy(userId);
            supplier.setApproveTime(LocalDateTime.now());
            String content = "您的供应商「" + supplier.getName() + "」已被拒绝。";
            if (reason != null && !reason.isEmpty()) {
                content += " 原因：" + reason;
            }
            
            if (supplier.getCreateBy() != null) {
                notificationService.sendNotification(
                    supplier.getCreateBy(),
                    "供应商审批拒绝",
                    content,
                    "supplier",
                    id,
                    "danger"
                );
            }
            String adminContent = "供应商「" + supplier.getName() + "」已被拒绝。";
            if (reason != null && !reason.isEmpty()) {
                adminContent += " 原因：" + reason;
            }
            notifyAdminUsers("供应商审批拒绝", adminContent, id, "danger", supplier.getCreateBy());
        }
        
        supplierService.updateById(supplier);
        return Result.success();
    }

    @PutMapping("/{id}/resubmit")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager"})
    public Result resubmit(@PathVariable Integer id) {
        Supplier supplier = supplierService.getById(id);
        if (supplier == null) {
            return Result.error("供应商不存在");
        }
        supplier.setStatus("待审批");
        supplier.setRejectReason(null);
        supplier.setUpdateTime(LocalDateTime.now());
        supplierService.updateById(supplier);
        
        List<SysRole> adminRoles = sysRoleService.list(
                new LambdaQueryWrapper<SysRole>().in(SysRole::getCode, "admin", "departmentmanager"));
        if (!adminRoles.isEmpty()) {
            List<Integer> roleIds = new java.util.ArrayList<>();
            for (SysRole role : adminRoles) {
                roleIds.add(role.getId());
            }
            List<SysUserRole> userRoles = sysUserRoleService.list(
                    new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getRoleId, roleIds));
            for (SysUserRole ur : userRoles) {
                notificationService.sendNotification(
                        ur.getUserId(),
                        "供应商重新提交审批",
                        "供应商「" + supplier.getName() + "」已重新提交，请及时处理。",
                        "supplier",
                        id,
                        "warning"
                );
            }
        }
        
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager"})
    public Result delete(@PathVariable Integer id) {
        supplierService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(supplierService.getById(id));
    }

    private String generateCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Supplier::getCode, "SUP-" + dateStr);
        long count = supplierService.count(wrapper);
        String seq = String.format("%03d", count + 1);
        return "SUP-" + dateStr + "-" + seq;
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

    private void notifyAdminUsers(String title, String content, Integer relatedId, String color, Integer excludeUserId) {
        List<SysRole> adminRoles = sysRoleService.list(
                new LambdaQueryWrapper<SysRole>().in(SysRole::getCode, "admin", "departmentmanager"));
        if (!adminRoles.isEmpty()) {
            List<Integer> roleIds = new java.util.ArrayList<>();
            for (SysRole role : adminRoles) {
                roleIds.add(role.getId());
            }
            List<SysUserRole> userRoles = sysUserRoleService.list(
                    new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getRoleId, roleIds));
            for (SysUserRole ur : userRoles) {
                if (excludeUserId != null && ur.getUserId().equals(excludeUserId)) {
                    continue;
                }
                notificationService.sendNotification(ur.getUserId(), title, content, "supplier", relatedId, color);
            }
        }
    }
}
