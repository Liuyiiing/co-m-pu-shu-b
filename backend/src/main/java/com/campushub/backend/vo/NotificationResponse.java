package com.campushub.backend.vo;

import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.RelatedResourceType;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long notificationId,
        NotificationType notificationType,
        String title,
        String content,
        RelatedResourceType relatedType,
        Long relatedId,
        Boolean isRead,
        LocalDateTime createdAt
) {
}
