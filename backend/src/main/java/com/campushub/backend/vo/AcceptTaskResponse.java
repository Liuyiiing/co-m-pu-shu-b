package com.campushub.backend.vo;

import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;

public record AcceptTaskResponse(
        Long orderId,
        Long taskId,
        OrderStatus orderStatus,
        TaskStatus taskStatus
) {
}
