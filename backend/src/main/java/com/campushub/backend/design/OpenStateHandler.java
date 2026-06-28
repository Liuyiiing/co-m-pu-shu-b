package com.campushub.backend.design;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.OrderStatus;
import com.campushub.backend.common.enums.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class OpenStateHandler implements TaskStateHandler {

    @Override
    public TaskStatus supportStatus() {
        return TaskStatus.OPEN;
    }

    @Override
    public TaskStateTransition validateAndNext(ActionType action, TaskStateContext context) {
        return switch (action) {
            case ACCEPT -> new TaskStateTransition(TaskStatus.IN_PROGRESS, OrderStatus.ACCEPTED);
            case CANCEL -> new TaskStateTransition(TaskStatus.CANCELLED, OrderStatus.CANCELLED);
            default -> throw new BusinessException(ErrorCode.TASK_NOT_OPEN, "开放中的任务不支持当前操作");
        };
    }
}
