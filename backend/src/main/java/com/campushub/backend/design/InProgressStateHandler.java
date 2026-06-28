package com.campushub.backend.design;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class InProgressStateHandler implements TaskStateHandler {

    @Override
    public TaskStatus supportStatus() {
        return TaskStatus.IN_PROGRESS;
    }

    @Override
    public TaskStateTransition validateAndNext(ActionType action, TaskStateContext context) {
        return switch (action) {
            case SUBMIT_COMPLETION -> new TaskStateTransition(TaskStatus.PENDING_CONFIRM, OrderStatus.PENDING_CONFIRM);
            case CANCEL -> new TaskStateTransition(TaskStatus.CANCELLED, OrderStatus.CANCELLED);
            default -> throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "执行中任务不允许当前操作");
        };
    }
}
