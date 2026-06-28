package com.campushub.backend.vo;

import com.campushub.backend.common.enums.ProofType;

public record CompletionProofResponse(
        ProofType proofType,
        String storageUrl,
        String contentText
) {
}
