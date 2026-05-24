package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.*;
import com.pms.service.*;
import com.pms.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/portal")
public class PortalController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private SysDepartmentService sysDepartmentService;

    @Autowired
    private ProjectMemberService projectMemberService;

    @Autowired
    private SysUserRoleService sysUserRoleService;

    @Autowired
    private JwtUtils jwtUtils;

    private boolean isAdmin(String token) {
        String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
        SysUser user = sysUserService.getUserByUsername(username);
        if (user == null) return false;
        return user.getStatus() != null && user.getStatus() == 1;
    }

    private Integer getUserId(String token) {
        String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
        SysUser user = sysUserService.getUserByUsername(username);
        return user != null ? user.getId() : null;
    }

    private Integer getUserDeptId(String token) {
        String username = jwtUtils.getUsernameFromToken(token.replace("Bearer ", ""));
        SysUser user = sysUserService.getUserByUsername(username);
        return user != null ? user.getDeptId() : null;
    }

    private String getUserRole(String token) {
        Integer userId = getUserId(token);
        if (userId == null) return "staff";
        List<String> roles = sysUserRoleService.getUserRoles(userId).stream()
                .map(SysRole::getCode)
                .collect(Collectors.toList());
        if (roles.contains("admin")) return "admin";
        if (roles.contains("departmentmanager")) return "departmentmanager";
        if (roles.contains("projectmanager")) return "projectmanager";
        return "staff";
    }

    @GetMapping("/personal-stats")
    public Result<Map<String, Object>> getPersonalStats(@RequestHeader("Authorization") String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        Integer deptId = getUserDeptId(token);

        List<Integer> projectIds = projectMemberService.list(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getUserId, userId))
                .stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toList());

        long runningProjects = 0;
        if (!projectIds.isEmpty()) {
            runningProjects = projectService.count(new LambdaQueryWrapper<Project>()
                    .in(Project::getId, projectIds)
                    .eq(Project::getStatus, "进行中"));
        }

        long completedTasks = taskService.count(new LambdaQueryWrapper<Task>()
                .eq(Task::getHandlerId, userId)
                .eq(Task::getStatus, "已完成"));

        long pendingTasks = taskService.count(new LambdaQueryWrapper<Task>()
                .eq(Task::getHandlerId, userId)
                .ne(Task::getStatus, "已完成"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("runningProjects", runningProjects);
        stats.put("completedTasks", completedTasks);
        stats.put("pendingTasks", pendingTasks);
        stats.put("meetings", 0);

        return Result.success(stats);
    }

    @GetMapping("/personal-projects")
    public Result<List<Project>> getPersonalProjects(@RequestHeader("Authorization") String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        List<Integer> projectIds = projectMemberService.list(new LambdaQueryWrapper<ProjectMember>()
                .eq(ProjectMember::getUserId, userId))
                .stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toList());

        if (projectIds.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        List<Project> projects = projectService.list(new LambdaQueryWrapper<Project>()
                .in(Project::getId, projectIds)
                .orderByDesc(Project::getCreateTime));

        return Result.success(projects);
    }

    @GetMapping("/personal-tasks")
    public Result<List<Task>> getPersonalTasks(@RequestHeader("Authorization") String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        List<Task> tasks = taskService.list(new LambdaQueryWrapper<Task>()
                .eq(Task::getHandlerId, userId)
                .ne(Task::getStatus, "已完成")
                .orderByAsc(Task::getDeadline)
                .orderByDesc(Task::getPriority));

        return Result.success(tasks);
    }

    @GetMapping("/completed-tasks")
    public Result<List<Task>> getCompletedTasks(@RequestHeader("Authorization") String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        List<Task> tasks = taskService.list(new LambdaQueryWrapper<Task>()
                .eq(Task::getHandlerId, userId)
                .eq(Task::getStatus, "已完成")
                .orderByDesc(Task::getCompleteTime));

        return Result.success(tasks);
    }

    @PostMapping("/task")
    public Result addTask(@RequestHeader("Authorization") String token, @RequestBody Task task) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        task.setHandlerId(userId);
        task.setCreateBy(userId);
        task.setStatus("待处理");
        task.setCreateTime(java.time.LocalDateTime.now());
        task.setUpdateTime(java.time.LocalDateTime.now());
        
        taskService.save(task);
        return Result.success(task);
    }

    @GetMapping("/department-stats")
    public Result<Map<String, Object>> getDepartmentStats(@RequestHeader("Authorization") String token) {
        Integer deptId = getUserDeptId(token);
        if (deptId == null) {
            return Result.error("用户未分配部门");
        }

        long members = sysUserService.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, deptId)
                .eq(SysUser::getStatus, 1));

        long runningProjects = projectService.count(new LambdaQueryWrapper<Project>()
                .eq(Project::getDeptId, deptId)
                .eq(Project::getStatus, "进行中"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("members", members);
        stats.put("runningProjects", runningProjects);
        stats.put("monthBudget", 0);
        stats.put("completionRate", 0);

        return Result.success(stats);
    }

    @GetMapping("/department-projects")
    public Result<List<Project>> getDepartmentProjects(@RequestHeader("Authorization") String token) {
        Integer deptId = getUserDeptId(token);
        if (deptId == null) {
            return Result.error("用户未分配部门");
        }

        List<Project> projects = projectService.list(new LambdaQueryWrapper<Project>()
                .eq(Project::getDeptId, deptId)
                .orderByDesc(Project::getCreateTime));

        return Result.success(projects);
    }

    @GetMapping("/notices")
    public Result<List<Map<String, Object>>> getNotices() {
        List<Map<String, Object>> announcements = announcementService.list(
                new LambdaQueryWrapper<Announcement>()
                        .orderByDesc(Announcement::getPriority)
                        .orderByDesc(Announcement::getPublishTime)
                        .last("LIMIT 10"))
                .stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", a.getId());
                    map.put("title", a.getTitle());
                    map.put("content", a.getContent());
                    map.put("type", a.getType());
                    map.put("priority", a.getPriority());
                    map.put("important", a.getImportant());
                    map.put("publishTime", a.getPublishTime());
                    return map;
                })
                .collect(Collectors.toList());
        return Result.success(announcements);
    }

    @GetMapping("/admin-stats")
    public Result<Map<String, Object>> getAdminStats(@RequestHeader("Authorization") String token) {
        long totalUsers = sysUserService.count();
        long totalProjects = projectService.count();
        long totalDepartments = sysDepartmentService.count();

        long runningProjects = projectService.count(new LambdaQueryWrapper<Project>()
                .eq(Project::getStatus, "进行中"));

        long pendingTasks = taskService.count(new LambdaQueryWrapper<Task>()
                .ne(Task::getStatus, "已完成"));

        List<SysDepartment> departments = sysDepartmentService.list();
        Map<String, Object> deptStats = new HashMap<>();
        for (SysDepartment dept : departments) {
            long deptProjects = projectService.count(new LambdaQueryWrapper<Project>()
                    .eq(Project::getDeptId, dept.getId()));
            deptStats.put(dept.getName(), deptProjects);
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("totalProjects", totalProjects);
        stats.put("totalDepartments", totalDepartments);
        stats.put("runningProjects", runningProjects);
        stats.put("pendingTasks", pendingTasks);
        stats.put("deptStats", deptStats);

        return Result.success(stats);
    }

    @GetMapping("/admin-projects")
    public Result<List<Project>> getAdminProjects() {
        List<Project> projects = projectService.list(new LambdaQueryWrapper<Project>()
                .orderByDesc(Project::getCreateTime)
                .last("LIMIT 20"));
        return Result.success(projects);
    }

    @GetMapping("/admin-departments")
    public Result<List<Map<String, Object>>> getAdminDepartments() {
        List<SysDepartment> departments = sysDepartmentService.list();
        List<Map<String, Object>> result = new ArrayList<>();

        for (SysDepartment dept : departments) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", dept.getId());
            item.put("name", dept.getName());
            item.put("code", dept.getCode());

            long memberCount = sysUserService.count(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getDeptId, dept.getId())
                    .eq(SysUser::getStatus, 1));
            item.put("members", memberCount);

            long projectCount = projectService.count(new LambdaQueryWrapper<Project>()
                    .eq(Project::getDeptId, dept.getId()));
            item.put("projects", projectCount);

            result.add(item);
        }

        return Result.success(result);
    }

    @GetMapping("/activities")
    public Result<List<Map<String, Object>>> getActivities() {
        List<Map<String, Object>> activities = new ArrayList<>();

        List<Project> recentProjects = projectService.list(new LambdaQueryWrapper<Project>()
                .orderByDesc(Project::getCreateTime)
                .last("LIMIT 5"));

        for (Project project : recentProjects) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("id", project.getId());
            activity.put("user", "系统");
            activity.put("action", "创建");
            activity.put("target", "项目「" + project.getName() + "」");
            activity.put("time", project.getCreateTime());
            activity.put("avatar", "系");
            activities.add(activity);
        }

        return Result.success(activities);
    }

    @PutMapping("/task/{id}")
    public Result updateTask(@PathVariable Integer id, @RequestHeader("Authorization") String token, @RequestBody Task task) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        Task existingTask = taskService.getById(id);
        if (existingTask == null) {
            return Result.error("任务不存在");
        }

        if (!userId.equals(existingTask.getHandlerId()) && !userId.equals(existingTask.getCreateBy())) {
            return Result.error("无权限修改此任务");
        }

        task.setId(id);
        task.setUpdateTime(java.time.LocalDateTime.now());
        taskService.updateById(task);
        return Result.success(task);
    }

    @DeleteMapping("/task/{id}")
    public Result deleteTask(@PathVariable Integer id, @RequestHeader("Authorization") String token) {
        Integer userId = getUserId(token);
        if (userId == null) {
            return Result.error("用户未登录");
        }

        Task task = taskService.getById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }

        if (!userId.equals(task.getHandlerId()) && !userId.equals(task.getCreateBy())) {
            return Result.error("无权限删除此任务");
        }

        taskService.removeById(id);
        return Result.success();
    }

    @PutMapping("/task/{id}/toggle")
    public Result toggleTaskStatus(@PathVariable Integer id, @RequestHeader("Authorization") String token) {
        Task task = taskService.getById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }

        Integer userId = getUserId(token);
        if (userId == null || !userId.equals(task.getHandlerId())) {
            return Result.error("无权限操作此任务");
        }

        if ("已完成".equals(task.getStatus())) {
            task.setStatus("进行中");
            task.setCompleteTime(null);
        } else {
            task.setStatus("已完成");
            task.setCompleteTime(java.time.LocalDateTime.now());
        }

        taskService.updateById(task);
        return Result.success();
    }
}
