package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.entity.SysRole;
import com.pms.entity.SysUserRole;

import java.util.List;

public interface SysUserRoleService extends IService<SysUserRole> {
    List<SysRole> getUserRoles(Integer userId);
}
