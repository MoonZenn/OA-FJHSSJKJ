package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.entity.Project;

import java.util.List;

public interface ProjectService extends IService<Project> {
    List<Project> getProjectsByRole(Integer userId, String role, Integer deptId);
    List<Project> getProjectsByUser(Integer userId);
}
