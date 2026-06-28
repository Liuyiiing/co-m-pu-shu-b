package com.campushub.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SubmitCompletionRequest(
        @NotEmpty(message = "proofs 不能为空")
        List<@Valid CompletionProofInput> proofs,
        String remark
) {
}
