package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.annotation.RequiresRoles;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.ProjectPlan;
import com.pms.service.ProjectPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project/plan")
public class ProjectPlanController {

    @Autowired
    private ProjectPlanService projectPlanService;

    @GetMapping("/list")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<List<ProjectPlan>> list(@RequestParam(required = false) Integer projectId) {
        LambdaQueryWrapper<ProjectPlan> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(ProjectPlan::getProjectId, projectId);
        }
        wrapper.orderByAsc(ProjectPlan::getStartDate);
        List<ProjectPlan> list = projectPlanService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/page")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result<PageResult<ProjectPlan>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer projectId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {
        IPage<ProjectPlan> pageInfo = projectPlanService.page(new Page<>(page, size),
                new LambdaQueryWrapper<ProjectPlan>()
                        .eq(projectId != null, ProjectPlan::getProjectId, projectId)
                        .like(name != null && !name.isEmpty(), ProjectPlan::getName, name)
                        .eq(status != null && !status.isEmpty(), ProjectPlan::getStatus, status)
                        .orderByDesc(ProjectPlan::getCreateTime));

        return Result.success(new PageResult<ProjectPlan>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result add(@RequestBody ProjectPlan plan) {
        Integer userId = getUserId();
        if (plan.getLeaderId() == null && userId != null) {
            plan.setLeaderId(userId);
        }
        if (userId != null) {
            plan.setCreateBy(userId);
        }
        projectPlanService.save(plan);
        return Result.success(plan);
    }

    @PutMapping
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result update(@RequestBody ProjectPlan plan) {
        projectPlanService.updateById(plan);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result delete(@PathVariable Integer id) {
        projectPlanService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @RequiresRoles({"admin", "departmentmanager", "projectmanager", "staff"})
    public Result getById(@PathVariable Integer id) {
        return Result.success(projectPlanService.getById(id));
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
