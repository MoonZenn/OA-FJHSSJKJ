package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.Notice;
import com.pms.mapper.NoticeMapper;
import com.pms.service.NoticeService;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@CacheConfig(cacheNames = "notice")
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    @Cacheable(key = "'list'", unless = "#result == null || #result.isEmpty()")
    public java.util.List<Notice> list() {
        return super.list();
    }

    @Override
    @Cacheable(key = "'list:' + #wrapper.targetSql", unless = "#result == null || #result.isEmpty()")
    public java.util.List<Notice> list(com.baomidou.mybatisplus.core.conditions.Wrapper<Notice> wrapper) {
        return super.list(wrapper);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean save(Notice entity) {
        return super.save(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean updateById(Notice entity) {
        return super.updateById(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean removeById(java.io.Serializable id) {
        return super.removeById(id);
    }
}
