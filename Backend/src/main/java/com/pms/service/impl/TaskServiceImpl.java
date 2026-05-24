package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.Task;
import com.pms.mapper.TaskMapper;
import com.pms.service.TaskService;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@CacheConfig(cacheNames = "task")
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Override
    @Cacheable(key = "'list:project:' + #wrapper.targetSql", unless = "#result == null || #result.isEmpty()")
    public java.util.List<Task> list(com.baomidou.mybatisplus.core.conditions.Wrapper<Task> wrapper) {
        return super.list(wrapper);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean save(Task entity) {
        return super.save(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean updateById(Task entity) {
        return super.updateById(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean removeById(java.io.Serializable id) {
        return super.removeById(id);
    }
}
