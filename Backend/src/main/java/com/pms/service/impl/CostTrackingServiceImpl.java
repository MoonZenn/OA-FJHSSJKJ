package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.CostTracking;
import com.pms.mapper.CostTrackingMapper;
import com.pms.service.CostTrackingService;
import org.springframework.stereotype.Service;

@Service
public class CostTrackingServiceImpl extends ServiceImpl<CostTrackingMapper, CostTracking> implements CostTrackingService {
}
