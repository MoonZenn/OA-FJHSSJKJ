package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.ProjectMessage;
import com.pms.mapper.ProjectMessageMapper;
import com.pms.service.ProjectMessageService;
import org.springframework.stereotype.Service;

@Service
public class ProjectMessageServiceImpl extends ServiceImpl<ProjectMessageMapper, ProjectMessage> implements ProjectMessageService {
}
