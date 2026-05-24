package com.pms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.entity.ProjectMember;
import com.pms.service.ProjectMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/project/member")
public class ProjectMemberController {

    @Autowired
    private ProjectMemberService projectMemberService;

    @GetMapping("/list")
    public Result<List<ProjectMember>> list(@RequestParam(required = false) Long projectId) {
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        if (projectId != null) {
            wrapper.eq(ProjectMember::getProjectId, projectId);
        }
        List<ProjectMember> list = projectMemberService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/all")
    public Result<List<ProjectMember>> getAll() {
        List<ProjectMember> list = projectMemberService.list();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<ProjectMember>> page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Long projectId) {
        IPage<ProjectMember> pageInfo = projectMemberService.page(new Page<>(page, size),
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(projectId != null, ProjectMember::getProjectId, projectId));

        return Result.success(new PageResult<ProjectMember>(pageInfo.getTotal(), pageInfo.getRecords()));
    }

    @PostMapping
    public Result add(@RequestBody ProjectMember member) {
        projectMemberService.save(member);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result batchSave(@RequestBody java.util.Map<String, Object> params) {
        Object projectIdObj = params.get("projectId");
        Integer projectId = null;
        if (projectIdObj instanceof Number) {
            projectId = ((Number) projectIdObj).intValue();
        }
        
        @SuppressWarnings("unchecked")
        List<java.util.Map<String, Object>> memberList = (List<java.util.Map<String, Object>>) params.get("members");
        
        if (projectId != null) {
            LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ProjectMember::getProjectId, projectId);
            projectMemberService.remove(wrapper);
            
            if (memberList != null && !memberList.isEmpty()) {
                List<ProjectMember> members = new java.util.ArrayList<>();
                for (java.util.Map<String, Object> m : memberList) {
                    ProjectMember member = new ProjectMember();
                    member.setProjectId(projectId);
                    Object userIdObj = m.get("userId");
                    if (userIdObj instanceof Number) {
                        member.setUserId(((Number) userIdObj).intValue());
                    }
                    member.setRole((String) m.get("role"));
                    members.add(member);
                }
                projectMemberService.saveBatch(members);
            }
        }
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody ProjectMember member) {
        projectMemberService.updateById(member);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        projectMemberService.removeById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(projectMemberService.getById(id));
    }
}
