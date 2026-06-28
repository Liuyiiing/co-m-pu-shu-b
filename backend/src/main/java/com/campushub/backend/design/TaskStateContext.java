package com.campushub.backend.design;

import com.campushub.backend.domain.Task;
import com.campushub.backend.domain.TaskOrder;

public record TaskStateContext(
        Task task,
        TaskOrder order,
        Long operatorId
) {
}
