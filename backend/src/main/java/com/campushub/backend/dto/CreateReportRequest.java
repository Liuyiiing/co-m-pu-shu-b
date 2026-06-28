package com.campushub.backend.dto;

import com.campushub.backend.common.enums.ReportTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReportRequest(
        @NotNull(message = "targetType 不能为空")
        ReportTargetType targetType,
        @NotNull(message = "targetId 不能为空")
        Long targetId,
        @NotBlank(message = "reasonType 不能为空")
        @Size(max = 32, message = "reasonType 长度不能超过 32")
        String reasonType,
        @Size(max = 500, message = "reasonDetail 长度不能超过 500")
        String reasonDetail
) {
}
