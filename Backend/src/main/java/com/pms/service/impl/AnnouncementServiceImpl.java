package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.Announcement;
import com.pms.entity.AnnouncementRead;
import com.pms.mapper.AnnouncementMapper;
import com.pms.mapper.AnnouncementReadMapper;
import com.pms.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Autowired
    private AnnouncementReadMapper announcementReadMapper;

    @Override
    @Cacheable(value = "announcement", key = "'unread:' + #userId")
    public List<Map<String, Object>> getUnreadAnnouncements(Integer userId) {
        List<Announcement> announcements = list(new LambdaQueryWrapper<Announcement>()
                .isNull(Announcement::getExpireTime)
                .or()
                .gt(Announcement::getExpireTime, LocalDateTime.now())
                .orderByDesc(Announcement::getPriority)
                .orderByDesc(Announcement::getPublishTime));
        
        if (announcements.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Integer> announcementIds = announcements.stream()
                .map(Announcement::getId)
                .collect(Collectors.toList());
        
        Set<Integer> readIds = announcementReadMapper.selectList(
                new LambdaQueryWrapper<AnnouncementRead>()
                        .eq(AnnouncementRead::getUserId, userId)
                        .in(AnnouncementRead::getAnnouncementId, announcementIds))
                .stream()
                .map(AnnouncementRead::getAnnouncementId)
                .collect(Collectors.toSet());
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Announcement a : announcements) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("title", a.getTitle());
            map.put("content", a.getContent());
            map.put("type", a.getType());
            map.put("priority", a.getPriority());
            map.put("publishTime", a.getPublishTime());
            map.put("isRead", readIds.contains(a.getId()));
            result.add(map);
        }
        return result;
    }

    @Override
    @CacheEvict(value = "announcement", key = "'unread:' + #userId")
    public void markAsRead(Integer announcementId, Integer userId) {
        AnnouncementRead read = new AnnouncementRead();
        read.setAnnouncementId(announcementId);
        read.setUserId(userId);
        read.setReadTime(LocalDateTime.now());
        try {
            announcementReadMapper.insert(read);
        } catch (Exception e) {
        }
    }

    @Override
    @CacheEvict(value = "announcement", allEntries = true)
    public void markAllAsRead(Integer userId) {
        List<Announcement> announcements = list(new LambdaQueryWrapper<Announcement>()
                .isNull(Announcement::getExpireTime)
                .or()
                .gt(Announcement::getExpireTime, LocalDateTime.now()));
        
        for (Announcement a : announcements) {
            AnnouncementRead read = new AnnouncementRead();
            read.setAnnouncementId(a.getId());
            read.setUserId(userId);
            read.setReadTime(LocalDateTime.now());
            try {
                announcementReadMapper.insert(read);
            } catch (Exception e) {
            }
        }
    }
}
