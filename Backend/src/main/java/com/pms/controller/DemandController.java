package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Demand;
import com.pms.entity.SysRole;
import com.pms.entity.SysUserRole;
import com.pms.service.DemandService;
import com.pms.service.NotificationService;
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
@RequestMapping("/api/demand")
public class DemandController {

    @Autowired
    private DemandService demandService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private SysRoleService sysRoleService;

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Demand>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {
        LambdaQueryWrapper<Demand> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(title != null && !title.isEmpty(), Demand::getTitle, title);
        wrapper.eq(status != null && !status.isEmpty(), Demand::getStatus, status);
        wrapper.eq(priority != null && !priority.isEmpty(), Demand::getPriority, priority);
        wrapper.orderByDesc(Demand::getCreateTime);
        IPage<Demand> pageInfo = demandService.page(new Page<>(page, size), wrapper);
        return Result.success(new PageResult<>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @GetMapping("/stat")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result statistics() {
        long total = demandService.count();
        long pending = demandService.count(new LambdaQueryWrapper<Demand>().eq(Demand::getStatus, "待处理"));
        long processing = demandService.count(new LambdaQueryWrapper<Demand>().eq(Demand::getStatus, "处理中"));
        long completed = demandService.count(new LambdaQueryWrapper<Demand>().eq(Demand::getStatus, "已完成"));

        Map<String, Object> stat = new java.util.HashMap<>();
        stat.put("total", total);
        stat.put("pending", pending);
        stat.put("processing", processing);
        stat.put("completed", completed);
        return Result.success(stat);
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody Demand demand) {
        Integer userId = getUserId();
        demand.setCode(generateCode());
        demand.setStatus("待处理");
        demand.setCreateBy(userId);
        demand.setCreateTime(LocalDateTime.now());
        demandService.save(demand);

        if (demand.getHandlerId() != null) {
            notificationService.sendNotification(
                    demand.getHandlerId(),
                    "新需求待处理",
                    "需求「" + demand.getTitle() + "」待您处理，优先级：" + demand.getPriority() + "。",
                    "demand",
                    demand.getId(),
                    getPriorityColor(demand.getPriority())
            );
        }

        return Result.success(demand);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result update(@RequestBody Demand demand) {
        Integer userId = getUserId();
        Demand existing = demandService.getById(demand.getId());
        if (existing == null) {
            return Result.error("需求不存在");
        }

        String role = getRole();
        boolean isAdmin = "admin".equals(role) || "departmentmanager".equals(role);
        boolean isCreator = existing.getCreateBy() != null && existing.getCreateBy().equals(userId);
        if (!isAdmin && !isCreator) {
            return Result.error("无权编辑该需求");
        }

        demand.setUpdateTime(LocalDateTime.now());
        demandService.updateById(demand);

        if (demand.getHandlerId() != null) {
            notificationService.sendNotification(
                    demand.getHandlerId(),
                    "需求已更新",
                    "需求「" + demand.getTitle() + "」已被编辑，请及时查看。优先级：" + demand.getPriority(),
                    "demand",
                    demand.getId(),
                    getPriorityColor(demand.getPriority())
            );
        }

        return Result.success();
    }

    @PutMapping("/{id}/handle")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result handle(@PathVariable Integer id) {
        Integer userId = getUserId();
        Demand demand = demandService.getById(id);
        if (demand == null) {
            return Result.error("需求不存在");
        }

        String role = getRole();
        boolean isAdmin = "admin".equals(role) || "departmentmanager".equals(role);
        boolean isHandler = demand.getHandlerId() != null && demand.getHandlerId().equals(userId);
        if (!isAdmin && !isHandler) {
            return Result.error("无权处理该需求");
        }

        demand.setStatus("处理中");
        demand.setUpdateTime(LocalDateTime.now());
        demandService.updateById(demand);

        if (demand.getCreateBy() != null) {
            notificationService.sendNotification(
                    demand.getCreateBy(),
                    "需求处理中",
                    "您的需求「" + demand.getTitle() + "」已开始处理，优先级：" + demand.getPriority(),
                    "demand",
                    id,
                    getPriorityColor(demand.getPriority())
            );
        }

        return Result.success();
    }

    @PutMapping("/{id}/complete")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result complete(@PathVariable Integer id) {
        Integer userId = getUserId();
        Demand demand = demandService.getById(id);
        if (demand == null) {
            return Result.error("需求不存在");
        }

        String role = getRole();
        boolean isAdmin = "admin".equals(role) || "departmentmanager".equals(role);
        boolean isHandler = demand.getHandlerId() != null && demand.getHandlerId().equals(userId);
        if (!isAdmin && !isHandler) {
            return Result.error("无权完成该需求");
        }

        demand.setStatus("已完成");
        demand.setUpdateTime(LocalDateTime.now());
        demandService.updateById(demand);

        String priorityColor = getPriorityColor(demand.getPriority());

        if (demand.getCreateBy() != null) {
            notificationService.sendNotification(
                    demand.getCreateBy(),
                    "需求已完成",
                    "您的需求「" + demand.getTitle() + "」已完成，优先级：" + demand.getPriority(),
                    "demand",
                    id,
                    priorityColor
            );
        }

        notifyAdminUsers("需求已完成", "需求「" + demand.getTitle() + "」已完成，优先级：" + demand.getPriority() + "。", id, priorityColor);

        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager"})
    public Result delete(@PathVariable Integer id) {
        Demand demand = demandService.getById(id);
        if (demand == null) {
            return Result.error("需求不存在");
        }
        demandService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(demandService.getById(id));
    }

    private String generateCode() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LambdaQueryWrapper<Demand> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Demand::getCode, "REQ-" + dateStr);
        long count = demandService.count(wrapper);
        String seq = String.format("%03d", count + 1);
        return "REQ-" + dateStr + "-" + seq;
    }

    private String getPriorityColor(String priority) {
        if ("紧急".equals(priority)) return "danger";
        if ("重要".equals(priority)) return "warning";
        return "info";
    }

    private void notifyAdminUsers(String title, String content, Integer relatedId, String color) {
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
                notificationService.sendNotification(ur.getUserId(), title, content, "demand", relatedId, color);
            }
        }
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
}
