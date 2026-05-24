package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.CustomerDemand;
import com.pms.mapper.CustomerDemandMapper;
import com.pms.service.CustomerDemandService;
import org.springframework.stereotype.Service;

@Service
public class CustomerDemandServiceImpl extends ServiceImpl<CustomerDemandMapper, CustomerDemand> implements CustomerDemandService {
}
