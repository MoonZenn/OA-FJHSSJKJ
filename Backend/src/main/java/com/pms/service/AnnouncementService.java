package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.entity.Announcement;

import java.util.List;
import java.util.Map;

public interface AnnouncementService extends IService<Announcement> {
    List<Map<String, Object>> getUnreadAnnouncements(Integer userId);
    void markAsRead(Integer announcementId, Integer userId);
    void markAllAsRead(Integer userId);
}
