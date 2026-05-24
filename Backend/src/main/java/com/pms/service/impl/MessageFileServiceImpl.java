package com.pms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.MessageFile;
import com.pms.mapper.MessageFileMapper;
import com.pms.service.MessageFileService;
import org.springframework.stereotype.Service;

@Service
public class MessageFileServiceImpl extends ServiceImpl<MessageFileMapper, MessageFile> implements MessageFileService {
}