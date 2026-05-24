package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pms.common.Result;
import com.pms.entity.MessageFile;
import com.pms.entity.ProjectMessage;
import com.pms.entity.SysUser;
import com.pms.service.MessageFileService;
import com.pms.service.ProjectMessageService;
import com.pms.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/project/message")
public class ProjectMessageController {

    @Autowired
    private ProjectMessageService projectMessageService;

    @Autowired
    private MessageFileService messageFileService;

    @Autowired
    private SysUserService sysUserService;

    @Value("${upload.path:C:/Users/MECHREVO/Desktop/项目管理系统/Backend/files}")
    private String uploadPath;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(required = false) Long projectId) {
        List<ProjectMessage> list = projectMessageService.list(
                new LambdaQueryWrapper<ProjectMessage>()
                        .eq(projectId != null, ProjectMessage::getProjectId, projectId)
                        .isNull(ProjectMessage::getParentId)
                        .orderByDesc(ProjectMessage::getCreateTime)
        );
        List<Map<String, Object>> result = enrichMessages(list);
        return Result.success(result);
    }

    @GetMapping("/replies/{parentId}")
    public Result<?> replies(@PathVariable Long parentId) {
        List<ProjectMessage> allReplies = new ArrayList<>();
        collectReplies(parentId.intValue(), allReplies);
        List<Map<String, Object>> result = enrichMessages(allReplies);
        return Result.success(result);
    }

    private void collectReplies(Integer parentId, List<ProjectMessage> result) {
        List<ProjectMessage> children = projectMessageService.list(
                new LambdaQueryWrapper<ProjectMessage>()
                        .eq(ProjectMessage::getParentId, parentId)
                        .orderByAsc(ProjectMessage::getCreateTime)
        );
        for (ProjectMessage child : children) {
            result.add(child);
            collectReplies(child.getId(), result);
        }
    }

    @PostMapping
    public Result<?> add(@RequestBody ProjectMessage message) {
        message.setCreateTime(java.time.LocalDateTime.now());
        message.setUserId(getCurrentUserId());
        projectMessageService.save(message);
        Map<String, Object> result = new HashMap<>();
        result.put("id", message.getId());
        result.put("userId", message.getUserId());
        result.put("userName", getCurrentUserName());
        result.put("createTime", message.getCreateTime().toString());
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        ProjectMessage message = projectMessageService.getById(id);
        if (message == null) {
            return Result.error("消息不存在");
        }
        if (!canDelete(message)) {
            return Result.error(403, "无权删除");
        }
        deleteRepliesAndFiles(id);
        projectMessageService.removeById(id);
        return Result.success();
    }

    private void deleteRepliesAndFiles(Integer messageId) {
        List<ProjectMessage> replies = projectMessageService.list(
                new LambdaQueryWrapper<ProjectMessage>()
                        .eq(ProjectMessage::getParentId, messageId)
        );
        for (ProjectMessage reply : replies) {
            deleteRepliesAndFiles(reply.getId());
            deleteMessageFiles(reply.getId());
            projectMessageService.removeById(reply.getId());
        }
        deleteMessageFiles(messageId);
    }

    private void deleteMessageFiles(Integer messageId) {
        List<MessageFile> files = messageFileService.list(
                new LambdaQueryWrapper<MessageFile>()
                        .eq(MessageFile::getMessageId, messageId)
        );
        for (MessageFile file : files) {
            try {
                java.io.File physicalFile = new java.io.File(uploadPath, file.getFileUrl());
                if (physicalFile.exists()) {
                    physicalFile.delete();
                }
            } catch (Exception ignored) {}
        }
        messageFileService.remove(
                new LambdaQueryWrapper<MessageFile>()
                        .eq(MessageFile::getMessageId, messageId)
        );
    }

    private List<Map<String, Object>> enrichMessages(List<ProjectMessage> messages) {
        Set<Integer> userIds = messages.stream().map(ProjectMessage::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, String> userNameMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<SysUser> users = sysUserService.listByIds(userIds);
            for (SysUser user : users) {
                userNameMap.put(user.getId(), user.getName() != null ? user.getName() : user.getUsername());
            }
        }

        Set<Integer> messageIds = messages.stream().map(ProjectMessage::getId).collect(Collectors.toSet());
        Map<Integer, List<Map<String, Object>>> fileMap = new HashMap<>();
        if (!messageIds.isEmpty()) {
            List<MessageFile> allFiles = messageFileService.list(
                    new LambdaQueryWrapper<MessageFile>().in(MessageFile::getMessageId, messageIds)
            );
            for (MessageFile file : allFiles) {
                fileMap.computeIfAbsent(file.getMessageId(), k -> new ArrayList<>()).add(fileToMap(file));
            }
        }

        return messages.stream().map(msg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", msg.getId());
            map.put("projectId", msg.getProjectId());
            map.put("userId", msg.getUserId());
            map.put("userName", userNameMap.getOrDefault(msg.getUserId(), "未知用户"));
            map.put("title", msg.getTitle());
            map.put("content", msg.getContent());
            map.put("parentId", msg.getParentId());
            map.put("createTime", msg.getCreateTime() != null ? msg.getCreateTime().toString() : null);
            map.put("files", fileMap.getOrDefault(msg.getId(), Collections.emptyList()));
            return map;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> fileToMap(MessageFile file) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", file.getId());
        map.put("fileName", file.getFileName());
        map.put("fileUrl", file.getFileUrl());
        map.put("fileSize", file.getFileSize());
        return map;
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Object credentials = authentication.getCredentials();
            if (credentials instanceof Integer) {
                return (Integer) credentials;
            }
        }
        return null;
    }

    private String getCurrentUserName() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null) {
            String username = authentication.getPrincipal().toString();
            SysUser user = sysUserService.getUserByUsername(username);
            if (user != null) {
                return user.getName() != null ? user.getName() : user.getUsername();
            }
            return username;
        }
        return "未知用户";
    }

    private boolean canDelete(ProjectMessage message) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return false;
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        if (authorities != null) {
            for (GrantedAuthority authority : authorities) {
                if ("ROLE_admin".equals(authority.getAuthority())) return true;
            }
        }
        Integer currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(message.getUserId());
    }
}