package com.campushub.backend.vo;

import com.campushub.backend.common.enums.TaskStatus;

public record CreateTaskResponse(
        Long taskId,
        TaskStatus businessStatus
) {
}
