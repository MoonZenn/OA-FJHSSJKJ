package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.ProjectMember;
import com.pms.mapper.ProjectMemberMapper;
import com.pms.service.ProjectMemberService;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@CacheConfig(cacheNames = "projectMember")
public class ProjectMemberServiceImpl extends ServiceImpl<ProjectMemberMapper, ProjectMember> implements ProjectMemberService {

    @Override
    @Cacheable(key = "'list:project:' + #wrapper.targetSql", unless = "#result == null || #result.isEmpty()")
    public java.util.List<ProjectMember> list(com.baomidou.mybatisplus.core.conditions.Wrapper<ProjectMember> wrapper) {
        return super.list(wrapper);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean save(ProjectMember entity) {
        return super.save(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean updateById(ProjectMember entity) {
        return super.updateById(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean removeById(java.io.Serializable id) {
        return super.removeById(id);
    }
}
