package com.campushub.backend.domain;

import com.campushub.backend.common.enums.ProofType;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompletionProof {

    private Long id;
    private Long orderId;
    private Long providerId;
    private ProofType proofType;
    private String storageUrl;
    private String contentText;
    private Integer sortNo;
    private LocalDateTime createdAt;
}
