package com.campushub.backend.design;

import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.TaskStatus;

public interface TaskStateHandler {

    TaskStatus supportStatus();

    TaskStateTransition validateAndNext(ActionType action, TaskStateContext context);
}
