package com.campushub.backend.vo;

import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProviderTaskOrderSummaryResponse(
        Long taskId,
        Long orderId,
        String title,
        String category,
        BigDecimal reward,
        TaskStatus taskStatus,
        OrderStatus orderStatus,
        Long requesterId,
        String requesterNickname,
        String location,
        LocalDateTime expectedTime,
        LocalDateTime acceptedAt,
        LocalDateTime updatedAt
) {
}
