package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.NotificationRequest;
import com.netopsone.core_service.dto.response.NotificationResponse;
import java.util.List;

public interface NotificationService {
    NotificationResponse createNotification(NotificationRequest request);
    List<NotificationResponse> getNotificationsByUser(Integer userId);
    List<NotificationResponse> getUnreadByUser(Integer userId);
    NotificationResponse markAsRead(Long notificationId);
}
