package com.campushub.backend.design;

import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;

public record TaskStateTransition(
        TaskStatus nextTaskStatus,
        OrderStatus nextOrderStatus
) {
}
