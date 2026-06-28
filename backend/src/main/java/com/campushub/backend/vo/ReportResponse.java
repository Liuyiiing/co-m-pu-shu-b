package com.campushub.backend.vo;

import com.campushub.backend.common.enums.ReportStatus;
import com.campushub.backend.common.enums.ReportTargetType;

public record ReportResponse(
        Long reportId,
        ReportTargetType targetType,
        Long targetId,
        ReportStatus reportStatus,
        String handleResult
) {
}
