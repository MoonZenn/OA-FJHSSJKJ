package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.SysRole;
import com.pms.entity.SysUserRole;
import com.pms.mapper.SysUserRoleMapper;
import com.pms.service.SysRoleService;
import com.pms.service.SysUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {

    @Autowired
    private SysRoleService sysRoleService;

    @Override
    public List<SysRole> getUserRoles(Integer userId) {
        List<SysUserRole> userRoles = this.list(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId)
                .collect(java.util.stream.Collectors.toList());
        return sysRoleService.listByIds(roleIds);
    }
}
