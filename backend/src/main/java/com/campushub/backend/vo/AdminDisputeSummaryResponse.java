package com.campushub.backend.vo;

import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AdminDisputeSummaryResponse(
        Long orderId,
        Long taskId,
        String taskTitle,
        BigDecimal reward,
        TaskStatus taskStatus,
        OrderStatus orderStatus,
        Long requesterId,
        String requesterNickname,
        Long providerId,
        String providerNickname,
        String disputeReason,
        LocalDateTime updatedAt,
        List<CompletionProofResponse> completionProofs
) {
}
