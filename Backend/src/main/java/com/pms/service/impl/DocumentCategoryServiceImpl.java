package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.DocumentCategory;
import com.pms.mapper.DocumentCategoryMapper;
import com.pms.service.DocumentCategoryService;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@CacheConfig(cacheNames = "documentCategory")
public class DocumentCategoryServiceImpl extends ServiceImpl<DocumentCategoryMapper, DocumentCategory> implements DocumentCategoryService {

    @Override
    @Cacheable(key = "'list'", unless = "#result == null || #result.isEmpty()")
    public java.util.List<DocumentCategory> list() {
        return super.list();
    }

    @Override
    @Cacheable(key = "'list:' + #wrapper.targetSql", unless = "#result == null || #result.isEmpty()")
    public java.util.List<DocumentCategory> list(com.baomidou.mybatisplus.core.conditions.Wrapper<DocumentCategory> wrapper) {
        return super.list(wrapper);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean save(DocumentCategory entity) {
        return super.save(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean updateById(DocumentCategory entity) {
        return super.updateById(entity);
    }

    @Override
    @CacheEvict(allEntries = true)
    public boolean removeById(java.io.Serializable id) {
        return super.removeById(id);
    }
}
