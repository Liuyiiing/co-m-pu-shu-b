package com.campushub.backend.vo;

import com.campushub.backend.common.enums.ReportStatus;
import com.campushub.backend.common.enums.ReportTargetType;
import java.time.LocalDateTime;

public record AdminReportSummaryResponse(
        Long reportId,
        Long reporterId,
        ReportTargetType targetType,
        Long targetId,
        String reasonType,
        String reasonDetail,
        ReportStatus reportStatus,
        String handleResult,
        LocalDateTime createdAt,
        LocalDateTime handledAt
) {
}
