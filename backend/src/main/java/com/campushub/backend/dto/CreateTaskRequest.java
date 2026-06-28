package com.campushub.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateTaskRequest(
        @NotBlank(message = "title 不能为空")
        @Size(max = 128, message = "title 长度不能超过 128")
        String title,
        @NotBlank(message = "description 不能为空")
        String description,
        @NotBlank(message = "category 不能为空")
        @Size(max = 32, message = "category 长度不能超过 32")
        String category,
        @Size(max = 128, message = "location 长度不能超过 128")
        String location,
        LocalDateTime expectedTime,
        @NotNull(message = "reward 不能为空")
        @DecimalMin(value = "0.00", message = "reward 不能为负数")
        BigDecimal reward
) {
}
