package com.campushub.backend.service;

import com.campushub.backend.design.NotificationEvent;
import com.campushub.backend.vo.NotificationResponse;
import java.util.List;

public interface NotificationService {

    void createNotification(NotificationEvent event);

    List<NotificationResponse> listNotifications(Long userId);

    void markAsRead(Long notificationId, Long userId);
}
