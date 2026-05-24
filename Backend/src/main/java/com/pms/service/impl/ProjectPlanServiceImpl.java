package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.ProjectPlan;
import com.pms.mapper.ProjectPlanMapper;
import com.pms.service.ProjectPlanService;
import org.springframework.stereotype.Service;

@Service
public class ProjectPlanServiceImpl extends ServiceImpl<ProjectPlanMapper, ProjectPlan> implements ProjectPlanService {
}
