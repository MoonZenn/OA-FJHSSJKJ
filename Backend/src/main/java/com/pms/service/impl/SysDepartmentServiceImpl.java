package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.SysDepartment;
import com.pms.mapper.SysDepartmentMapper;
import com.pms.service.SysDepartmentService;
import org.springframework.stereotype.Service;

@Service
public class SysDepartmentServiceImpl extends ServiceImpl<SysDepartmentMapper, SysDepartment> implements SysDepartmentService {
}
