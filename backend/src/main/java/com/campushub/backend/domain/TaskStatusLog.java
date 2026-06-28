package com.campushub.backend.domain;

import com.campushub.backend.common.enums.ActionType;
import com.campushub.backend.common.enums.Role;
import com.campushub.backend.common.enums.TaskStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskStatusLog {

    private Long id;
    private Long taskId;
    private Long orderId;
    private TaskStatus fromStatus;
    private TaskStatus toStatus;
    private ActionType actionType;
    private Long operatorId;
    private Role operatorRole;
    private String actionRemark;
    private LocalDateTime createdAt;
}
