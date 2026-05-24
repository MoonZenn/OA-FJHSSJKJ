package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.entity.SysUser;

public interface SysUserService extends IService<SysUser> {
    SysUser getUserByUsername(String username);
}
