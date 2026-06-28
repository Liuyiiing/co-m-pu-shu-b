package com.campushub.backend.vo;

public record CreateReviewResponse(
        Long reviewId,
        Long orderId,
        Integer rating
) {
}
