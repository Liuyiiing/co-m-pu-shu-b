package com.campushub.backend.dto;

import com.campushub.backend.common.enums.ReportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HandleReportRequest(
        @NotNull(message = "reportStatus 不能为空")
        ReportStatus reportStatus,
        @Size(max = 500, message = "handleResult 长度不能超过 500")
        String handleResult
) {
}
