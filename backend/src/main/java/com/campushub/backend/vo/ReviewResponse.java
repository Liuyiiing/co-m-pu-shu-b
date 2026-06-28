package com.campushub.backend.vo;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long reviewId,
        Long orderId,
        Long reviewerId,
        Long revieweeId,
        Integer rating,
        String content,
        LocalDateTime createdAt
) {
}
