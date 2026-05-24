package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.Project;
import com.pms.entity.ProjectMember;
import com.pms.mapper.ProjectMapper;
import com.pms.service.ProjectMemberService;
import com.pms.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired
    private ProjectMemberService projectMemberService;

    @Override
    public List<Project> getProjectsByRole(Integer userId, String role, Integer deptId) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        
        if ("admin".equals(role)) {
            return this.list(wrapper.orderByDesc(Project::getCreateTime));
        } else if ("departmentmanager".equals(role) || "projectmanager".equals(role)) {
            wrapper.eq(Project::getDeptId, deptId);
            return this.list(wrapper.orderByDesc(Project::getCreateTime));
        } else {
            return getProjectsByUser(userId);
        }
    }

    @Override
    public List<Project> getProjectsByUser(Integer userId) {
        List<ProjectMember> members = projectMemberService.list(
                new LambdaQueryWrapper<ProjectMember>()
                        .eq(ProjectMember::getUserId, userId)
        );

        if (members.isEmpty()) {
            return new ArrayList<>();
        }

        List<Integer> projectIds = members.stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toList());

        return this.list(new LambdaQueryWrapper<Project>()
                .in(Project::getId, projectIds)
                .orderByDesc(Project::getCreateTime));
    }
}
