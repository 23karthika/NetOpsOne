package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.NotificationResponse;
import com.netopsone.core_service.model.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {
    public NotificationResponse toResponse(Notification n) {
        if (n == null) return null;
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .userId(n.getUserId())
                .entityId(n.getEntityId())
                .message(n.getMessage())
                .category(n.getCategory().name())
                .status(n.getStatus().name())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
