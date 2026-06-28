package com.campushub.backend.domain;

import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.RelatedResourceType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    private Long id;
    private Long receiverId;
    private Long senderId;
    private NotificationType notificationType;
    private String title;
    private String content;
    private RelatedResourceType relatedType;
    private Long relatedId;
    private Boolean isRead;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;

    public void markAsRead() {
        this.isRead = Boolean.TRUE;
        this.readAt = LocalDateTime.now();
    }
}
