package com.campushub.backend.vo;

import com.campushub.backend.common.enums.AuditStatus;
import com.campushub.backend.common.enums.TaskStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminTaskSummaryResponse(
        Long taskId,
        Long requesterId,
        String requesterNickname,
        String title,
        String category,
        BigDecimal reward,
        TaskStatus businessStatus,
        AuditStatus auditStatus,
        LocalDateTime createdAt
) {
}
