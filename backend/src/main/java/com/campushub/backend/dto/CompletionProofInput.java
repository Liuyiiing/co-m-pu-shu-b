package com.campushub.backend.dto;

import com.campushub.backend.common.enums.ProofType;
import jakarta.validation.constraints.NotNull;

public record CompletionProofInput(
        @NotNull(message = "proofType 不能为空")
        ProofType proofType,
        String storageUrl,
        String contentText
) {
}
