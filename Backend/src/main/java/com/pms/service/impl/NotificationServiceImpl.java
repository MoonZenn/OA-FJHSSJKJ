package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.entity.Notification;
import com.pms.mapper.NotificationMapper;
import com.pms.service.NotificationService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    @Cacheable(value = "notification", key = "'unread:' + #userId")
    public List<Notification> getUnreadByUserId(Integer userId) {
        return list(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false)
                .orderByDesc(Notification::getCreateTime));
    }

    @Override
    @CacheEvict(value = "notification", allEntries = true)
    public void markAsRead(Integer id) {
        update(new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getId, id)
                .set(Notification::getIsRead, true));
    }

    @Override
    @CacheEvict(value = "notification", allEntries = true)
    public void markAllAsRead(Integer userId) {
        update(new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .set(Notification::getIsRead, true));
    }

    @Override
    @CacheEvict(value = "notification", allEntries = true)
    public void sendNotification(Integer userId, String title, String content, String type, Integer relatedId) {
        sendNotification(userId, title, content, type, relatedId, null);
    }

    @Override
    @CacheEvict(value = "notification", allEntries = true)
    public void sendNotification(Integer userId, String title, String content, String type, Integer relatedId, String color) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRelatedId(relatedId);
        notification.setColor(color);
        notification.setIsRead(false);
        save(notification);
    }
}
