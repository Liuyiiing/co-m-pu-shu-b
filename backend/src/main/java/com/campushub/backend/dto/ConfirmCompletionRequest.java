package com.campushub.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConfirmCompletionRequest(
        @NotNull(message = "approved 不能为空")
        Boolean approved,
        @Size(max = 255, message = "remark 长度不能超过 255")
        String remark,
        @Size(max = 255, message = "disputeReason 长度不能超过 255")
        String disputeReason
) {
}
