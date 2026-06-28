package com.campushub.backend.vo;

import com.campushub.backend.common.enums.TaskStatus;
import java.math.BigDecimal;

public record TaskSummaryResponse(
        Long taskId,
        String title,
        String category,
        BigDecimal reward,
        TaskStatus businessStatus,
        String requesterNickname
) {
}
