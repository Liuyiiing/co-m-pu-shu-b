package com.campushub.backend.vo;

import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.TaskStatus;
import java.time.LocalDateTime;

public record TaskStatusLogResponse(
        TaskStatus fromStatus,
        TaskStatus toStatus,
        ActionType actionType,
        LocalDateTime createdAt
) {
}
