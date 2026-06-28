package com.campushub.backend.design;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class PendingConfirmStateHandler implements TaskStateHandler {

    @Override
    public TaskStatus supportStatus() {
        return TaskStatus.PENDING_CONFIRM;
    }

    @Override
    public TaskStateTransition validateAndNext(ActionType action, TaskStateContext context) {
        return switch (action) {
            case CONFIRM_COMPLETION -> new TaskStateTransition(TaskStatus.COMPLETED, OrderStatus.COMPLETED);
            case RAISE_DISPUTE -> new TaskStateTransition(TaskStatus.DISPUTED, OrderStatus.DISPUTED);
            default -> throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "待确认状态下不允许当前操作");
        };
    }
}
