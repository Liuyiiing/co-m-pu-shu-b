package com.campushub.backend.design;

import com.campushub.backend.common.BusinessException;
import com.campushub.backend.common.ErrorCode;
import com.campushub.backend.common.enums.TaskStatus;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class TaskStateHandlerFactory {

    private final Map<TaskStatus, TaskStateHandler> handlers = new EnumMap<>(TaskStatus.class);

    public TaskStateHandlerFactory(List<TaskStateHandler> handlers) {
        for (TaskStateHandler handler : handlers) {
            this.handlers.put(handler.supportStatus(), handler);
        }
    }

    public TaskStateHandler getHandler(TaskStatus status) {
        TaskStateHandler handler = handlers.get(status);
        if (handler == null) {
            throw new BusinessException(ErrorCode.ORDER_STATE_CONFLICT, "当前状态未配置处理器: " + status);
        }
        return handler;
    }
}
