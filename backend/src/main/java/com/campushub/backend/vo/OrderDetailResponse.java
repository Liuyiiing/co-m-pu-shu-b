package com.campushub.backend.vo;

import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import java.util.List;

public record OrderDetailResponse(
        Long orderId,
        Long taskId,
        Long requesterId,
        Long providerId,
        OrderStatus orderStatus,
        TaskStatus taskStatus,
        List<CompletionProofResponse> completionProofs,
        List<TaskStatusLogResponse> statusLogs
) {
}
