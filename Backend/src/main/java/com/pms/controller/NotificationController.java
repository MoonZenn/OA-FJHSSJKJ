package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Notification;
import com.pms.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/unread")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Notification>> getUnread() {
        Integer userId = getUserId();
        if (userId == null) return Result.success(new java.util.ArrayList<>());
        return Result.success(notificationService.getUnreadByUserId(userId));
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Notification>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Integer userId = getUserId();
        if (userId == null) return Result.success(new PageResult<>(0L, new java.util.ArrayList<>()));
        
        Page<Notification> pageInfo = notificationService.page(
                new Page<>(page, size),
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .orderByDesc(Notification::getCreateTime));
        
        return Result.success(new PageResult<>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PutMapping("/{id}/read")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result markAsRead(@PathVariable Integer id) {
        notificationService.markAsRead(id);
        return Result.success();
    }

    @PutMapping("/read-all")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result markAllAsRead() {
        Integer userId = getUserId();
        if (userId != null) {
            notificationService.markAllAsRead(userId);
        }
        return Result.success();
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
