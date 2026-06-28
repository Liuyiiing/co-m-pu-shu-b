package com.campushub.backend.design;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class DisputedStateHandler implements TaskStateHandler {

    @Override
    public TaskStatus supportStatus() {
        return TaskStatus.DISPUTED;
    }

    @Override
    public TaskStateTransition validateAndNext(ActionType action, TaskStateContext context) {
        return switch (action) {
            case ADMIN_COMPLETE -> new TaskStateTransition(TaskStatus.COMPLETED, OrderStatus.COMPLETED);
            case ADMIN_CANCEL -> new TaskStateTransition(TaskStatus.CANCELLED, OrderStatus.CANCELLED);
            default -> throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "争议状态下不允许当前操作");
        };
    }
}
