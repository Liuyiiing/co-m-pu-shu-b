package com.campushub.backend.domain;

import com.campushub.backend.common.enums.ReviewDirection;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    private Long id;
    private Long orderId;
    private Long taskId;
    private Long reviewerId;
    private Long revieweeId;
    private ReviewDirection direction;
    private Integer rating;
    private String content;
    private Boolean isVisible;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
