package com.campushub.backend.service.impl;

import com.campushub.backend.design.NotificationEvent;
import com.campushub.backend.design.NotificationFactory;
import com.campushub.backend.domain.Notification;
import com.campushub.backend.mapper.NotificationRepository;
import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.service.NotificationService;
import com.campushub.backend.vo.NotificationResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationFactory notificationFactory;

    @Override
    public void createNotification(NotificationEvent event) {
        Notification notification = notificationFactory.build(event);
        notificationRepository.insert(notification);
    }

    @Override
    public List<NotificationResponse> listNotifications(Long userId) {
        return notificationRepository.findByReceiverId(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public void markAsRead(Long notificationId, Long userId) {
        if (notificationRepository.markAsRead(notificationId, userId) == 0) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "通知不存在");
        }
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getNotificationType(),
                notification.getTitle(),
                notification.getContent(),
                notification.getRelatedType(),
                notification.getRelatedId(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}
