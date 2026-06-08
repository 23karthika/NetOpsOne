package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.NotificationRequest;
import com.netopsone.core_service.dto.response.NotificationResponse;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.NotificationMapper;
import com.netopsone.core_service.model.Notification;
import com.netopsone.core_service.repository.NotificationRepository;
import com.netopsone.core_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .entityId(request.getEntityId())
                .message(request.getMessage())
                .category(Notification.Category.valueOf(request.getCategory().toUpperCase()))
                .status(Notification.Status.UNREAD)
                .build();
        return notificationMapper.toResponse(notificationRepository.save(notification));
    }

    @Override
    public List<NotificationResponse> getNotificationsByUser(Integer userId) {
        return notificationRepository.findByUserId(userId).stream()
                .map(notificationMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponse> getUnreadByUser(Integer userId) {
        return notificationRepository.findByUserIdAndStatus(userId, Notification.Status.UNREAD).stream()
                .map(notificationMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        notification.setStatus(Notification.Status.READ);
        return notificationMapper.toResponse(notificationRepository.save(notification));
    }
}
