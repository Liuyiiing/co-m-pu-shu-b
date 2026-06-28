package com.campushub.backend.dto;

import com.campushub.backend.common.enums.AuditStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminTaskAuditRequest(
        @NotNull(message = "auditStatus 不能为空")
        AuditStatus auditStatus,
        @Size(max = 255, message = "remark 长度不能超过 255")
        String remark
) {
}
