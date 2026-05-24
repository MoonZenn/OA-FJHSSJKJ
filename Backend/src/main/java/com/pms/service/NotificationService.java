package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.entity.Notification;

import java.util.List;

public interface NotificationService extends IService<Notification> {
    List<Notification> getUnreadByUserId(Integer userId);
    void markAsRead(Integer id);
    void markAllAsRead(Integer userId);
    void sendNotification(Integer userId, String title, String content, String type, Integer relatedId);
    void sendNotification(Integer userId, String title, String content, String type, Integer relatedId, String color);
}
