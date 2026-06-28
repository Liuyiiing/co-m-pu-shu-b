package com.campushub.backend.vo;

import com.campushub.backend.common.enums.AuditStatus;
import com.campushub.backend.common.enums.TaskStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TaskDetailResponse(
        Long taskId,
        Long requesterId,
        String title,
        String description,
        String category,
        String location,
        LocalDateTime expectedTime,
        BigDecimal reward,
        TaskStatus businessStatus,
        AuditStatus auditStatus
) {
}
