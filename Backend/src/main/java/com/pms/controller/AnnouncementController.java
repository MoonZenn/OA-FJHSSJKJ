package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.Announcement;
import com.pms.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/unread")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<Map<String, Object>>> getUnread() {
        Integer userId = getUserId();
        if (userId == null) return Result.success(new java.util.ArrayList<>());
        return Result.success(announcementService.getUnreadAnnouncements(userId));
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<Announcement>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Announcement> pageInfo = announcementService.page(
                new Page<>(page, size),
                new LambdaQueryWrapper<Announcement>()
                        .orderByDesc(Announcement::getPriority)
                        .orderByDesc(Announcement::getPublishTime));
        return Result.success(new PageResult<>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager"})
    public Result add(@RequestBody Announcement announcement) {
        Integer userId = getUserId();
        if (userId != null && announcement.getCreateBy() == null) {
            announcement.setCreateBy(userId);
        }
        if (announcement.getPublishTime() == null) {
            announcement.setPublishTime(java.time.LocalDateTime.now());
        }
        announcementService.save(announcement);
        return Result.success(announcement);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager"})
    public Result update(@RequestBody Announcement announcement) {
        Announcement existing = announcementService.getById(announcement.getId());
        if (existing == null) {
            return Result.error("公告不存在");
        }
        announcementService.updateById(announcement);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager"})
    public Result delete(@PathVariable Integer id) {
        Announcement existing = announcementService.getById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        Integer userId = getUserId();
        String role = getRole();
        
        if ("admin".equals(role)) {
            announcementService.removeById(id);
            return Result.success();
        }
        
        if ("departmentmanager".equals(role)) {
            if (!userId.equals(existing.getCreateBy())) {
                return Result.error("您只能删除自己发布的公告");
            }
            announcementService.removeById(id);
            return Result.success();
        }
        
        return Result.error("无权限");
    }

    @PutMapping("/{id}/read")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result markAsRead(@PathVariable Integer id) {
        Integer userId = getUserId();
        if (userId != null) {
            announcementService.markAsRead(id, userId);
        }
        return Result.success();
    }

    @PutMapping("/read-all")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result markAllAsRead() {
        Integer userId = getUserId();
        if (userId != null) {
            announcementService.markAllAsRead(userId);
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
