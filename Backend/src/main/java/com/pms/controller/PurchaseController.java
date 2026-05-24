package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Purchase;
import com.pms.entity.SysRole;
import com.pms.entity.SysUserRole;
import com.pms.service.NotificationService;
import com.pms.service.PurchaseService;
import com.pms.service.SysRoleService;
import com.pms.service.SysUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Purchase>> list(@RequestParam(required = false) Integer supplierId) {
        List<Purchase> list = purchaseService.list(
                new LambdaQueryWrapper<Purchase>()
                        .eq(supplierId != null, Purchase::getSupplierId, supplierId)
                        .orderByDesc(Purchase::getPurchaseDate)
        );
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Purchase>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer supplierId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        IPage<Purchase> pageInfo = purchaseService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Purchase>()
                        .eq(supplierId != null, Purchase::getSupplierId, supplierId)
                        .eq(status != null && !status.isEmpty(), Purchase::getStatus, status)
                        .and(keyword != null && !keyword.isEmpty(), wrapper -> wrapper
                                .like(Purchase::getCode, keyword)
                                .or()
                                .like(Purchase::getItemName, keyword))
                        .orderByDesc(Purchase::getCreateTime));

        return Result.success(new PageResult<Purchase>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @GetMapping("/stat")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result statistics() {
        long total = purchaseService.count();
        long pending = purchaseService.count(new LambdaQueryWrapper<Purchase>().eq(Purchase::getStatus, "待审批"));
        long purchasing = purchaseService.count(new LambdaQueryWrapper<Purchase>().eq(Purchase::getStatus, "采购中"));
        long received = purchaseService.count(new LambdaQueryWrapper<Purchase>().eq(Purchase::getStatus, "已入库"));

        java.util.Map<String, Object> stat = new java.util.HashMap<>();
        stat.put("total", total);
        stat.put("pending", pending);
        stat.put("purchasing", purchasing);
        stat.put("received", received);
        return Result.success(stat);
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody Purchase purchase) {
        Integer userId = getUserId();
        if (purchase.getCreateBy() == null && userId != null) {
            purchase.setCreateBy(userId);
        }
        if (purchase.getStatus() == null || purchase.getStatus().isEmpty()) {
            purchase.setStatus("待审批");
        }
        purchase.setCode(generateCode());
        purchase.setCreateTime(java.time.LocalDateTime.now());
        purchaseService.save(purchase);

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
                        "采购审批申请",
                        "采购单「" + purchase.getCode() + "」待审批，请及时处理。",
                        "purchase",
                        purchase.getId(),
                        "warning"
                );
            }
        }

        return Result.success(purchase);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result update(@RequestBody Purchase purchase) {
        Purchase existing = purchaseService.getById(purchase.getId());
        if (existing == null) {
            return Result.error("采购单不存在");
        }
        
        Integer userId = getUserId();
        String role = getRole();
        
        if (!"admin".equals(role) && !"departmentmanager".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能修改自己创建的采购单");
            }
            if (!"待审批".equals(existing.getStatus())) {
                return Result.error("只能修改待审批状态的采购单");
            }
        }
        
        purchaseService.updateById(purchase);
        return Result.success();
    }

    @PutMapping("/{id}/approve")
    @RequiresRoles({"admin", "departmentmanager"})
    public Result approve(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        Purchase purchase = purchaseService.getById(id);
        if (purchase == null) {
            return Result.error("采购单不存在");
        }
        
        Boolean approved = (Boolean) params.get("approved");
        String reason = (String) params.get("reason");
        
        if (Boolean.TRUE.equals(approved)) {
            purchase.setStatus("采购中");
            notificationService.sendNotification(
                purchase.getCreateBy(),
                "采购审批通过",
                "您的采购单「" + purchase.getCode() + "」已审批通过，进入采购流程。",
                "purchase",
                id,
                "success"
            );
            notifyAdminUsers("采购审批通过", "采购单「" + purchase.getCode() + "」已审批通过。", id, "success", purchase.getCreateBy());
        } else {
            purchase.setStatus("已拒绝");
            String content = "您的采购单「" + purchase.getCode() + "」已被拒绝。";
            if (reason != null && !reason.isEmpty()) {
                content += " 原因：" + reason;
            }
            notificationService.sendNotification(
                purchase.getCreateBy(),
                "采购审批拒绝",
                content,
                "purchase",
                id,
                "danger"
            );
            String adminContent = "采购单「" + purchase.getCode() + "」已被拒绝。";
            if (reason != null && !reason.isEmpty()) {
                adminContent += " 原因：" + reason;
            }
            notifyAdminUsers("采购审批拒绝", adminContent, id, "danger", purchase.getCreateBy());
        }
        
        purchaseService.updateById(purchase);
        return Result.success();
    }

    @PutMapping("/{id}/receive")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result receive(@PathVariable Integer id) {
        Purchase purchase = purchaseService.getById(id);
        if (purchase == null) {
            return Result.error("采购单不存在");
        }
        
        Integer userId = getUserId();
        String role = getRole();
        
        if (!"admin".equals(role) && !"departmentmanager".equals(role)) {
            if (!userId.equals(purchase.getCreateBy())) {
                return Result.error("您只能入库自己创建的采购单");
            }
        }
        
        purchase.setStatus("已入库");
        purchaseService.updateById(purchase);
        
        notificationService.sendNotification(
            purchase.getCreateBy(),
            "采购已入库",
            "您的采购单「" + purchase.getCode() + "」物资已入库。",
            "purchase",
            id,
            "success"
        );
        notifyAdminUsers("采购已入库", "采购单「" + purchase.getCode() + "」物资已入库。", id, "success", purchase.getCreateBy());
        
        return Result.success();
    }

    @PutMapping("/{id}/resubmit")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result resubmit(@PathVariable Integer id) {
        Purchase purchase = purchaseService.getById(id);
        if (purchase == null) {
            return Result.error("采购单不存在");
        }
        
        purchase.setStatus("待审批");
        purchaseService.updateById(purchase);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result delete(@PathVariable Integer id) {
        Purchase purchase = purchaseService.getById(id);
        if (purchase == null) {
            return Result.error("采购单不存在");
        }
        
        Integer userId = getUserId();
        String role = getRole();
        
        if ("admin".equals(role) || "departmentmanager".equals(role)) {
            purchaseService.removeById(id);
            return Result.success();
        }
        
        if ("projectmanager".equals(role) || "staff".equals(role)) {
            if (!userId.equals(purchase.getCreateBy())) {
                return Result.error("您只能删除自己创建的采购单");
            }
            purchaseService.removeById(id);
            return Result.success();
        }
        
        return Result.error("无权限");
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(purchaseService.getById(id));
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

    private String generateCode() {
        String dateStr = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Purchase::getCode, "PO-" + dateStr);
        long count = purchaseService.count(wrapper);
        String seq = String.format("%03d", count + 1);
        return "PO-" + dateStr + "-" + seq;
    }

    private String getRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            for (org.springframework.security.core.GrantedAuthority auth : authentication.getAuthorities()) {
                String authority = auth.getAuthority();
                if (authority.startsWith("ROLE_")) {
                    return authority.substring(5);
                }
                return authority;
            }
        }
        return "";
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
                notificationService.sendNotification(ur.getUserId(), title, content, "purchase", relatedId, color);
            }
        }
    }
}
