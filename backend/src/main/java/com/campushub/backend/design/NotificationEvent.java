package com.campushub.backend.design;

import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.common.enums.RelatedResourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {

    private NotificationType type;
    private Long receiverId;
    private Long senderId;
    private RelatedResourceType relatedType;
    private Long relatedId;
    private String title;
    private String content;
}
