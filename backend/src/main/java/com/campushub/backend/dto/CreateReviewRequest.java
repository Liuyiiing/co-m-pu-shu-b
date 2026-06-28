package com.campushub.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateReviewRequest(
        @NotNull(message = "revieweeId 不能为空")
        Long revieweeId,
        @NotNull(message = "rating 不能为空")
        @Min(value = 1, message = "rating 不能小于 1")
        @Max(value = 5, message = "rating 不能大于 5")
        Integer rating,
        @Size(max = 500, message = "content 长度不能超过 500")
        String content
) {
}
